package cl.duoc.ecoprint.dao;

import cl.duoc.ecoprint.exception.PersistenciaException;
import cl.duoc.ecoprint.model.OrdenImpresion;

import java.util.List;
import java.util.Optional;

public interface OrdenDAO {
    List<OrdenImpresion> listarTodas() throws PersistenciaException;
    Optional<OrdenImpresion> buscarPorCodigo(String codigo) throws PersistenciaException;
    void insertar(OrdenImpresion orden) throws PersistenciaException;
    void actualizar(OrdenImpresion orden) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
