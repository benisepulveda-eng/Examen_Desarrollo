package cl.duoc.ecoprint.controller;

import cl.duoc.ecoprint.exception.PersistenciaException;
import cl.duoc.ecoprint.exception.ValidacionException;
import cl.duoc.ecoprint.model.EstadoOrden;
import cl.duoc.ecoprint.model.OrdenImpresion;
import cl.duoc.ecoprint.repository.EcoPrintRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenImpresion> tblOrdenes;
    @FXML private TableColumn<OrdenImpresion, String> colCodigo;
    @FXML private TableColumn<OrdenImpresion, String> colTipo;
    @FXML private TableColumn<OrdenImpresion, String> colCliente;
    @FXML private TableColumn<OrdenImpresion, String> colEstado;
    @FXML private TableColumn<OrdenImpresion, String> colValor;

    private final ObservableList<OrdenImpresion> listaOrdenes = FXCollections.observableArrayList();
    private final NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
    private EcoPrintRepository repository;

    public void setRepository(EcoPrintRepository repository) {
        this.repository = repository;
        cargarOrdenes();
    }

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado().getEtiqueta()));
        colValor.setCellValueFactory(data -> new SimpleStringProperty(formatoCLP.format(data.getValue().calcularValor())));

        tblOrdenes.setItems(listaOrdenes);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> filtrarOrdenes(newVal));
    }

    private void cargarOrdenes() {
        if (repository == null) {
            return;
        }
        try {
            List<OrdenImpresion> ordenes = repository.listarOrdenes();
            listaOrdenes.setAll(ordenes);
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión", e.getMessage());
        }
    }

    private void filtrarOrdenes(String criterio) {
        if (repository == null) {
            return;
        }
        try {
            List<OrdenImpresion> filtradas = repository.buscarOrdenes(criterio);
            listaOrdenes.setAll(filtradas);
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de búsqueda", e.getMessage());
        }
    }

    @FXML
    private void onNuevaOrden() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarOrden() {
        OrdenImpresion seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una orden de la tabla para editar.");
            return;
        }
        if (seleccionada.getEstado() == EstadoOrden.FINALIZADA) {
            mostrarAlerta(Alert.AlertType.WARNING, "Orden bloqueada",
                    "Una orden en estado Finalizada no puede ser editada.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminarOrden() {
        OrdenImpresion seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una orden de la tabla para eliminar.");
            return;
        }
        if (seleccionada.getEstado() == EstadoOrden.FINALIZADA) {
            mostrarAlerta(Alert.AlertType.WARNING, "Orden bloqueada",
                    "Una orden en estado Finalizada no puede ser eliminada.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Desea eliminar la orden " + seleccionada.getCodigo() + "?");
        confirm.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirm.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada.getCodigo());
                filtrarOrdenes(txtBuscar.getText());
            } catch (ValidacionException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void onVerResumen() {
        OrdenImpresion seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Sin selección", "Seleccione una orden para ver su resumen.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Resumen de Orden", seleccionada.obtenerResumen());
    }

    private void abrirFormulario(OrdenImpresion ordenEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/ecoprint/view/OrdenFormView.fxml"));
            Parent root = loader.load();

            OrdenFormController controller = loader.getController();
            controller.inicializarDatos(repository, ordenEditar);

            Stage stage = new Stage();
            stage.setTitle(ordenEditar == null ? "EcoPrint - Nueva Orden" : "EcoPrint - Editar Orden");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                filtrarOrdenes(txtBuscar.getText());
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}