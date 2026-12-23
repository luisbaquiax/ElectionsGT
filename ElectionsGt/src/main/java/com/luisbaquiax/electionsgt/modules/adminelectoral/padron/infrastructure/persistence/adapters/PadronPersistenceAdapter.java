package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.persistence.adapters;

import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.exceptions.AlreadyRegisteredToVoteException;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronadosMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.FiltroUbicacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.persistence.Paginacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.persistence.Restricciones;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.models.Empadronamiento;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.readmodel.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.persistence.mappers.EmpadronamientoPersistenceMapper;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.persistence.repositories.EmpadronamientoJpaRepository;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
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
                throw new AlreadyRegisteredToVoteException();
            throw ex;
        }
    }
}
