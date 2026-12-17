# ADR 0007: Envío de correo por SMTP

## Estado

Aceptado.

## Contexto

Las revisiones de partidos y candidaturas y los empadronamientos se notifican por correo mediante un
servicio externo al backend. Los mensajes deben poder verificarse en la demostración, cada envío debe
quedar registrado y un fallo no puede revertir el trámite.

## Alternativas

| Alternativa | A favor | En contra |
|---|---|---|
| SMTP de una cuenta real, como Gmail | El correo llega a un buzón real; protocolo estándar | Requiere internet y contraseña de aplicación; tiene límites de envío |
| Mailpit en un contenedor | Funciona sin internet y muestra los mensajes en una página | No entrega a buzones reales |
| Proveedor con API, como SendGrid o Resend | Métricas y reintentos propios | Cuenta y remitente verificados; API específica del proveedor |

## Decisión

Usar el SMTP de una cuenta real. Solo `SmtpCorreoSender` conoce JavaMail. Los datos de conexión son
configuración externa, así que cambiar de servidor SMTP, incluso a Mailpit, no requiere código.

La notificación se guarda `PENDIENTE` en la transacción del trámite. Después de confirmarla se envía
en otro hilo, sin transacción, y el resultado se guarda en una transacción nueva.

## Consecuencias

- **Fallos del correo:** el trámite queda confirmado y la notificación, `FALLIDA` con una causa corta.
  El administrador puede reintentarla.
- **Mensaje guardado:** asunto y cuerpo se guardan para poder reintentar. El listado no los muestra y
  nunca mencionan preferencias de voto.
- **Interrupciones:** al arrancar, las `PENDIENTE` pasan a `FALLIDA`. Reintentarlas puede repetir un
  correo que sí salió; es preferible a perderlo. Supone una sola instancia de la aplicación.
- **`ENVIADA`** significa que el servidor aceptó el mensaje. Un rebote posterior no se detecta.
- **Cifrado:** con `MAIL_SMTP_STARTTLS=true` no se envía si el servidor no ofrece STARTTLS.
- **Dependencia con la base:** si no se puede guardar la notificación, el trámite se revierte.
- **Pruebas:** usan un servidor SMTP local y no leen la cuenta real del `.env`.
