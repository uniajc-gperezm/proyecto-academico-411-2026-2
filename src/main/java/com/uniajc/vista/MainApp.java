package com.uniajc.vista;

import java.net.URL;
import javafx.application.Application;
import javafx.geometry.Pos;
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

        // Panel de 5 pestañas principales
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabEstudiantes = new Tab("Estudiantes", new VistaEstudiante());
        Tab tabDocentes = new Tab("Docentes", crearVistaPendiente("Docentes", "Se habilitará en la Fase 2"));
        Tab tabMaterias = new Tab("Materias", crearVistaPendiente("Materias", "Se habilitará en la Fase 2"));
        Tab tabGrupos = new Tab("Grupos", crearVistaPendiente("Grupos", "Se habilitará en la Fase 3"));
        Tab tabInscripciones = new Tab("Inscripciones", crearVistaPendiente("Inscripciones", "Se habilitará en la Fase 3"));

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

    private VBox crearVistaPendiente(String modulo, String detalle) {
        Label lblModulo = new Label("Módulo de " + modulo);
        lblModulo.getStyleClass().add("titulo-app");

        Label lblDetalle = new Label(detalle);
        lblDetalle.getStyleClass().add("etiqueta-vacia");

        VBox caja = new VBox(8, lblModulo, lblDetalle);
        caja.setAlignment(Pos.CENTER);
        caja.getStyleClass().add("panel-vista");
        return caja;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
