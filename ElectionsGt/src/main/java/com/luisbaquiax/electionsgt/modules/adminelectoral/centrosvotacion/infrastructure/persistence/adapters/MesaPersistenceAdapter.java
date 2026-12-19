package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.persistence.adapters;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Mesa;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.persistence.mappers.MesaPersistenceMapper;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.persistence.repositories.MesaJpaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.Paginacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.Restricciones;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
class MesaPersistenceAdapter implements IMesaRepository {

    private final MesaJpaRepository repositorio;

    @Override
    public Optional<Mesa> buscar(long centroId, String codigo) {
        return repositorio.findByCenterIdAndCode(centroId, codigo)
                .map(MesaPersistenceMapper::aDominio);
    }

    @Override
    public Pagina<Mesa> listar(long centroId, SolicitudPagina solicitud) {
        return Paginacion.convertir(repositorio
                .findByCenterId(centroId, Paginacion.pedir(solicitud, Sort.by("code")))
                .map(MesaPersistenceMapper::aDominio));
    }

    @Override
    public Optional<Long> buscarConMasLugares(long eleccionId, String municipio) {
        return repositorio.buscarConMasLugares(eleccionId, municipio);
    }

    @Override
    public boolean ocuparLugar(long id) {
        return repositorio.ocuparLugar(id) == 1;
    }

    @Override
    public Mesa guardar(Mesa mesa) {
        try {
            return MesaPersistenceMapper.aDominio(
                    repositorio.saveAndFlush(MesaPersistenceMapper.aEntidad(mesa)));
        } catch (DataIntegrityViolationException ex) {
            if (Restricciones.incumplida(ex).equals("uq_polling_table_code"))
                throw new ConflictException(
                        "mesa-codigo-repetido",
                        "Ya existe una mesa con ese código en el centro.");
            throw ex;
        }
    }

    @Override
    public void eliminar(long id) {
        repositorio.deleteById(id);
    }
}
