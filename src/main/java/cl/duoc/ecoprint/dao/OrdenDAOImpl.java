package cl.duoc.ecoprint.dao;

import cl.duoc.ecoprint.db.ConexionDB;
import cl.duoc.ecoprint.exception.PersistenciaException;
import cl.duoc.ecoprint.model.Afiche;
import cl.duoc.ecoprint.model.Cliente;
import cl.duoc.ecoprint.model.Documento;
import cl.duoc.ecoprint.model.EstadoOrden;
import cl.duoc.ecoprint.model.OrdenImpresion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrdenDAOImpl implements OrdenDAO {

    private static final String SQL_SELECT_VISTA =
            "SELECT codigo, tipo_orden, descripcion, cantidad_copias, estado, " +
                    "numero_paginas, modalidad, tamano, acabado, " +
                    "cli_codigo, cli_nombre, cli_correo " +
                    "FROM v_ordenes_detalle ";

    @Override
    public List<OrdenImpresion> listarTodas() throws PersistenciaException {
        String sql = SQL_SELECT_VISTA + "ORDER BY codigo";
        List<OrdenImpresion> ordenes = new ArrayList<>();

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ordenes.add(mapearOrden(rs));
            }
            return ordenes;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las órdenes: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<OrdenImpresion> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SQL_SELECT_VISTA + "WHERE codigo = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearOrden(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la orden: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(OrdenImpresion orden) throws PersistenciaException {
        String sqlOrden = "INSERT INTO ordenes_impresion " +
                "(codigo, tipo_orden_id, descripcion, cantidad_copias, estado_id, cliente_codigo) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion()) {
            conn.setAutoCommit(false);

            try {
                int tipoId = (orden instanceof Documento) ? 1 : 2;
                int estadoId = obtenerEstadoId(orden.getEstado());

                try (PreparedStatement psOrden = conn.prepareStatement(sqlOrden)) {
                    psOrden.setString(1, orden.getCodigo());
                    psOrden.setInt(2, tipoId);
                    psOrden.setString(3, orden.getDescripcion());
                    psOrden.setInt(4, orden.getCantidadCopias());
                    psOrden.setInt(5, estadoId);
                    psOrden.setString(6, orden.getCliente().getCodigo());
                    psOrden.executeUpdate();
                }

                if (orden instanceof Documento) {
                    Documento doc = (Documento) orden;
                    String sqlDoc = "INSERT INTO documentos (codigo, tipo_orden_id, numero_paginas, modalidad_id) VALUES (?, 1, ?, ?)";
                    try (PreparedStatement psDoc = conn.prepareStatement(sqlDoc)) {
                        psDoc.setString(1, doc.getCodigo());
                        psDoc.setInt(2, doc.getNumeroPaginas());
                        psDoc.setInt(3, obtenerModalidadId(doc.getModalidad()));
                        psDoc.executeUpdate();
                    }
                } else if (orden instanceof Afiche) {
                    Afiche afiche = (Afiche) orden;
                    String sqlAfiche = "INSERT INTO afiches (codigo, tipo_orden_id, tamano_id, acabado_id) VALUES (?, 2, ?, ?)";
                    try (PreparedStatement psAfiche = conn.prepareStatement(sqlAfiche)) {
                        psAfiche.setString(1, afiche.getCodigo());
                        psAfiche.setInt(2, obtenerTamanoId(afiche.getTamano()));
                        psAfiche.setInt(3, obtenerAcabadoId(afiche.getAcabado()));
                        psAfiche.executeUpdate();
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar la orden: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(OrdenImpresion orden) throws PersistenciaException {
        String sqlOrden = "UPDATE ordenes_impresion SET " +
                "descripcion = ?, cantidad_copias = ?, estado_id = ?, cliente_codigo = ? " +
                "WHERE codigo = ?";

        try (Connection conn = ConexionDB.obtenerConexion()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement psOrden = conn.prepareStatement(sqlOrden)) {
                    psOrden.setString(1, orden.getDescripcion());
                    psOrden.setInt(2, orden.getCantidadCopias());
                    psOrden.setInt(3, obtenerEstadoId(orden.getEstado()));
                    psOrden.setString(4, orden.getCliente().getCodigo());
                    psOrden.setString(5, orden.getCodigo());
                    psOrden.executeUpdate();
                }

                if (orden instanceof Documento) {
                    Documento doc = (Documento) orden;
                    String sqlDoc = "UPDATE documentos SET numero_paginas = ?, modalidad_id = ? WHERE codigo = ?";
                    try (PreparedStatement psDoc = conn.prepareStatement(sqlDoc)) {
                        psDoc.setInt(1, doc.getNumeroPaginas());
                        psDoc.setInt(2, obtenerModalidadId(doc.getModalidad()));
                        psDoc.setString(3, doc.getCodigo());
                        psDoc.executeUpdate();
                    }
                } else if (orden instanceof Afiche) {
                    Afiche afiche = (Afiche) orden;
                    String sqlAfiche = "UPDATE afiches SET tamano_id = ?, acabado_id = ? WHERE codigo = ?";
                    try (PreparedStatement psAfiche = conn.prepareStatement(sqlAfiche)) {
                        psAfiche.setInt(1, obtenerTamanoId(afiche.getTamano()));
                        psAfiche.setInt(2, obtenerAcabadoId(afiche.getAcabado()));
                        psAfiche.setString(3, afiche.getCodigo());
                        psAfiche.executeUpdate();
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la orden: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM ordenes_impresion WHERE codigo = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la orden " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la orden: " + e.getMessage(), e);
        }
    }

    private OrdenImpresion mapearOrden(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("cli_codigo"),
                rs.getString("cli_nombre"),
                rs.getString("cli_correo")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_orden");
        String descripcion = rs.getString("descripcion");
        int copias = rs.getInt("cantidad_copias");
        EstadoOrden estado = EstadoOrden.fromEtiqueta(rs.getString("estado"));

        if ("Documento".equalsIgnoreCase(tipo)) {
            int paginas = rs.getInt("numero_paginas");
            String modalidad = rs.getString("modalidad");
            return new Documento(codigo, descripcion, copias, estado, cliente, paginas, modalidad);
        } else {
            String tamano = rs.getString("tamano");
            String acabado = rs.getString("acabado");
            return new Afiche(codigo, descripcion, copias, estado, cliente, tamano, acabado);
        }
    }

    private int obtenerEstadoId(EstadoOrden estado) {
        if (estado == EstadoOrden.PENDIENTE) {
            return 1;
        } else if (estado == EstadoOrden.EN_PROCESO) {
            return 2;
        } else {
            return 3;
        }
    }

    private int obtenerModalidadId(String modalidad) {
        if (Documento.MODALIDAD_COLOR.equalsIgnoreCase(modalidad)) {
            return 2;
        }
        return 1; // Blanco y negro
    }

    private int obtenerTamanoId(String tamano) {
        if (Afiche.TAMANO_A2.equalsIgnoreCase(tamano)) {
            return 2;
        }
        return 1; // A3
    }

    private int obtenerAcabadoId(String acabado) {
        if (Afiche.ACABADO_BRILLANTE.equalsIgnoreCase(acabado)) {
            return 2;
        }
        return 1; // Mate
    }
}