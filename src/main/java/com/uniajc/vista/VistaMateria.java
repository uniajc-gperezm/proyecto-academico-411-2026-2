package com.uniajc.vista;

import com.uniajc.controlador.ControladorMateria;
import com.uniajc.modelo.Materia;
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
 * Vista JavaFX para la gestión CRUD de Materias.
 */
public class VistaMateria extends VistaCrudBase<Materia> {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ControladorMateria controlador;
    private TextField txtNombre;
    private TextField txtCreditos;

    public VistaMateria() {
        this(new ControladorMateria(), true);
    }

    public VistaMateria(boolean cargarAlIniciar) {
        this(new ControladorMateria(), cargarAlIniciar);
    }

    public VistaMateria(ControladorMateria controlador, boolean cargarAlIniciar) {
        super();
        this.controlador = controlador;
        if (cargarAlIniciar) {
            recargarDatos();
        }
    }

    @Override
    protected String getNombreSingular() {
        return "Materia";
    }

    @Override
    protected void configurarColumnas(TableView<Materia> tabla) {
        TableColumn<Materia, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colId.setMinWidth(60);
        colId.setMaxWidth(80);

        TableColumn<Materia, String> colNombre = new TableColumn<>("Nombre de la Materia");
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<Materia, Number> colCreditos = new TableColumn<>("Créditos");
        colCreditos.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCredits()));
        colCreditos.setMinWidth(90);
        colCreditos.setMaxWidth(120);

        TableColumn<Materia, String> colFecha = new TableColumn<>("Fecha Registro");
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().format(FORMATO_FECHA) : "-"
        ));
        colFecha.setMinWidth(130);
        colFecha.setMaxWidth(160);

        tabla.getColumns().setAll(List.of(colId, colNombre, colCreditos, colFecha));
    }

    @Override
    protected boolean coincideBusqueda(Materia mat, String filtro) {
        return String.valueOf(mat.getId()).contains(filtro)
                || String.valueOf(mat.getCredits()).contains(filtro)
                || (mat.getName() != null && mat.getName().toLowerCase().contains(filtro));
    }

    @Override
    protected List<Materia> cargarEntidadesDesdeBD() {
        return controlador.obtenerTodasLasMaterias();
    }

    @Override
    protected void construirFormulario(GridPane grid, Materia actual) {
        txtNombre = new TextField(actual != null ? actual.getName() : "");
        txtNombre.setPromptText("Ej. Cálculo I");

        txtCreditos = new TextField(actual != null ? String.valueOf(actual.getCredits()) : "");
        txtCreditos.setPromptText("Entero entre 1 y 10");

        GridPane.setHgrow(txtNombre, Priority.ALWAYS);
        GridPane.setHgrow(txtCreditos, Priority.ALWAYS);

        Label lblNombre = new Label("Nombre:");
        lblNombre.getStyleClass().add("etiqueta-campo");

        Label lblCreditos = new Label("Créditos:");
        lblCreditos.getStyleClass().add("etiqueta-campo");

        grid.add(lblNombre, 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(lblCreditos, 0, 1);
        grid.add(txtCreditos, 1, 1);
    }

    @Override
    protected Materia leerEntidadDesdeFormulario(Materia actual) {
        String textoCreditos = txtCreditos.getText() != null ? txtCreditos.getText().trim() : "";
        if (textoCreditos.isEmpty()) {
            throw new IllegalArgumentException("Los créditos de la materia son obligatorios.");
        }

        int creditos;
        try {
            creditos = Integer.parseInt(textoCreditos);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Los créditos deben ser un número entero entre 1 y 10.");
        }

        Materia materia = new Materia(txtNombre.getText(), creditos);
        if (actual != null) {
            materia.setId(actual.getId());
            materia.setCreatedAt(actual.getCreatedAt());
        }
        return materia;
    }

    @Override
    protected void guardarEntidadEnBD(Materia entidad, boolean esEdicion) {
        if (esEdicion) {
            controlador.actualizarMateria(entidad);
        } else {
            controlador.registrarMateria(entidad);
        }
    }

    @Override
    protected void eliminarEntidadEnBD(Materia entidad) {
        controlador.eliminarMateria(entidad.getId());
    }

    @Override
    protected String obtenerDescripcionParaEliminar(Materia entidad) {
        return "Materia: " + entidad.getName() + " (" + entidad.getCredits() + " créditos)";
    }
}
