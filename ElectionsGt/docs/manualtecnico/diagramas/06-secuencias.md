# Diagramas de secuencia

Muestran las operaciones donde importan las transacciones, los servicios externos y la
concurrencia. Las llamadas a RENAP, MinIO y SMTP ocurren fuera de transacciones de la base.

## Registro de un ciudadano con RENAP

```mermaid
%%{init: {"theme": "base", "themeVariables": {"primaryTextColor": "#000000", "textColor": "#000000", "signalTextColor": "#000000", "actorTextColor": "#000000", "noteTextColor": "#000000", "labelTextColor": "#000000", "loopTextColor": "#000000"}}}%%
sequenceDiagram
    autonumber
    actor C as Ciudadano
    participant U as users
    participant R as renap
    participant RX as RENAP simulado
    participant DB as PostgreSQL
    participant N as notifications

    rect rgb(245, 248, 255)
    C->>U: POST /api/auth/registro (CUI, correo, contraseña)
    U->>DB: ¿existe una cuenta con ese CUI?
    alt ya existe
        U-->>C: 409 cuenta-ya-registrada
    end
    U->>R: ICiudadanoLookup.buscarPorCui
    opt no hay token vigente en memoria
        R->>RX: POST /oauth2/token (client credentials)
        RX-->>R: JWT de 900 s
    end
    R->>RX: QUERY /v1/citizens (CUI en el cuerpo, no en la URL)
    alt RENAP falla o tarda más del límite
        R-->>U: ExternalServiceException o Timeout
        U-->>C: 503 o 504 sin guardar nada
    else no existe o está inhabilitado
        U-->>C: 422 ciudadano-no-encontrado o ciudadano-inhabilitado
    else habilitado
        U->>U: BCrypt de la contraseña y rol CIUDADANO
        U->>DB: INSERT app_user (uq_app_user_cui protege la concurrencia)
        U-->>C: 201 cuenta creada
        U-)N: CuentaRegistrada
        N->>N: registra y envía el aviso en otro hilo
    end
    end
```

## Empadronamiento con cupo concurrente

```mermaid
%%{init: {"theme": "base", "themeVariables": {"primaryTextColor": "#000000", "textColor": "#000000", "signalTextColor": "#000000", "actorTextColor": "#000000", "noteTextColor": "#000000", "labelTextColor": "#000000", "loopTextColor": "#000000"}}}%%
sequenceDiagram
    autonumber
    actor C as Ciudadano
    participant P as adminelectoral.padron
    participant R as renap
    participant DB as PostgreSQL
    participant N as notifications
    participant S as Servidor SMTP

    rect rgb(245, 248, 255)
    C->>P: POST /api/elecciones/{codigo}/empadronamiento
    P->>R: existencia, habilitación y municipio
    Note over P,R: Fuera de la transacción: RENAP puede tardar
    P->>P: mayoría de edad a la fecha de inicio de la jornada
    rect rgb(235, 242, 250)
        Note over P,DB: Una transacción
        P->>DB: bloquea la elección en modo compartido
        P->>DB: vuelve a comprobar estado y plazo
        loop hasta ocupar un lugar o agotar las mesas
            P->>DB: elige la mesa del municipio con más lugares libres
            P->>DB: UPDATE polling_table SET occupied = occupied + 1 WHERE occupied < capacity
        end
        P->>DB: INSERT voter_registration (uq_voter_registration)
        P-)N: CiudadanoEmpadronado
        N->>DB: INSERT notification PENDIENTE (BEFORE_COMMIT)
    end
    P-->>C: 201 centro y mesa asignados
    N-)S: envío en otro hilo después de confirmar
    N->>DB: ENVIADA o FALLIDA en otra transacción
    end
```

Si un paso de la transacción falla, se revierten el lugar ocupado, el registro y la notificación.
Ninguna mesa supera su capacidad: lo impiden la sentencia condicional y `ck_polling_table_occupied`.

## Emisión del voto

```mermaid
%%{init: {"theme": "base", "themeVariables": {"primaryTextColor": "#000000", "textColor": "#000000", "signalTextColor": "#000000", "actorTextColor": "#000000", "noteTextColor": "#000000", "labelTextColor": "#000000", "loopTextColor": "#000000"}}}%%
sequenceDiagram
    autonumber
    actor C as Ciudadano
    participant V as voting
    participant A as adminelectoral
    participant DB as PostgreSQL

    rect rgb(245, 248, 255)
    C->>V: POST /api/elecciones/{codigo}/votos (una opción por cargo)
    rect rgb(235, 242, 250)
        Note over V,DB: Una transacción
        V->>A: IEleccionControl.bloquearCompartida
        A->>DB: bloquea la elección en modo compartido
        V->>DB: ¿ya existe su participación?
        alt ya votó
            V-->>C: 409 ya-voto, aunque cambie el voto o haya cerrado la jornada
        end
        V->>A: IPadronLookup.buscar (municipio y mesa)
        V->>V: elección ABIERTA y antes del cierre
        V->>A: ICandidaturaLookup.listarPapeleta
        V->>V: valida una opción por cargo dentro de su papeleta
        V->>DB: INSERT participation ... ON CONFLICT DO NOTHING
        alt otra solicitud simultánea ya la insertó
            V-->>C: 409 ya-voto
        end
        V->>DB: INSERT ballot (UUID, elección, municipio)
        V->>DB: INSERT ballot_selection por cargo
    end
    V-->>C: 201 solo elección y fecha
    end
```

La participación guarda quién votó y en qué mesa; la papeleta guarda qué se votó y en qué
municipio. No comparten ciudadano, mesa ni fecha, y el voto no genera eventos ni correos (ADR 0008).

## Cierre y escrutinio

```mermaid
%%{init: {"theme": "base", "themeVariables": {"primaryTextColor": "#000000", "textColor": "#000000", "signalTextColor": "#000000", "actorTextColor": "#000000", "noteTextColor": "#000000", "labelTextColor": "#000000", "loopTextColor": "#000000"}}}%%
sequenceDiagram
    autonumber
    actor A as Administrador
    participant E as adminelectoral.eleccion
    participant V as voting
    participant DB as PostgreSQL

    rect rgb(245, 248, 255)
    A->>E: POST /api/elecciones/{codigo}/transiciones (CERRADA)
    rect rgb(235, 242, 250)
        Note over E,DB: Una transacción
        E->>DB: bloquea la elección en modo exclusivo
        Note over E,DB: Espera a que terminen los votos en curso
        E->>E: comprueba que llegó el cierre de la jornada
        E->>DB: UPDATE election SET status = CERRADA
        E->>V: EleccionCerrada (listener síncrono)
        V->>DB: cuenta las papeletas por cargo, ámbito y candidatura
        V->>DB: INSERT result_publication SIN_PUBLICAR e INSERT result_tally
    end
    E-->>A: 200 elección CERRADA
    end
```

Si el escrutinio falla, la transacción se revierte y la elección sigue `ABIERTA`. Como el cierre
espera a los votos en curso, ninguna papeleta aceptada queda fuera del conteo.
