package com.uniajc.vista;

import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.modelo.Estudiante;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

/**
 * Vista JavaFX para la gestión CRUD de Estudiantes.
 */
public class VistaEstudiante extends VistaCrudBase<Estudiante> {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ControladorEstudiante controlador;
    private TextField txtNombre;
    private TextField txtPrograma;
    private TextField txtEmail;

    public VistaEstudiante() {
        this(new ControladorEstudiante());
    }

    public VistaEstudiante(ControladorEstudiante controlador) {
        super();
        this.controlador = controlador;
        recargarDatos();
    }

    @Override
    protected String getNombreSingular() {
        return "Estudiante";
    }

    @Override
    protected void configurarColumnas(TableView<Estudiante> tabla) {
        TableColumn<Estudiante, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colId.setMinWidth(60);
        colId.setMaxWidth(80);

        TableColumn<Estudiante, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<Estudiante, String> colPrograma = new TableColumn<>("Programa Académico");
        colPrograma.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProgram()));

        TableColumn<Estudiante, String> colEmail = new TableColumn<>("Correo Electrónico");
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        TableColumn<Estudiante, String> colFecha = new TableColumn<>("Fecha Registro");
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().format(FORMATO_FECHA) : "-"
        ));
        colFecha.setMinWidth(130);
        colFecha.setMaxWidth(160);

        tabla.getColumns().setAll(List.of(colId, colNombre, colPrograma, colEmail, colFecha));
    }

    @Override
    protected boolean coincideBusqueda(Estudiante est, String filtro) {
        return String.valueOf(est.getId()).contains(filtro)
                || contiene(est.getName(), filtro)
                || contiene(est.getProgram(), filtro)
                || contiene(est.getEmail(), filtro);
    }

    private boolean contiene(String valor, String filtro) {
        return valor != null && valor.toLowerCase().contains(filtro);
    }

    @Override
    protected List<Estudiante> cargarEntidadesDesdeBD() {
        return controlador.obtenerTodosLosEstudiantes();
    }

    @Override
    protected void construirFormulario(GridPane grid, Estudiante actual) {
        txtNombre = new TextField(actual != null ? actual.getName() : "");
        txtNombre.setPromptText("Ej. Ana María Gómez");

        txtPrograma = new TextField(actual != null ? actual.getProgram() : "");
        txtPrograma.setPromptText("Ej. Ingeniería de Sistemas");

        txtEmail = new TextField(actual != null ? actual.getEmail() : "");
        txtEmail.setPromptText("Ej. ana.gomez@uniajc.edu.co");

        GridPane.setHgrow(txtNombre, Priority.ALWAYS);
        GridPane.setHgrow(txtPrograma, Priority.ALWAYS);
        GridPane.setHgrow(txtEmail, Priority.ALWAYS);

        Label lblNombre = new Label("Nombre:");
        lblNombre.getStyleClass().add("etiqueta-campo");

        Label lblPrograma = new Label("Programa:");
        lblPrograma.getStyleClass().add("etiqueta-campo");

        Label lblEmail = new Label("Correo:");
        lblEmail.getStyleClass().add("etiqueta-campo");

        grid.add(lblNombre, 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(lblPrograma, 0, 1);
        grid.add(txtPrograma, 1, 1);
        grid.add(lblEmail, 0, 2);
        grid.add(txtEmail, 1, 2);
    }

    @Override
    protected Estudiante leerEntidadDesdeFormulario(Estudiante actual) {
        Estudiante est = new Estudiante(
                txtNombre.getText(),
                txtPrograma.getText(),
                txtEmail.getText()
        );
        if (actual != null) {
            est.setId(actual.getId());
            est.setCreatedAt(actual.getCreatedAt());
        }
        return est;
    }

    @Override
    protected void guardarEntidadEnBD(Estudiante entidad, boolean esEdicion) {
        if (esEdicion) {
            controlador.actualizarEstudiante(entidad);
        } else {
            controlador.registrarEstudiante(entidad);
        }
    }

    @Override
    protected void eliminarEntidadEnBD(Estudiante entidad) {
        controlador.eliminarEstudiante(entidad.getId());
    }

    @Override
    protected String obtenerDescripcionParaEliminar(Estudiante entidad) {
        return "Estudiante: " + entidad.getName() + " (" + entidad.getEmail() + ")";
    }
}
