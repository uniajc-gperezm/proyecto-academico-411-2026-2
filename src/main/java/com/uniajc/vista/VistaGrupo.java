package com.uniajc.vista;

import com.uniajc.controlador.ControladorGrupo;
import com.uniajc.modelo.Docente;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.Materia;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.util.StringConverter;

/**
 * Vista JavaFX para la gestión CRUD de Grupos.
 * Muestra nombres de Materia y Docente en la tabla y en los ComboBox sin consultas por fila.
 */
public class VistaGrupo extends VistaCrudBase<Grupo> {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ControladorGrupo controlador;
    private volatile List<Materia> materiasCargadas = new ArrayList<>();
    private volatile List<Docente> docentesCargados = new ArrayList<>();
    private volatile Map<Integer, Materia> mapaMaterias = new HashMap<>();
    private volatile Map<Integer, Docente> mapaDocentes = new HashMap<>();

    private ComboBox<Materia> cmbMateria;
    private ComboBox<Docente> cmbDocente;
    private TextField txtAula;
    private TextField txtHorario;

    public VistaGrupo() {
        this(new ControladorGrupo(), true);
    }

    public VistaGrupo(boolean cargarAlIniciar) {
        this(new ControladorGrupo(), cargarAlIniciar);
    }

    public VistaGrupo(ControladorGrupo controlador, boolean cargarAlIniciar) {
        super();
        this.controlador = controlador;
        if (cargarAlIniciar) {
            recargarDatos();
        }
    }

    @Override
    protected String getNombreSingular() {
        return "Grupo";
    }

    @Override
    protected void configurarColumnas(TableView<Grupo> tabla) {
        TableColumn<Grupo, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colId.setMinWidth(60);
        colId.setMaxWidth(80);

        TableColumn<Grupo, String> colMateria = new TableColumn<>("Materia");
        colMateria.setCellValueFactory(c -> new SimpleStringProperty(obtenerNombreMateria(c.getValue().getIdMateria())));

        TableColumn<Grupo, String> colDocente = new TableColumn<>("Docente");
        colDocente.setCellValueFactory(c -> new SimpleStringProperty(obtenerNombreDocente(c.getValue().getIdDocente())));

        TableColumn<Grupo, String> colAula = new TableColumn<>("Aula");
        colAula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClassroom()));
        colAula.setMinWidth(90);

        TableColumn<Grupo, String> colHorario = new TableColumn<>("Horario");
        colHorario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSchedule()));

        TableColumn<Grupo, String> colFecha = new TableColumn<>("Fecha Registro");
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().format(FORMATO_FECHA) : "-"
        ));
        colFecha.setMinWidth(130);
        colFecha.setMaxWidth(160);

        tabla.getColumns().setAll(List.of(colId, colMateria, colDocente, colAula, colHorario, colFecha));
    }

    private String obtenerNombreMateria(int idMateria) {
        Materia mat = mapaMaterias.get(idMateria);
        return mat != null ? mat.getName() : "Materia #" + idMateria;
    }

    private String obtenerNombreDocente(int idDocente) {
        Docente doc = mapaDocentes.get(idDocente);
        return doc != null ? doc.getName() : "Docente #" + idDocente;
    }

    @Override
    protected boolean coincideBusqueda(Grupo grupo, String filtro) {
        return String.valueOf(grupo.getId()).contains(filtro)
                || contiene(obtenerNombreMateria(grupo.getIdMateria()), filtro)
                || contiene(obtenerNombreDocente(grupo.getIdDocente()), filtro)
                || contiene(grupo.getClassroom(), filtro)
                || contiene(grupo.getSchedule(), filtro);
    }

    private boolean contiene(String valor, String filtro) {
        return valor != null && valor.toLowerCase().contains(filtro);
    }

    @Override
    protected List<Grupo> cargarEntidadesDesdeBD() {
        // Cargar listas auxiliares una sola vez por recarga
        List<Materia> materias = controlador.obtenerMateriasDisponibles();
        List<Docente> docentes = controlador.obtenerDocentesDisponibles();

        Map<Integer, Materia> nuevoMapaMat = new HashMap<>();
        for (Materia m : materias) {
            nuevoMapaMat.put(m.getId(), m);
        }
        Map<Integer, Docente> nuevoMapaDoc = new HashMap<>();
        for (Docente d : docentes) {
            nuevoMapaDoc.put(d.getId(), d);
        }

        this.materiasCargadas = materias;
        this.docentesCargados = docentes;
        this.mapaMaterias = nuevoMapaMat;
        this.mapaDocentes = nuevoMapaDoc;

        return controlador.obtenerTodosLosGrupos();
    }

    @Override
    protected void construirFormulario(GridPane grid, Grupo actual) {
        cmbMateria = new ComboBox<>(FXCollections.observableArrayList(materiasCargadas));
        cmbMateria.setPromptText("Selecciona una materia");
        cmbMateria.setMaxWidth(Double.MAX_VALUE);
        cmbMateria.setConverter(new StringConverter<>() {
            @Override
            public String toString(Materia m) {
                return m != null ? m.getName() : "";
            }

            @Override
            public Materia fromString(String s) {
                return null;
            }
        });

        cmbDocente = new ComboBox<>(FXCollections.observableArrayList(docentesCargados));
        cmbDocente.setPromptText("Selecciona un docente");
        cmbDocente.setMaxWidth(Double.MAX_VALUE);
        cmbDocente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Docente d) {
                return d != null ? d.getName() : "";
            }

            @Override
            public Docente fromString(String s) {
                return null;
            }
        });

        if (actual != null) {
            cmbMateria.setValue(mapaMaterias.get(actual.getIdMateria()));
            cmbDocente.setValue(mapaDocentes.get(actual.getIdDocente()));
        }

        txtAula = new TextField(actual != null ? actual.getClassroom() : "");
        txtAula.setPromptText("Ej. Aula 201");

        txtHorario = new TextField(actual != null ? actual.getSchedule() : "");
        txtHorario.setPromptText("Ej. Lunes y Miércoles 6:00 PM - 8:00 PM");

        GridPane.setHgrow(cmbMateria, Priority.ALWAYS);
        GridPane.setHgrow(cmbDocente, Priority.ALWAYS);
        GridPane.setHgrow(txtAula, Priority.ALWAYS);
        GridPane.setHgrow(txtHorario, Priority.ALWAYS);

        Label lblMateria = new Label("Materia:");
        lblMateria.getStyleClass().add("etiqueta-campo");

        Label lblDocente = new Label("Docente:");
        lblDocente.getStyleClass().add("etiqueta-campo");

        Label lblAula = new Label("Aula:");
        lblAula.getStyleClass().add("etiqueta-campo");

        Label lblHorario = new Label("Horario:");
        lblHorario.getStyleClass().add("etiqueta-campo");

        grid.add(lblMateria, 0, 0);
        grid.add(cmbMateria, 1, 0);
        grid.add(lblDocente, 0, 1);
        grid.add(cmbDocente, 1, 1);
        grid.add(lblAula, 0, 2);
        grid.add(txtAula, 1, 2);
        grid.add(lblHorario, 0, 3);
        grid.add(txtHorario, 1, 3);
    }

    @Override
    protected Grupo leerEntidadDesdeFormulario(Grupo actual) {
        Materia materiaSeleccionada = cmbMateria.getValue();
        if (materiaSeleccionada == null) {
            throw new IllegalArgumentException("Debes seleccionar una materia.");
        }

        Docente docenteSeleccionado = cmbDocente.getValue();
        if (docenteSeleccionado == null) {
            throw new IllegalArgumentException("Debes seleccionar un docente.");
        }

        Grupo grupo = new Grupo(
                materiaSeleccionada.getId(),
                docenteSeleccionado.getId(),
                txtAula.getText(),
                txtHorario.getText()
        );
        if (actual != null) {
            grupo.setId(actual.getId());
            grupo.setCreatedAt(actual.getCreatedAt());
        }
        return grupo;
    }

    @Override
    protected void guardarEntidadEnBD(Grupo entidad, boolean esEdicion) {
        if (esEdicion) {
            controlador.actualizarGrupo(entidad);
        } else {
            controlador.registrarGrupo(entidad);
        }
    }

    @Override
    protected void eliminarEntidadEnBD(Grupo entidad) {
        controlador.eliminarGrupo(entidad.getId());
    }

    @Override
    protected String obtenerDescripcionParaEliminar(Grupo entidad) {
        return "Grupo: " + obtenerNombreMateria(entidad.getIdMateria())
                + " — Prof. " + obtenerNombreDocente(entidad.getIdDocente())
                + " — Aula " + entidad.getClassroom();
    }
}
