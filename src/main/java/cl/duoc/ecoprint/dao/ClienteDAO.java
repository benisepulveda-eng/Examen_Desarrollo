package cl.duoc.ecoprint.dao;

import cl.duoc.ecoprint.exception.PersistenciaException;
import cl.duoc.ecoprint.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDAO {
    List<Cliente> listarTodos() throws PersistenciaException;
    Optional<Cliente> buscarPorCodigo(String codigo) throws PersistenciaException;
    void insertar(Cliente cliente) throws PersistenciaException;
}
