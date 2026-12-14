package cl.duoc.clinica.controller;

import cl.duoc.clinica.exception.AccesoDatosException;
import cl.duoc.clinica.model.Paciente;
import cl.duoc.clinica.repository.ClinicaRepository;
import cl.duoc.clinica.util.Validador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Controlador de la vista secundaria de pacientes (CRUD completo).
 * Igual que MainController: solo habla con el Repository.
 */
public class PacientesController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private DatePicker dpNacimiento;
    @FXML private TextField txtTelefono;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Paciente> tablaPacientes;
    @FXML private TableColumn<Paciente, String> colRut;
    @FXML private TableColumn<Paciente, String> colNombre;
    @FXML private TableColumn<Paciente, String> colNacimiento;
    @FXML private TableColumn<Paciente, String> colEdad;
    @FXML private TableColumn<Paciente, String> colTelefono;

    private final ClinicaRepository repository = new ClinicaRepository();
    private final ObservableList<Paciente> pacientes = FXCollections.observableArrayList();
    private Paciente pacientePendiente;

    @FXML
    private void initialize() {
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colNacimiento.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getFechaNacimiento().format(FORMATO_FECHA)));
        colEdad.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().calcularEdad())));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        tablaPacientes.setItems(pacientes);

        btnActualizar.disableProperty().bind(tablaPacientes.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaPacientes.getSelectionModel().selectedItemProperty().isNull());

        tablaPacientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                txtRut.setText(seleccionado.getRut());
                txtNombre.setText(seleccionado.getNombre());
                dpNacimiento.setValue(seleccionado.getFechaNacimiento());
                txtTelefono.setText(seleccionado.getTelefono());
            }
        });

        recargar();
        aplicarPreseleccionPaciente();
    }

    /**
     * Recibe un paciente desde otra vista para preseleccionarlo al abrir la ventana.
     */
    public void preseleccionarPaciente(Paciente paciente) {
        this.pacientePendiente = paciente;
        if (tablaPacientes != null && paciente != null) {
            aplicarPreseleccionPaciente();
        }
    }

    private void aplicarPreseleccionPaciente() {
        if (pacientePendiente == null || tablaPacientes == null) {
            return;
        }
        tablaPacientes.getItems().stream()
                .filter(p -> p.getIdPaciente() == pacientePendiente.getIdPaciente())
                .findFirst()
                .ifPresent(p -> {
                    tablaPacientes.getSelectionModel().select(p);
                    tablaPacientes.scrollTo(p);
                });
        pacientePendiente = null;
    }

    private void recargar() {
        try {
            pacientes.setAll(repository.listarPacientes());
        } catch (AccesoDatosException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            repository.guardarPaciente(construirDesdeFormulario(0));
            recargar();
            limpiarFormulario();
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos incompletos o inválidos", e.getMessage());
        } catch (AccesoDatosException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo guardar", e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        Paciente seleccionado = tablaPacientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        try {
            repository.guardarPaciente(construirDesdeFormulario(seleccionado.getIdPaciente()));
            recargar();
            limpiarFormulario();
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos incompletos o inválidos", e.getMessage());
        } catch (AccesoDatosException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo actualizar", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Paciente seleccionado = tablaPacientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar al paciente " + seleccionado.getNombre() + "?", ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                repository.eliminarPaciente(seleccionado.getIdPaciente());
                recargar();
                limpiarFormulario();
            } catch (AccesoDatosException e) {
                // Por ejemplo: el paciente tiene citas asociadas
                mostrarAlerta(Alert.AlertType.WARNING, "No se pudo eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
    }

    @FXML
    private void onCerrar() {
        ((Stage) txtRut.getScene().getWindow()).close();
    }

    /** Valida el formato de RUT y teléfono; el resto lo valida el modelo. */
    private Paciente construirDesdeFormulario(int idPaciente) {
        String rut = txtRut.getText() == null ? "" : txtRut.getText().trim();
        if (!Validador.rutConFormatoValido(rut)) {
            throw new IllegalArgumentException(
                    "El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
        String telefono = txtTelefono.getText() == null ? "" : txtTelefono.getText().trim();
        if (!Validador.telefonoValido(telefono)) {
            throw new IllegalArgumentException(
                    "El teléfono debe tener exactamente 9 dígitos (ejemplo: 912345678).");
        }
        return new Paciente(idPaciente, rut, txtNombre.getText(), dpNacimiento.getValue(), telefono);
    }

    private void limpiarFormulario() {
        tablaPacientes.getSelectionModel().clearSelection();
        txtRut.clear();
        txtNombre.clear();
        dpNacimiento.setValue(null);
        txtTelefono.clear();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}