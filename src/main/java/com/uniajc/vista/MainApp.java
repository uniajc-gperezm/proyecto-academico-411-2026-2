package com.uniajc.vista;

import java.net.URL;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Ventana principal de la aplicación JavaFX - Sistema Académico UNIAJC.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        BorderPane raiz = new BorderPane();

        // Encabezado limpio superior
        Label lblTitulo = new Label("Sistema Académico UNIAJC");
        lblTitulo.getStyleClass().add("titulo-app");

        Label lblSubtitulo = new Label("Gestión de Estudiantes, Docentes, Materias, Grupos e Inscripciones");
        lblSubtitulo.getStyleClass().add("subtitulo-app");

        VBox encabezado = new VBox(2, lblTitulo, lblSubtitulo);
        encabezado.getStyleClass().add("barra-titulo");
        raiz.setTop(encabezado);

        // Vistas CRUD de los 5 módulos (solo la primera carga al arrancar; las demás cargan al seleccionar)
        VistaEstudiante vistaEstudiante = new VistaEstudiante();
        VistaDocente vistaDocente = new VistaDocente(false);
        VistaMateria vistaMateria = new VistaMateria(false);
        VistaGrupo vistaGrupo = new VistaGrupo(false);
        VistaInscripcion vistaInscripcion = new VistaInscripcion(false);

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabEstudiantes = crearPestana("Estudiantes", vistaEstudiante, false);
        Tab tabDocentes = crearPestana("Docentes", vistaDocente, true);
        Tab tabMaterias = crearPestana("Materias", vistaMateria, true);
        Tab tabGrupos = crearPestana("Grupos", vistaGrupo, true);
        Tab tabInscripciones = crearPestana("Inscripciones", vistaInscripcion, true);

        tabPane.getTabs().addAll(
                tabEstudiantes,
                tabDocentes,
                tabMaterias,
                tabGrupos,
                tabInscripciones
        );

        raiz.setCenter(tabPane);

        Scene escena = new Scene(raiz, 1000, 650);
        URL cssUrl = getClass().getResource("/estilos.css");
        if (cssUrl != null) {
            escena.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("Sistema Académico UNIAJC");
        stage.setMinWidth(800);
        stage.setMinHeight(550);
        stage.setScene(escena);
        stage.show();
    }

    private Tab crearPestana(String titulo, VistaCrudBase<?> vista, boolean recargarAlSeleccionar) {
        Tab tab = new Tab(titulo, vista);
        if (recargarAlSeleccionar) {
            tab.setOnSelectionChanged(evento -> {
                if (tab.isSelected()) {
                    vista.recargarDatos();
                }
            });
        }
        return tab;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
