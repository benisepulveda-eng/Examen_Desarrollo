package cl.duoc.ecoprint.controller;

import cl.duoc.ecoprint.exception.PersistenciaException;
import cl.duoc.ecoprint.exception.ValidacionException;
import cl.duoc.ecoprint.model.Afiche;
import cl.duoc.ecoprint.model.Cliente;
import cl.duoc.ecoprint.model.Documento;
import cl.duoc.ecoprint.model.EstadoOrden;
import cl.duoc.ecoprint.model.OrdenImpresion;
import cl.duoc.ecoprint.repository.EcoPrintRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class OrdenFormController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCopias;
    @FXML private ComboBox<EstadoOrden> cmbEstado;
    @FXML private ComboBox<String> cmbTipo;

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private VBox boxNuevoCliente;
    @FXML private TextField txtCliCodigo;
    @FXML private TextField txtCliNombre;
    @FXML private TextField txtCliCorreo;

    @FXML private VBox boxDocumento;
    @FXML private TextField txtPaginas;
    @FXML private ComboBox<String> cmbModalidad;

    @FXML private VBox boxAfiche;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private ComboBox<String> cmbAcabado;

    private EcoPrintRepository repository;
    private OrdenImpresion ordenOriginal;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Documento", "Afiche"));
        cmbModalidad.setItems(FXCollections.observableArrayList(Documento.MODALIDAD_BN, Documento.MODALIDAD_COLOR));
        cmbTamano.setItems(FXCollections.observableArrayList(Afiche.TAMANO_A3, Afiche.TAMANO_A2));
        cmbAcabado.setItems(FXCollections.observableArrayList(Afiche.ACABADO_MATE, Afiche.ACABADO_BRILLANTE));

        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposPorTipo(newVal));
        chkNuevoCliente.selectedProperty().addListener((obs, oldVal, isNew) -> actualizarSeccionCliente(isNew));

        cmbTipo.setValue("Documento");
        cmbModalidad.setValue(Documento.MODALIDAD_BN);
        cmbTamano.setValue(Afiche.TAMANO_A3);
        cmbAcabado.setValue(Afiche.ACABADO_MATE);
        actualizarSeccionCliente(false);
    }

    public void inicializarDatos(EcoPrintRepository repository, OrdenImpresion ordenEditar) {
        this.repository = repository;
        this.ordenOriginal = ordenEditar;

        try {
            cmbCliente.setItems(FXCollections.observableArrayList(repository.listarClientes()));
        } catch (PersistenciaException e) {
            mostrarError("Error de conexión", e.getMessage());
        }

        if (ordenEditar == null) {
            lblTitulo.setText("Registrar Nueva Orden");
            cmbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.PENDIENTE));
            cmbEstado.setValue(EstadoOrden.PENDIENTE);
            cmbEstado.setDisable(true);
        } else {
            lblTitulo.setText("Editar Orden " + ordenEditar.getCodigo());
            txtCodigo.setText(ordenEditar.getCodigo());
            txtCodigo.setDisable(true);
            cmbTipo.setDisable(true);
            txtDescripcion.setText(ordenEditar.getDescripcion());
            txtCopias.setText(String.valueOf(ordenEditar.getCantidadCopias()));
            cmbCliente.setValue(ordenEditar.getCliente());

            if (ordenEditar.getEstado() == EstadoOrden.PENDIENTE) {
                cmbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.PENDIENTE, EstadoOrden.EN_PROCESO));
            } else if (ordenEditar.getEstado() == EstadoOrden.EN_PROCESO) {
                cmbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.EN_PROCESO, EstadoOrden.FINALIZADA));
            } else {
                cmbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.FINALIZADA));
                cmbEstado.setDisable(true);
            }
            cmbEstado.setValue(ordenEditar.getEstado());

            if (ordenEditar instanceof Documento) {
                Documento doc = (Documento) ordenEditar;
                cmbTipo.setValue("Documento");
                txtPaginas.setText(String.valueOf(doc.getNumeroPaginas()));
                cmbModalidad.setValue(doc.getModalidad());
            } else if (ordenEditar instanceof Afiche) {
                Afiche afiche = (Afiche) ordenEditar;
                cmbTipo.setValue("Afiche");
                cmbTamano.setValue(afiche.getTamano());
                cmbAcabado.setValue(afiche.getAcabado());
            }
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esDocumento = "Documento".equals(tipo);
        boxDocumento.setDisable(!esDocumento);
        boxDocumento.setOpacity(esDocumento ? 1.0 : 0.45);
        boxAfiche.setDisable(esDocumento);
        boxAfiche.setOpacity(esDocumento ? 0.45 : 1.0);
    }

    private void actualizarSeccionCliente(boolean nuevo) {
        cmbCliente.setDisable(nuevo);
        boxNuevoCliente.setDisable(!nuevo);
        boxNuevoCliente.setManaged(nuevo);
        boxNuevoCliente.setVisible(nuevo);
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String descripcion = txtDescripcion.getText().trim();
            int copias = parsearEntero(txtCopias.getText(), "La cantidad de copias debe ser un número entero.");
            EstadoOrden estado = cmbEstado.getValue();
            Cliente cliente = obtenerClienteSeleccionado();

            OrdenImpresion orden;
            if ("Documento".equals(cmbTipo.getValue())) {
                int paginas = parsearEntero(txtPaginas.getText(), "El número de páginas debe ser un número entero.");
                orden = new Documento(codigo, descripcion, copias, estado, cliente, paginas, cmbModalidad.getValue());
            } else {
                orden = new Afiche(codigo, descripcion, copias, estado, cliente, cmbTamano.getValue(), cmbAcabado.getValue());
            }

            if (ordenOriginal == null) {
                repository.registrarOrden(orden);
            } else {
                repository.actualizarOrden(orden);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionException | PersistenciaException e) {
            mostrarError("Error al guardar", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        guardadoExitoso = false;
        cerrarVentana();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private Cliente obtenerClienteSeleccionado() throws ValidacionException {
        if (chkNuevoCliente.isSelected()) {
            return new Cliente(
                    txtCliCodigo.getText().trim().toUpperCase(),
                    txtCliNombre.getText().trim(),
                    txtCliCorreo.getText().trim()
            );
        }
        Cliente seleccionado = cmbCliente.getValue();
        if (seleccionado == null) {
            throw new ValidacionException("Debe seleccionar un cliente existente o registrar uno nuevo.");
        }
        return seleccionado;
    }

    private int parsearEntero(String texto, String mensajeError) throws ValidacionException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new ValidacionException(mensajeError);
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}