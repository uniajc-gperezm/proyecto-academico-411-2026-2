package com.uniajc.vista;

import com.uniajc.controlador.ControladorDocente;
import com.uniajc.modelo.Docente;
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
 * Vista JavaFX para la gestión CRUD de Docentes.
 */
public class VistaDocente extends VistaCrudBase<Docente> {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ControladorDocente controlador;
    private TextField txtNombre;
    private TextField txtEspecialidad;
    private TextField txtEmail;

    public VistaDocente() {
        this(new ControladorDocente(), true);
    }

    public VistaDocente(boolean cargarAlIniciar) {
        this(new ControladorDocente(), cargarAlIniciar);
    }

    public VistaDocente(ControladorDocente controlador, boolean cargarAlIniciar) {
        super();
        this.controlador = controlador;
        if (cargarAlIniciar) {
            recargarDatos();
        }
    }

    @Override
    protected String getNombreSingular() {
        return "Docente";
    }

    @Override
    protected void configurarColumnas(TableView<Docente> tabla) {
        TableColumn<Docente, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colId.setMinWidth(60);
        colId.setMaxWidth(80);

        TableColumn<Docente, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<Docente, String> colEspecialidad = new TableColumn<>("Especialidad");
        colEspecialidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSpecialty()));

        TableColumn<Docente, String> colEmail = new TableColumn<>("Correo Electrónico");
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        TableColumn<Docente, String> colFecha = new TableColumn<>("Fecha Registro");
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().format(FORMATO_FECHA) : "-"
        ));
        colFecha.setMinWidth(130);
        colFecha.setMaxWidth(160);

        tabla.getColumns().setAll(List.of(colId, colNombre, colEspecialidad, colEmail, colFecha));
    }

    @Override
    protected boolean coincideBusqueda(Docente doc, String filtro) {
        return String.valueOf(doc.getId()).contains(filtro)
                || contiene(doc.getName(), filtro)
                || contiene(doc.getSpecialty(), filtro)
                || contiene(doc.getEmail(), filtro);
    }

    private boolean contiene(String valor, String filtro) {
        return valor != null && valor.toLowerCase().contains(filtro);
    }

    @Override
    protected List<Docente> cargarEntidadesDesdeBD() {
        return controlador.obtenerTodosLosDocentes();
    }

    @Override
    protected void construirFormulario(GridPane grid, Docente actual) {
        txtNombre = new TextField(actual != null ? actual.getName() : "");
        txtNombre.setPromptText("Ej. Carlos Pérez");

        txtEspecialidad = new TextField(actual != null ? actual.getSpecialty() : "");
        txtEspecialidad.setPromptText("Ej. Bases de Datos");

        txtEmail = new TextField(actual != null ? actual.getEmail() : "");
        txtEmail.setPromptText("Ej. carlos.perez@uniajc.edu.co");

        GridPane.setHgrow(txtNombre, Priority.ALWAYS);
        GridPane.setHgrow(txtEspecialidad, Priority.ALWAYS);
        GridPane.setHgrow(txtEmail, Priority.ALWAYS);

        Label lblNombre = new Label("Nombre:");
        lblNombre.getStyleClass().add("etiqueta-campo");

        Label lblEspecialidad = new Label("Especialidad:");
        lblEspecialidad.getStyleClass().add("etiqueta-campo");

        Label lblEmail = new Label("Correo:");
        lblEmail.getStyleClass().add("etiqueta-campo");

        grid.add(lblNombre, 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(lblEspecialidad, 0, 1);
        grid.add(txtEspecialidad, 1, 1);
        grid.add(lblEmail, 0, 2);
        grid.add(txtEmail, 1, 2);
    }

    @Override
    protected Docente leerEntidadDesdeFormulario(Docente actual) {
        Docente doc = new Docente(
                txtNombre.getText(),
                txtEspecialidad.getText(),
                txtEmail.getText()
        );
        if (actual != null) {
            doc.setId(actual.getId());
            doc.setCreatedAt(actual.getCreatedAt());
        }
        return doc;
    }

    @Override
    protected void guardarEntidadEnBD(Docente entidad, boolean esEdicion) {
        if (esEdicion) {
            controlador.actualizarDocente(entidad);
        } else {
            controlador.registrarDocente(entidad);
        }
    }

    @Override
    protected void eliminarEntidadEnBD(Docente entidad) {
        controlador.eliminarDocente(entidad.getId());
    }

    @Override
    protected String obtenerDescripcionParaEliminar(Docente entidad) {
        return "Docente: " + entidad.getName() + " (" + entidad.getSpecialty() + ")";
    }
}
