package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronadosMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.FiltroUbicacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.padron.EmpadronarUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Empadronamiento;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
class PadronPersistenceAdapter implements IPadronRepository {

    private final EmpadronamientoJpaRepository repositorio;

    @Override
    public boolean existe(long eleccionId, Cui ciudadano) {
        return repositorio.existsByElectionIdAndCitizenCui(eleccionId, ciudadano.valor());
    }

    @Override
    public Optional<EmpadronamientoDetalle> buscar(long eleccionId, Cui ciudadano) {
        return repositorio.buscar(eleccionId, ciudadano.valor())
                .map(EmpadronamientoPersistenceMapper::aDominio);
    }

    @Override
    public Pagina<EmpadronamientoDetalle> listar(
            long eleccionId,
            FiltroUbicacion filtro,
            SolicitudPagina solicitud) {

        return Paginacion.convertir(repositorio
                .listar(
                        eleccionId,
                        filtro.departamento(),
                        filtro.municipio(),
                        filtro.centro(),
                        filtro.mesa(),
                        Paginacion.pedir(solicitud, Sort.unsorted()))
                .map(EmpadronamientoPersistenceMapper::aDominio));
    }

    @Override
    public List<EmpadronadosMunicipio> contarPorMunicipio(long eleccionId) {
        return repositorio.contarPorMunicipio(eleccionId);
    }

    @Override
    public Empadronamiento guardar(Empadronamiento empadronamiento) {
        try {
            return EmpadronamientoPersistenceMapper.aDominio(repositorio.saveAndFlush(
                    EmpadronamientoPersistenceMapper.aEntidad(empadronamiento)));
        } catch (DataIntegrityViolationException ex) {
            if (Restricciones.incumplida(ex).equals("uq_voter_registration"))
                throw EmpadronarUseCase.yaEmpadronado();
            throw ex;
        }
    }
}
