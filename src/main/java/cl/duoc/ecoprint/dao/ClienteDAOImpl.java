package cl.duoc.ecoprint.dao;

import cl.duoc.ecoprint.db.ConexionDB;
import cl.duoc.ecoprint.exception.PersistenciaException;
import cl.duoc.ecoprint.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        String sql = "SELECT codigo, nombre, correo FROM clientes ORDER BY codigo";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                ));
            }
            return clientes;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar clientes desde la base de datos.", e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT codigo, nombre, correo FROM clientes WHERE codigo = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Cliente(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    ));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar cliente por código.", e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO clientes (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el cliente.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el cliente en la base de datos.", e);
        }
    }
}
