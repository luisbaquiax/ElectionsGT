package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.CentroConOcupacion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
class CentroPersistenceAdapter implements ICentroRepository {

    private final CentroJpaRepository repositorio;

    @Override
    public Optional<Centro> buscar(long eleccionId, String codigo) {
        return repositorio.findByElectionIdAndCode(eleccionId, codigo)
                .map(CentroPersistenceMapper::aDominio);
    }

    @Override
    public Optional<CentroConOcupacion> buscarConOcupacion(long eleccionId, String codigo) {
        return repositorio.buscarConOcupacion(eleccionId, codigo)
                .map(CentroPersistenceMapper::aDominio);
    }

    @Override
    public Pagina<CentroConOcupacion> listar(long eleccionId, SolicitudPagina solicitud) {
        return Paginacion.convertir(repositorio
                .listarConOcupacion(eleccionId, Paginacion.pedir(solicitud, Sort.by("code")))
                .map(CentroPersistenceMapper::aDominio));
    }

    @Override
    public boolean hayOtroEnMunicipio(Centro centro) {
        return repositorio.existsByElectionIdAndMunicipalityCodeAndIdNot(
                centro.eleccionId(),
                centro.municipio(),
                centro.id());
    }

    @Override
    public Set<String> municipiosConCentros(long eleccionId) {
        return repositorio.municipios(eleccionId);
    }

    @Override
    public List<String> codigosSinMesas(long eleccionId) {
        return repositorio.codigosSinMesas(eleccionId);
    }

    @Override
    public Centro guardar(Centro centro) {
        try {
            return CentroPersistenceMapper.aDominio(
                    repositorio.saveAndFlush(CentroPersistenceMapper.aEntidad(centro)));
        } catch (DataIntegrityViolationException ex) {
            if (Restricciones.incumplida(ex).equals("uq_polling_center_code"))
                throw new ConflictException(
                        "centro-codigo-repetido",
                        "Ya existe un centro con ese código en la elección.");
            throw ex;
        }
    }

    @Override
    public void eliminar(long id) {
        repositorio.deleteById(id);
    }
}
