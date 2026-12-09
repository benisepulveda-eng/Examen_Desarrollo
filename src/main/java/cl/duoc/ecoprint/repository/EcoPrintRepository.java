package cl.duoc.ecoprint.repository;

import cl.duoc.ecoprint.dao.ClienteDAO;
import cl.duoc.ecoprint.dao.OrdenDAO;
import cl.duoc.ecoprint.exception.PersistenciaException;
import cl.duoc.ecoprint.exception.ValidacionException;
import cl.duoc.ecoprint.model.Afiche;
import cl.duoc.ecoprint.model.Cliente;
import cl.duoc.ecoprint.model.Documento;
import cl.duoc.ecoprint.model.EstadoOrden;
import cl.duoc.ecoprint.model.OrdenImpresion;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EcoPrintRepository {

    private final OrdenDAO ordenDAO;
    private final ClienteDAO clienteDAO;

    public EcoPrintRepository(OrdenDAO ordenDAO, ClienteDAO clienteDAO) {
        this.ordenDAO = ordenDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDAO.listarTodos();
    }

    public void registrarCliente(Cliente cliente) throws ValidacionException, PersistenciaException {
        validarCliente(cliente);
        if (clienteDAO.buscarPorCodigo(cliente.getCodigo()).isPresent()) {
            throw new ValidacionException("Ya existe un cliente con el código " + cliente.getCodigo() + ".");
        }
        clienteDAO.insertar(cliente);
    }

    public List<OrdenImpresion> listarOrdenes() throws PersistenciaException {
        return ordenDAO.listarTodas();
    }

    public void registrarOrden(OrdenImpresion orden) throws ValidacionException, PersistenciaException {
        validarOrden(orden);
        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new ValidacionException("Toda orden nueva debe iniciar en estado Pendiente.");
        }
        if (ordenDAO.buscarPorCodigo(orden.getCodigo()).isPresent()) {
            throw new ValidacionException("Ya existe una orden con el código " + orden.getCodigo() + ".");
        }
        if (clienteDAO.buscarPorCodigo(orden.getCliente().getCodigo()).isEmpty()) {
            validarCliente(orden.getCliente());
            clienteDAO.insertar(orden.getCliente());
        }
        ordenDAO.insertar(orden);
    }

    public void actualizarOrden(OrdenImpresion ordenActualizada) throws ValidacionException, PersistenciaException {
        validarOrden(ordenActualizada);
        Optional<OrdenImpresion> existenteOpt = ordenDAO.buscarPorCodigo(ordenActualizada.getCodigo());
        if (existenteOpt.isEmpty()) {
            throw new ValidacionException("La orden " + ordenActualizada.getCodigo() + " no existe.");
        }
        OrdenImpresion existente = existenteOpt.get();

        if (existente.getEstado() == EstadoOrden.FINALIZADA) {
            throw new ValidacionException("No se puede editar una orden en estado Finalizada.");
        }
        if (!existente.getEstado().puedeAvanzarA(ordenActualizada.getEstado())) {
            throw new ValidacionException(
                    "Transición de estado no permitida: desde " +
                            existente.getEstado().getEtiqueta() + " solo puede avanzar al estado siguiente."
            );
        }

        if (clienteDAO.buscarPorCodigo(ordenActualizada.getCliente().getCodigo()).isEmpty()) {
            validarCliente(ordenActualizada.getCliente());
            clienteDAO.insertar(ordenActualizada.getCliente());
        }
        ordenDAO.actualizar(ordenActualizada);
    }

    public void eliminarOrden(String codigo) throws ValidacionException, PersistenciaException {
        Optional<OrdenImpresion> existenteOpt = ordenDAO.buscarPorCodigo(codigo);
        if (existenteOpt.isEmpty()) {
            throw new ValidacionException("No se encontró la orden " + codigo + ".");
        }
        if (existenteOpt.get().getEstado() == EstadoOrden.FINALIZADA) {
            throw new ValidacionException("No se puede eliminar una orden en estado Finalizada.");
        }
        ordenDAO.eliminar(codigo);
    }

    public List<OrdenImpresion> buscarOrdenes(String criterio) throws PersistenciaException {
        List<OrdenImpresion> todas = ordenDAO.listarTodas();
        if (criterio == null || criterio.isBlank()) {
            return todas;
        }
        String filtro = criterio.trim().toLowerCase();
        List<OrdenImpresion> resultado = new ArrayList<>();
        for (OrdenImpresion o : todas) {
            if (o.getCodigo().toLowerCase().contains(filtro)
                    || o.getCliente().getNombre().toLowerCase().contains(filtro)) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    public List<OrdenImpresion> buscarOrdenes(Cliente cliente) throws PersistenciaException {
        List<OrdenImpresion> resultado = new ArrayList<>();
        if (cliente == null) {
            return resultado;
        }
        for (OrdenImpresion o : ordenDAO.listarTodas()) {
            if (o.getCliente().equals(cliente)) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    public int calcularTotalPolimorfico(List<OrdenImpresion> ordenes) {
        int total = 0;
        for (OrdenImpresion orden : ordenes) {
            total += orden.calcularValor();
        }
        return total;
    }

    private void validarCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("Debe seleccionar o registrar un cliente.");
        }
        if (cliente.getCodigo() == null || !cliente.getCodigo().trim().matches("^CLI-\\d{4}$")) {
            throw new ValidacionException("El código de cliente debe tener formato CLI-0001.");
        }
        if (cliente.getNombre() == null || cliente.getNombre().isBlank()) {
            throw new ValidacionException("El nombre del cliente es obligatorio.");
        }
        if (cliente.getCorreo() == null || !cliente.getCorreo().trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidacionException("El correo del cliente debe tener un formato válido.");
        }
    }

    private void validarOrden(OrdenImpresion orden) throws ValidacionException {
        if (orden == null) {
            throw new ValidacionException("La orden no puede ser nula.");
        }
        if (orden.getCodigo() == null || !orden.getCodigo().trim().matches("^IMP-\\d{4}$")) {
            throw new ValidacionException("El código de orden debe tener formato IMP-0001.");
        }
        if (orden.getDescripcion() == null || orden.getDescripcion().isBlank()) {
            throw new ValidacionException("La descripción de la orden es obligatoria.");
        }
        if (orden.getCantidadCopias() < 1 || orden.getCantidadCopias() > 100) {
            throw new ValidacionException("La cantidad de copias debe estar entre 1 y 100.");
        }
        if (orden.getEstado() == null) {
            throw new ValidacionException("Debe especificar un estado válido.");
        }
        validarCliente(orden.getCliente());

        if (orden instanceof Documento) {
            Documento doc = (Documento) orden;
            if (doc.getNumeroPaginas() < 1 || doc.getNumeroPaginas() > 500) {
                throw new ValidacionException("El número de páginas debe estar entre 1 y 500.");
            }
            if (!Documento.MODALIDAD_BN.equals(doc.getModalidad())
                    && !Documento.MODALIDAD_COLOR.equals(doc.getModalidad())) {
                throw new ValidacionException("La modalidad debe ser 'Blanco y negro' o 'Color'.");
            }
        } else if (orden instanceof Afiche) {
            Afiche afiche = (Afiche) orden;
            if (!Afiche.TAMANO_A3.equals(afiche.getTamano())
                    && !Afiche.TAMANO_A2.equals(afiche.getTamano())) {
                throw new ValidacionException("El tamaño del afiche debe ser A3 o A2.");
            }
            if (!Afiche.ACABADO_MATE.equals(afiche.getAcabado())
                    && !Afiche.ACABADO_BRILLANTE.equals(afiche.getAcabado())) {
                throw new ValidacionException("El acabado del afiche debe ser Mate o Brillante.");
            }
        }
    }
}