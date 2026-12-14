package cl.duoc.clinica.controller;

import cl.duoc.clinica.exception.AccesoDatosException;
import cl.duoc.clinica.model.Enfermero;
import cl.duoc.clinica.model.Especialidad;
import cl.duoc.clinica.model.Medico;
import cl.duoc.clinica.model.Profesional;
import cl.duoc.clinica.model.Turno;
import cl.duoc.clinica.repository.ClinicaRepository;
import cl.duoc.clinica.util.Validador;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la vista secundaria de profesionales (CRUD completo).
 * Según el tipo elegido muestra el campo de especialidad (médico) o de turno (enfermero).
 */
public class ProfesionalesController {

    private static final String TIPO_MEDICO = "Médico";
    private static final String TIPO_ENFERMERO = "Enfermero";

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private Label lblEspecialidad;
    @FXML private ComboBox<Especialidad> cmbEspecialidad;
    @FXML private Label lblTurno;
    @FXML private ComboBox<Turno> cmbTurno;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Profesional> tablaProfesionales;
    @FXML private TableColumn<Profesional, String> colTipo;
    @FXML private TableColumn<Profesional, String> colRut;
    @FXML private TableColumn<Profesional, String> colNombre;
    @FXML private TableColumn<Profesional, String> colDetalle;
    @FXML private TableColumn<Profesional, String> colValor;

    private final ClinicaRepository repository = new ClinicaRepository();
    private final ObservableList<Profesional> profesionales = FXCollections.observableArrayList();
    private final NumberFormat formatoPesos = NumberFormat.getIntegerInstance(Locale.of("es", "CL"));
    private Profesional profesionalPendiente;

    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll(TIPO_MEDICO, TIPO_ENFERMERO);
        cmbTurno.getItems().addAll(Turno.values());

        // Solo se muestra el campo que corresponde al tipo elegido
        BooleanBinding esMedico = cmbTipo.valueProperty().isEqualTo(TIPO_MEDICO);
        BooleanBinding esEnfermero = cmbTipo.valueProperty().isEqualTo(TIPO_ENFERMERO);
        lblEspecialidad.visibleProperty().bind(esMedico);
        lblEspecialidad.managedProperty().bind(esMedico);
        cmbEspecialidad.visibleProperty().bind(esMedico);
        cmbEspecialidad.managedProperty().bind(esMedico);
        lblTurno.visibleProperty().bind(esEnfermero);
        lblTurno.managedProperty().bind(esEnfermero);
        cmbTurno.visibleProperty().bind(esEnfermero);
        cmbTurno.managedProperty().bind(esEnfermero);

        colTipo.setCellValueFactory(c -> new SimpleStringProperty(
                "MEDICO".equals(c.getValue().getTipo()) ? TIPO_MEDICO : TIPO_ENFERMERO));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colValor.setCellValueFactory(c ->
                new SimpleStringProperty("$" + formatoPesos.format(c.getValue().calcularValor())));
        tablaProfesionales.setItems(profesionales);

        btnActualizar.disableProperty().bind(tablaProfesionales.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaProfesionales.getSelectionModel().selectedItemProperty().isNull());
        // Al editar, el tipo no se puede cambiar (un médico no pasa a ser enfermero)
        cmbTipo.disableProperty().bind(tablaProfesionales.getSelectionModel().selectedItemProperty().isNotNull());

        tablaProfesionales.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarFormulario(seleccionado);
            }
        });

        try {
            cmbEspecialidad.setItems(FXCollections.observableArrayList(repository.listarEspecialidades()));
        } catch (AccesoDatosException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
        recargar();
        aplicarPreseleccionProfesional();
    }

    /**
     * Recibe un profesional desde otra vista para preseleccionarlo al abrir la ventana.
     */
    public void preseleccionarProfesional(Profesional profesional) {
        this.profesionalPendiente = profesional;
        if (tablaProfesionales != null && profesional != null) {
            aplicarPreseleccionProfesional();
        }
    }

    private void aplicarPreseleccionProfesional() {
        if (profesionalPendiente == null || tablaProfesionales == null) {
            return;
        }
        tablaProfesionales.getItems().stream()
                .filter(p -> p.getIdProfesional() == profesionalPendiente.getIdProfesional())
                .findFirst()
                .ifPresent(p -> {
                    tablaProfesionales.getSelectionModel().select(p);
                    tablaProfesionales.scrollTo(p);
                });
        profesionalPendiente = null;
    }

    private void recargar() {
        try {
            profesionales.setAll(repository.listarProfesionales());
        } catch (AccesoDatosException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            repository.guardarProfesional(construirDesdeFormulario(0));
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
        Profesional seleccionado = tablaProfesionales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        try {
            repository.guardarProfesional(construirDesdeFormulario(seleccionado.getIdProfesional()));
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
        Profesional seleccionado = tablaProfesionales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar a " + seleccionado.getNombre() + "?", ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                repository.eliminarProfesional(seleccionado.getIdProfesional());
                recargar();
                limpiarFormulario();
            } catch (AccesoDatosException e) {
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

    /**
     * Arma un Medico o un Enfermero según el tipo elegido.
     * El modelo valida que el médico tenga especialidad y el enfermero turno.
     */
    private Profesional construirDesdeFormulario(int idProfesional) {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de profesional.");
        }
        String rut = txtRut.getText() == null ? "" : txtRut.getText().trim();
        if (!Validador.rutConFormatoValido(rut)) {
            throw new IllegalArgumentException(
                    "El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
        if (TIPO_MEDICO.equals(tipo)) {
            return new Medico(idProfesional, rut, txtNombre.getText(), cmbEspecialidad.getValue());
        }
        return new Enfermero(idProfesional, rut, txtNombre.getText(), cmbTurno.getValue());
    }

    private void cargarFormulario(Profesional p) {
        txtRut.setText(p.getRut());
        txtNombre.setText(p.getNombre());
        if (p instanceof Medico m) {
            cmbTipo.setValue(TIPO_MEDICO);
            cmbEspecialidad.getItems().stream()
                    .filter(e -> e.getIdEspecialidad() == m.getEspecialidad().getIdEspecialidad())
                    .findFirst().ifPresent(cmbEspecialidad::setValue);
            cmbTurno.setValue(null);
        } else if (p instanceof Enfermero en) {
            cmbTipo.setValue(TIPO_ENFERMERO);
            cmbTurno.setValue(en.getTurno());
            cmbEspecialidad.setValue(null);
        }
    }

    private void limpiarFormulario() {
        tablaProfesionales.getSelectionModel().clearSelection();
        cmbTipo.setValue(null);
        txtRut.clear();
        txtNombre.clear();
        cmbEspecialidad.setValue(null);
        cmbTurno.setValue(null);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}