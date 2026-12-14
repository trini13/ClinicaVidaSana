package cl.duoc.clinica.controller;

import cl.duoc.clinica.exception.AccesoDatosException;
import cl.duoc.clinica.exception.CitaDuplicadaException;
import cl.duoc.clinica.model.Cita;
import cl.duoc.clinica.model.Paciente;
import cl.duoc.clinica.model.Profesional;
import cl.duoc.clinica.repository.ClinicaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * CONTROLADOR de la pantalla principal (la "C" de MVC).
 * Recibe los clics y lo que escribe el usuario, y se lo pide al Repository.
 * Nunca habla con un DAO ni con la base de datos directamente.
 */
public class MainController {

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final int LARGO_MAX_MOTIVO = 200; // igual que el VARCHAR(200) de la tabla

    // ---- Componentes de la vista (se enlazan por fx:id con el FXML) ----
    @FXML private ComboBox<Paciente> cmbPaciente;
    @FXML private ComboBox<Profesional> cmbProfesional;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<String> cmbHora;
    @FXML private TextField txtMotivo;
    @FXML private TextField txtBuscar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Label lblResumen;

    @FXML private TableView<Cita> tablaCitas;
    @FXML private TableColumn<Cita, String> colFechaHora;
    @FXML private TableColumn<Cita, String> colPaciente;
    @FXML private TableColumn<Cita, String> colProfesional;
    @FXML private TableColumn<Cita, String> colDetalle;
    @FXML private TableColumn<Cita, String> colMotivo;
    @FXML private TableColumn<Cita, String> colValor;

    private final ClinicaRepository repository = new ClinicaRepository();

    /** Todas las citas cargadas desde la base de datos. */
    private List<Cita> todasLasCitas = List.of();

    /** Lo que muestra la tabla: la tabla se actualiza sola cuando esta lista cambia. */
    private final ObservableList<Cita> citasVisibles = FXCollections.observableArrayList();

    private final NumberFormat formatoPesos = NumberFormat.getIntegerInstance(Locale.of("es", "CL"));

    /** JavaFX llama a este método solo, una vez que el FXML ya está cargado. */
    @FXML
    private void initialize() {
        configurarColumnas();
        tablaCitas.setItems(citasVisibles);

        // Horas disponibles: de 07:00 a 22:00, cada 30 minutos
        for (LocalTime h = LocalTime.of(7, 0); !h.isAfter(LocalTime.of(22, 0)); h = h.plusMinutes(30)) {
            cmbHora.getItems().add(h.format(FORMATO_HORA));
        }

        // Los botones de editar y eliminar solo se activan si hay una fila seleccionada
        btnActualizar.disableProperty().bind(tablaCitas.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaCitas.getSelectionModel().selectedItemProperty().isNull());

        // Al seleccionar una fila, sus datos pasan al formulario
        tablaCitas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                cargarFormulario(seleccionada);
            }
        });

        // Filtro dinámico: se vuelve a filtrar cada vez que cambia el texto
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());

        cargarDatosIniciales();
    }

    // ===================== Carga de datos =====================

    private void configurarColumnas() {
        colFechaHora.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getFechaHora().format(FORMATO_FECHA_HORA)));
        colPaciente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombrePaciente()));
        colProfesional.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreProfesional()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalleProfesional()));
        colMotivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotivo()));
        colValor.setCellValueFactory(c ->
                new SimpleStringProperty("$" + formatoPesos.format(c.getValue().getValor())));
    }

    private void cargarDatosIniciales() {
        try {
            recargarCombos();
            recargarCitas();
        } catch (AccesoDatosException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    e.getMessage() + "\nRevise que MySQL esté iniciado en XAMPP.");
        }
    }

    /** Vuelve a leer pacientes y profesionales, conservando lo que estaba elegido si sigue existiendo. */
    private void recargarCombos() {
        int idPaciente = cmbPaciente.getValue() == null ? 0 : cmbPaciente.getValue().getIdPaciente();
        int idProfesional = cmbProfesional.getValue() == null ? 0 : cmbProfesional.getValue().getIdProfesional();

        cmbPaciente.setValue(null);
        cmbProfesional.setValue(null);
        cmbPaciente.setItems(FXCollections.observableArrayList(repository.listarPacientes()));
        cmbProfesional.setItems(FXCollections.observableArrayList(repository.listarProfesionales()));

        cmbPaciente.getItems().stream()
                .filter(p -> p.getIdPaciente() == idPaciente)
                .findFirst().ifPresent(cmbPaciente::setValue);
        cmbProfesional.getItems().stream()
                .filter(p -> p.getIdProfesional() == idProfesional)
                .findFirst().ifPresent(cmbProfesional::setValue);
    }

    /** Vuelve a leer las citas desde la base de datos y refresca la tabla. */
    private void recargarCitas() {
        todasLasCitas = repository.listarCitas();

        todasLasCitas.sort(
                (c1, c2) -> c1.getFechaHora().compareTo(c2.getFechaHora())
        );

        aplicarFiltro();
    }

    /** Filtra en memoria según el texto de búsqueda y actualiza tabla y resumen. */
    private void aplicarFiltro() {
        List<Cita> filtradas = repository.filtrarCitas(todasLasCitas, txtBuscar.getText());
        citasVisibles.setAll(filtradas);
        actualizarResumen(filtradas);
    }

    private void actualizarResumen(List<Cita> mostradas) {
        int total = repository.calcularMontoTotal(mostradas);

        lblResumen.setText(
                "Total de citas: " + todasLasCitas.size()
                        + " | Mostradas: " + mostradas.size()
                        + " | Monto total: $" + formatoPesos.format(total)
        );
    }

    // ===================== Acciones de los botones =====================

    @FXML
    private void onGuardar() {
        try {
            Cita nueva = construirCitaDesdeFormulario(0);
            repository.guardarCita(nueva);
            recargarCitas();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cita guardada", "La cita se agendó correctamente.");
        } catch (CitaDuplicadaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Horario no disponible", e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos incompletos o inválidos", e.getMessage());
        } catch (AccesoDatosException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        Cita seleccionada = tablaCitas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        try {
            // Se arma una cita nueva con el MISMO id: así, si falta algún dato,
            // la cita seleccionada no queda a medio modificar.
            Cita modificada = construirCitaDesdeFormulario(seleccionada.getIdCita());
            repository.guardarCita(modificada);
            recargarCitas();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cita actualizada", "Los cambios se guardaron.");
        } catch (CitaDuplicadaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Horario no disponible", e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos incompletos o inválidos", e.getMessage());
        } catch (AccesoDatosException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Cita seleccionada = tablaCitas.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Eliminar la cita de " + seleccionada.getNombrePaciente() + "?",
                ButtonType.YES,
                ButtonType.NO
        );

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);

        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                repository.eliminarCita(seleccionada.getIdCita());
                recargarCitas();
                limpiarFormulario();

                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Cita eliminada",
                        "La cita fue eliminada correctamente."
                );

            } catch (AccesoDatosException e) {
                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error de base de datos",
                        e.getMessage()
                );
            }
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();

        txtBuscar.clear();
        aplicarFiltro();

        mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Formulario limpiado",
                "Los campos fueron limpiados correctamente."
        );
    }

    // ===================== Navegación entre vistas =====================

    @FXML
    private void onAbrirPacientes() {
        Cita seleccionada = tablaCitas.getSelectionModel().getSelectedItem();
        Paciente pacienteInicial = cmbPaciente.getValue() != null
                ? cmbPaciente.getValue()
                : (seleccionada != null ? seleccionada.getPaciente() : null);

        abrirVentana(
                "/cl/duoc/clinica/view/pacientes-view.fxml",
                "Pacientes",
                controller -> {
                    if (controller instanceof PacientesController pacientesCtrl && pacienteInicial != null) {
                        pacientesCtrl.preseleccionarPaciente(pacienteInicial);
                    }
                }
        );
    }

    @FXML
    private void onAbrirProfesionales() {
        Cita seleccionada = tablaCitas.getSelectionModel().getSelectedItem();
        Profesional profesionalInicial = cmbProfesional.getValue() != null
                ? cmbProfesional.getValue()
                : (seleccionada != null ? seleccionada.getProfesional() : null);

        abrirVentana(
                "/cl/duoc/clinica/view/profesionales-view.fxml",
                "Profesionales",
                controller -> {
                    if (controller instanceof ProfesionalesController profesionalesCtrl && profesionalInicial != null) {
                        profesionalesCtrl.preseleccionarProfesional(profesionalInicial);
                    }
                }
        );
    }

    /**
     * Abre una vista secundaria en una ventana modal y permite transferir datos
     * a su controlador antes de mostrarla. Al cerrarla, refresca combos y citas.
     */
    private void abrirVentana(String rutaFxml, String titulo, Consumer<Object> configuradorControlador) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent raiz = loader.load();

            if (configuradorControlador != null) {
                configuradorControlador.accept(loader.getController());
            }

            Stage ventana = new Stage();
            ventana.setTitle(titulo);
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaCitas.getScene().getWindow());
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            recargarCombos();
            recargarCitas();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir la ventana: " + e.getMessage());
        } catch (AccesoDatosException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    // ===================== Apoyo =====================

    /**
     * Lee el formulario y arma una Cita. Las validaciones de cada dato las hace
     * el modelo (lanza IllegalArgumentException con un mensaje claro).
     */
    private Cita construirCitaDesdeFormulario(int idCita) {
        LocalDate fecha = dpFecha.getValue();

        if (fecha != null && fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "No es posible agendar citas en fechas anteriores al día actual."
            );
        }

        String hora = cmbHora.getValue();

        if (fecha == null || hora == null) {
            throw new IllegalArgumentException(
                    "Debe indicar la fecha y la hora de la cita."
            );
        }

        String motivo = txtMotivo.getText();

        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe ingresar un motivo para la cita."
            );
        }

        if (motivo.length() > LARGO_MAX_MOTIVO) {
            throw new IllegalArgumentException(
                    "El motivo no puede superar los " + LARGO_MAX_MOTIVO + " caracteres."
            );
        }

        LocalDateTime fechaHora = LocalDateTime.of(
                fecha,
                LocalTime.parse(hora, FORMATO_HORA)
        );

        if (fechaHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "La fecha y hora de la cita deben ser posteriores a la actual."
            );
        }

        return new Cita(
                idCita,
                cmbPaciente.getValue(),
                cmbProfesional.getValue(),
                fechaHora,
                motivo
        );
    }

    /** Pasa los datos de la cita seleccionada al formulario para poder editarla. */
    private void cargarFormulario(Cita cita) {
        // Se busca el MISMO objeto dentro de cada lista desplegable (por id)
        cmbPaciente.getItems().stream()
                .filter(p -> p.getIdPaciente() == cita.getPaciente().getIdPaciente())
                .findFirst().ifPresent(cmbPaciente::setValue);
        cmbProfesional.getItems().stream()
                .filter(p -> p.getIdProfesional() == cita.getProfesional().getIdProfesional())
                .findFirst().ifPresent(cmbProfesional::setValue);
        dpFecha.setValue(cita.getFechaHora().toLocalDate());
        cmbHora.setValue(cita.getFechaHora().toLocalTime().format(FORMATO_HORA));
        txtMotivo.setText(cita.getMotivo());
    }

    private void limpiarFormulario() {
        tablaCitas.getSelectionModel().clearSelection();
        cmbPaciente.setValue(null);
        cmbProfesional.setValue(null);
        dpFecha.setValue(null);
        cmbHora.setValue(null);
        txtMotivo.clear();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}