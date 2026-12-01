package com.uniajc.vista;

import com.uniajc.controlador.ControladorInscripcion;
import com.uniajc.modelo.Docente;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.Inscripcion;
import com.uniajc.modelo.Materia;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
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
 * Vista JavaFX para la gestión CRUD de Inscripciones.
 * Usa ComboBox con nombres legibles y acepta coma o punto decimal en la nota.
 */
public class VistaInscripcion extends VistaCrudBase<Inscripcion> {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final List<String> ESTADOS = List.of("ACTIVO", "APROBADO", "REPROBADO", "CANCELADO");

    private final ControladorInscripcion controlador;
    private volatile List<Estudiante> estudiantesCargados = new ArrayList<>();
    private volatile List<Grupo> gruposCargados = new ArrayList<>();
    private volatile Map<Integer, Estudiante> mapaEstudiantes = new HashMap<>();
    private volatile Map<Integer, Grupo> mapaGrupos = new HashMap<>();
    private volatile Map<Integer, Materia> mapaMaterias = new HashMap<>();
    private volatile Map<Integer, Docente> mapaDocentes = new HashMap<>();

    private ComboBox<Estudiante> cmbEstudiante;
    private ComboBox<Grupo> cmbGrupo;
    private TextField txtNotaFinal;
    private ComboBox<String> cmbEstado;

    public VistaInscripcion() {
        this(new ControladorInscripcion(), true);
    }

    public VistaInscripcion(boolean cargarAlIniciar) {
        this(new ControladorInscripcion(), cargarAlIniciar);
    }

    public VistaInscripcion(ControladorInscripcion controlador, boolean cargarAlIniciar) {
        super();
        this.controlador = controlador;
        if (cargarAlIniciar) {
            recargarDatos();
        }
    }

    @Override
    protected String getNombreSingular() {
        return "Inscripción";
    }

    @Override
    protected void configurarColumnas(TableView<Inscripcion> tabla) {
        TableColumn<Inscripcion, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colId.setMinWidth(60);
        colId.setMaxWidth(80);

        TableColumn<Inscripcion, String> colEstudiante = new TableColumn<>("Estudiante");
        colEstudiante.setCellValueFactory(c -> new SimpleStringProperty(
                obtenerNombreEstudiante(c.getValue().getIdEstudiante())
        ));

        TableColumn<Inscripcion, String> colGrupo = new TableColumn<>("Grupo");
        colGrupo.setCellValueFactory(c -> new SimpleStringProperty(
                formatearGrupo(mapaGrupos.get(c.getValue().getIdGrupo()), c.getValue().getIdGrupo())
        ));
        colGrupo.setMinWidth(230);

        TableColumn<Inscripcion, String> colNota = new TableColumn<>("Nota Final");
        colNota.setCellValueFactory(c -> new SimpleStringProperty(
                formatearNotaConComa(c.getValue().getFinalGrade())
        ));
        colNota.setMinWidth(85);
        colNota.setMaxWidth(110);

        TableColumn<Inscripcion, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        colEstado.setMinWidth(100);
        colEstado.setMaxWidth(120);

        TableColumn<Inscripcion, String> colFecha = new TableColumn<>("Fecha Registro");
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().format(FORMATO_FECHA) : "-"
        ));
        colFecha.setMinWidth(130);
        colFecha.setMaxWidth(160);

        tabla.getColumns().setAll(List.of(colId, colEstudiante, colGrupo, colNota, colEstado, colFecha));
    }

    private String obtenerNombreEstudiante(int idEstudiante) {
        Estudiante est = mapaEstudiantes.get(idEstudiante);
        return est != null ? est.getName() : "Estudiante #" + idEstudiante;
    }

    private String formatearGrupo(Grupo grupo, int idRespaldo) {
        if (grupo == null) {
            return "Grupo #" + idRespaldo;
        }
        Materia mat = mapaMaterias.get(grupo.getIdMateria());
        Docente doc = mapaDocentes.get(grupo.getIdDocente());
        String nombreMat = mat != null ? mat.getName() : "Materia #" + grupo.getIdMateria();
        String nombreDoc = doc != null ? doc.getName() : "Docente #" + grupo.getIdDocente();
        String aula = grupo.getClassroom() != null ? grupo.getClassroom() : "-";
        return nombreMat + " — Prof. " + nombreDoc + " — " + aula;
    }

    private String formatearNotaConComa(double nota) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.forLanguageTag("es-CO"));
        simbolos.setDecimalSeparator(',');
        DecimalFormat formato = new DecimalFormat("0.00", simbolos);
        return formato.format(nota);
    }

    @Override
    protected boolean coincideBusqueda(Inscripcion ins, String filtro) {
        return String.valueOf(ins.getId()).contains(filtro)
                || contiene(obtenerNombreEstudiante(ins.getIdEstudiante()), filtro)
                || contiene(formatearGrupo(mapaGrupos.get(ins.getIdGrupo()), ins.getIdGrupo()), filtro)
                || contiene(formatearNotaConComa(ins.getFinalGrade()), filtro)
                || contiene(ins.getStatus(), filtro);
    }

    private boolean contiene(String valor, String filtro) {
        return valor != null && valor.toLowerCase().contains(filtro);
    }

    @Override
    protected List<Inscripcion> cargarEntidadesDesdeBD() {
        // Cargar listas auxiliares una sola vez por recarga (evita consultas por fila)
        List<Estudiante> estudiantes = controlador.obtenerEstudiantesDisponibles();
        List<Materia> materias = controlador.obtenerMateriasDisponibles();
        List<Docente> docentes = controlador.obtenerDocentesDisponibles();
        List<Grupo> grupos = controlador.obtenerGruposDisponibles();

        Map<Integer, Estudiante> nuevoMapaEst = new HashMap<>();
        for (Estudiante e : estudiantes) {
            nuevoMapaEst.put(e.getId(), e);
        }
        Map<Integer, Materia> nuevoMapaMat = new HashMap<>();
        for (Materia m : materias) {
            nuevoMapaMat.put(m.getId(), m);
        }
        Map<Integer, Docente> nuevoMapaDoc = new HashMap<>();
        for (Docente d : docentes) {
            nuevoMapaDoc.put(d.getId(), d);
        }
        Map<Integer, Grupo> nuevoMapaGrup = new HashMap<>();
        for (Grupo g : grupos) {
            nuevoMapaGrup.put(g.getId(), g);
        }

        this.estudiantesCargados = estudiantes;
        this.gruposCargados = grupos;
        this.mapaEstudiantes = nuevoMapaEst;
        this.mapaMaterias = nuevoMapaMat;
        this.mapaDocentes = nuevoMapaDoc;
        this.mapaGrupos = nuevoMapaGrup;

        return controlador.obtenerTodasLasInscripciones();
    }

    @Override
    protected void construirFormulario(GridPane grid, Inscripcion actual) {
        cmbEstudiante = new ComboBox<>(FXCollections.observableArrayList(estudiantesCargados));
        cmbEstudiante.setPromptText("Selecciona un estudiante");
        cmbEstudiante.setMaxWidth(Double.MAX_VALUE);
        cmbEstudiante.setConverter(new StringConverter<>() {
            @Override
            public String toString(Estudiante e) {
                return e != null ? e.getName() : "";
            }

            @Override
            public Estudiante fromString(String s) {
                return null;
            }
        });

        cmbGrupo = new ComboBox<>(FXCollections.observableArrayList(gruposCargados));
        cmbGrupo.setPromptText("Selecciona un grupo");
        cmbGrupo.setMaxWidth(Double.MAX_VALUE);
        cmbGrupo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Grupo g) {
                return g != null ? formatearGrupo(g, g.getId()) : "";
            }

            @Override
            public Grupo fromString(String s) {
                return null;
            }
        });

        txtNotaFinal = new TextField(actual != null ? formatearNotaConComa(actual.getFinalGrade()) : "0,00");
        txtNotaFinal.setPromptText("Ej. 4,5 o 4.5 (0 a 5)");

        cmbEstado = new ComboBox<>(FXCollections.observableArrayList(ESTADOS));
        cmbEstado.setMaxWidth(Double.MAX_VALUE);
        cmbEstado.setValue(actual != null && actual.getStatus() != null ? actual.getStatus() : "ACTIVO");

        if (actual != null) {
            cmbEstudiante.setValue(mapaEstudiantes.get(actual.getIdEstudiante()));
            cmbGrupo.setValue(mapaGrupos.get(actual.getIdGrupo()));
        }

        GridPane.setHgrow(cmbEstudiante, Priority.ALWAYS);
        GridPane.setHgrow(cmbGrupo, Priority.ALWAYS);
        GridPane.setHgrow(txtNotaFinal, Priority.ALWAYS);
        GridPane.setHgrow(cmbEstado, Priority.ALWAYS);

        Label lblEstudiante = new Label("Estudiante:");
        lblEstudiante.getStyleClass().add("etiqueta-campo");

        Label lblGrupo = new Label("Grupo:");
        lblGrupo.getStyleClass().add("etiqueta-campo");

        Label lblNota = new Label("Nota Final:");
        lblNota.getStyleClass().add("etiqueta-campo");

        Label lblEstado = new Label("Estado:");
        lblEstado.getStyleClass().add("etiqueta-campo");

        grid.add(lblEstudiante, 0, 0);
        grid.add(cmbEstudiante, 1, 0);
        grid.add(lblGrupo, 0, 1);
        grid.add(cmbGrupo, 1, 1);
        grid.add(lblNota, 0, 2);
        grid.add(txtNotaFinal, 1, 2);
        grid.add(lblEstado, 0, 3);
        grid.add(cmbEstado, 1, 3);
    }

    @Override
    protected Inscripcion leerEntidadDesdeFormulario(Inscripcion actual) {
        Estudiante estudianteSeleccionado = cmbEstudiante.getValue();
        if (estudianteSeleccionado == null) {
            throw new IllegalArgumentException("Debes seleccionar un estudiante.");
        }

        Grupo grupoSeleccionado = cmbGrupo.getValue();
        if (grupoSeleccionado == null) {
            throw new IllegalArgumentException("Debes seleccionar un grupo.");
        }

        String textoNota = txtNotaFinal.getText() != null ? txtNotaFinal.getText().trim() : "";
        double nota;
        if (textoNota.isEmpty()) {
            nota = 0.0;
        } else {
            // Acepta tanto coma como punto decimal
            String normalizada = textoNota.replace(',', '.');
            try {
                nota = Double.parseDouble(normalizada);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("La nota final debe ser un número entre 0 y 5 (ej. 4,5 o 4.5).");
            }
        }

        if (nota < 0.0 || nota > 5.0) {
            throw new IllegalArgumentException("La nota final debe estar entre 0 y 5.");
        }

        String estado = cmbEstado.getValue() != null ? cmbEstado.getValue() : "ACTIVO";

        Inscripcion inscripcion = new Inscripcion(
                estudianteSeleccionado.getId(),
                grupoSeleccionado.getId(),
                nota,
                estado
        );
        if (actual != null) {
            inscripcion.setId(actual.getId());
            inscripcion.setCreatedAt(actual.getCreatedAt());
        }
        return inscripcion;
    }

    @Override
    protected void guardarEntidadEnBD(Inscripcion entidad, boolean esEdicion) {
        if (esEdicion) {
            controlador.actualizarInscripcion(entidad);
        } else {
            controlador.registrarInscripcion(entidad);
        }
    }

    @Override
    protected void eliminarEntidadEnBD(Inscripcion entidad) {
        controlador.eliminarInscripcion(entidad.getId());
    }

    @Override
    protected String obtenerDescripcionParaEliminar(Inscripcion entidad) {
        return "Estudiante: " + obtenerNombreEstudiante(entidad.getIdEstudiante())
                + "\nGrupo: " + formatearGrupo(mapaGrupos.get(entidad.getIdGrupo()), entidad.getIdGrupo());
    }
}
