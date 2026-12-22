package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.persistence.repositories;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronadosMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.persistence.entities.EmpadronamientoJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmpadronamientoJpaRepository
        extends JpaRepository<EmpadronamientoJpaEntity, Long> {

    String UNION = """
             from EmpadronamientoJpaEntity v
            join MesaJpaEntity m on m.id = v.tableId
            join CentroJpaEntity c on c.id = m.centerId
            where v.electionId = :eleccion
            """;

    String CON_MESA = """
            select new com.luisbaquiax.electionsgt.modules.adminelectoral
                .padron.infrastructure.persistence.repositories.EmpadronamientoFila(v, c, m.code)
            """ + UNION;

    String FILTRO = """
              and (:departamento is null or c.departmentCode = :departamento)
              and (:municipio is null or c.municipalityCode = :municipio)
              and (:centro is null or c.code = :centro)
              and (:mesa is null or m.code = :mesa)
            """;

    boolean existsByElectionIdAndCitizenCui(long electionId, String citizenCui);

    @Query(CON_MESA + " and v.citizenCui = :cui")
    Optional<EmpadronamientoFila> buscar(
            @Param("eleccion") long eleccion,
            @Param("cui") String cui);

    @Query(value = CON_MESA + FILTRO + " order by v.id",
            countQuery = "select count(v)" + UNION + FILTRO)
    Page<EmpadronamientoFila> listar(
            @Param("eleccion") long eleccion,
            @Param("departamento") String departamento,
            @Param("municipio") String municipio,
            @Param("centro") String centro,
            @Param("mesa") String mesa,
            Pageable pagina);

    @Query("""
            select new com.luisbaquiax.electionsgt.modules.adminelectoral
                .application.api.EmpadronadosMunicipio(
                c.departmentCode, c.municipalityCode, count(v.id))
            from CentroJpaEntity c
            left join MesaJpaEntity m on m.centerId = c.id
            left join EmpadronamientoJpaEntity v on v.tableId = m.id
            where c.electionId = :eleccion
            group by c.departmentCode, c.municipalityCode
            order by c.municipalityCode
            """)
    List<EmpadronadosMunicipio> contarPorMunicipio(@Param("eleccion") long eleccion);
}
