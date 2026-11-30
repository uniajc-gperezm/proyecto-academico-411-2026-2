package com.uniajc.vista;

import java.util.List;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Clase base reutilizable para las pestañas CRUD en JavaFX.
 * Construye buscador en vivo, botones Nuevo/Editar/Eliminar/Recargar,
 * indicador de carga, avisos de estado, TableView y diálogo modal.
 *
 * @param <T> Tipo de la entidad gestionada en la vista.
 */
public abstract class VistaCrudBase<T> extends BorderPane {

    protected final ObservableList<T> listaDatos = FXCollections.observableArrayList();
    protected final FilteredList<T> listaFiltrada = new FilteredList<>(listaDatos, p -> true);
    protected final TableView<T> tabla = new TableView<>();
    protected final TextField campoBuscar = new TextField();

    private final Button btnNuevo = new Button("Nuevo");
    private final Button btnEditar = new Button("Editar");
    private final Button btnEliminar = new Button("Eliminar");
    private final Button btnRecargar = new Button("Recargar");

    private final ProgressIndicator indicadorCarga = new ProgressIndicator();
    private final Label lblCargando = new Label("Cargando...");
    private final HBox contenedorCarga = new HBox(6, indicadorCarga, lblCargando);
    private final Label lblAviso = new Label();

    protected VistaCrudBase() {
        getStyleClass().add("panel-vista");
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // Barra superior con buscador y botones
        campoBuscar.setPromptText("Buscar en vivo...");
        campoBuscar.setPrefWidth(260);
        campoBuscar.textProperty().addListener((obs, anterior, texto) -> aplicarFiltro(texto));

        btnNuevo.getStyleClass().add("btn-primario");
        btnEditar.getStyleClass().add("btn-primario");
        btnEliminar.getStyleClass().add("btn-eliminar");
        btnRecargar.getStyleClass().add("btn-cancelar");

        // Deshabilitar Editar y Eliminar hasta que se seleccione una fila
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, ant, seleccionado) -> {
            boolean haySeleccion = seleccionado != null;
            btnEditar.setDisable(!haySeleccion);
            btnEliminar.setDisable(!haySeleccion);
        });

        // Doble clic sobre una fila abre el diálogo de edición
        tabla.setRowFactory(tv -> {
            TableRow<T> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !fila.isEmpty()) {
                    abrirDialogoFormulario(fila.getItem());
                }
            });
            return fila;
        });

        btnNuevo.setOnAction(e -> abrirDialogoFormulario(null));
        btnEditar.setOnAction(e -> {
            T seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado != null) {
                abrirDialogoFormulario(seleccionado);
            }
        });
        btnEliminar.setOnAction(e -> confirmarYEliminar());
        btnRecargar.setOnAction(e -> recargarDatos());

        indicadorCarga.setPrefSize(18, 18);
        lblCargando.setStyle("-fx-text-fill: #7F8C8D; -fx-font-size: 12px;");
        contenedorCarga.setAlignment(Pos.CENTER_LEFT);
        contenedorCarga.setVisible(false);
        contenedorCarga.setManaged(false);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox barraSuperior = new HBox(10,
                campoBuscar,
                contenedorCarga,
                espaciador,
                btnNuevo,
                btnEditar,
                btnEliminar,
                btnRecargar
        );
        barraSuperior.setAlignment(Pos.CENTER_LEFT);
        barraSuperior.getStyleClass().add("barra-acciones");

        lblAviso.setVisible(false);
        lblAviso.setManaged(false);
        lblAviso.setMaxWidth(Double.MAX_VALUE);

        VBox contenedorSuperior = new VBox(8, barraSuperior, lblAviso);
        contenedorSuperior.setPadding(new Insets(0, 0, 12, 0));
        setTop(contenedorSuperior);

        // Configuración de la tabla central
        Label placeholderVacio = new Label("Sin registros");
        placeholderVacio.getStyleClass().add("etiqueta-vacia");
        tabla.setPlaceholder(placeholderVacio);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setItems(listaFiltrada);

        configurarColumnas(tabla);
        setCenter(tabla);
    }

    private void aplicarFiltro(String textoBusqueda) {
        String filtro = textoBusqueda == null ? "" : textoBusqueda.trim().toLowerCase();
        listaFiltrada.setPredicate(item -> {
            if (filtro.isEmpty()) {
                return true;
            }
            return coincideBusqueda(item, filtro);
        });
    }

    /**
     * Carga los datos desde la base de datos en segundo plano.
     */
    public final void recargarDatos() {
        TareaAsincrona.ejecutar(
                this::cargarEntidadesDesdeBD,
                () -> mostrarCargando(true),
                datos -> {
                    mostrarCargando(false);
                    listaDatos.setAll(datos);
                    aplicarFiltro(campoBuscar.getText());
                },
                error -> {
                    mostrarCargando(false);
                    mostrarAviso(TareaAsincrona.obtenerMensajeError(error), false);
                }
        );
    }

    protected void mostrarCargando(boolean activo) {
        contenedorCarga.setVisible(activo);
        contenedorCarga.setManaged(activo);
        btnNuevo.setDisable(activo);
        btnRecargar.setDisable(activo);
    }

    /**
     * Muestra un mensaje breve de éxito o de error en la parte superior de la vista.
     */
    protected void mostrarAviso(String mensaje, boolean esExito) {
        lblAviso.setText(mensaje);
        lblAviso.getStyleClass().removeAll("aviso-exito", "aviso-error");
        lblAviso.getStyleClass().add(esExito ? "aviso-exito" : "aviso-error");
        lblAviso.setVisible(true);
        lblAviso.setManaged(true);

        if (esExito) {
            PauseTransition pausa = new PauseTransition(Duration.seconds(4));
            pausa.setOnFinished(e -> {
                lblAviso.setVisible(false);
                lblAviso.setManaged(false);
            });
            pausa.play();
        }
    }

    protected void ocultarAviso() {
        lblAviso.setVisible(false);
        lblAviso.setManaged(false);
    }

    private void abrirDialogoFormulario(T entidadActual) {
        boolean esEdicion = entidadActual != null;

        Stage dialogo = new Stage();
        dialogo.initModality(Modality.APPLICATION_MODAL);
        if (getScene() != null && getScene().getWindow() != null) {
            dialogo.initOwner(getScene().getWindow());
        }
        dialogo.setTitle(esEdicion ? "Editar " + getNombreSingular() : "Nuevo " + getNombreSingular());
        dialogo.setResizable(false);

        Label lblTitulo = new Label(esEdicion ? "Editar " + getNombreSingular() : "Registrar " + getNombreSingular());
        lblTitulo.getStyleClass().add("dialogo-titulo");

        GridPane gridCampos = new GridPane();
        gridCampos.setHgap(12);
        gridCampos.setVgap(12);

        construirFormulario(gridCampos, entidadActual);

        Label lblError = new Label();
        lblError.getStyleClass().add("etiqueta-error-formulario");
        lblError.setWrapText(true);
        lblError.setMaxWidth(360);
        lblError.setVisible(false);
        lblError.setManaged(false);

        Button btnGuardar = new Button("Guardar");
        btnGuardar.getStyleClass().add("btn-guardar");
        btnGuardar.setDefaultButton(true);

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("btn-cancelar");
        btnCancelar.setCancelButton(true);
        btnCancelar.setOnAction(e -> dialogo.close());

        ProgressIndicator spinnerGuardar = new ProgressIndicator();
        spinnerGuardar.setPrefSize(18, 18);
        spinnerGuardar.setVisible(false);

        btnGuardar.setOnAction(e -> {
            lblError.setVisible(false);
            lblError.setManaged(false);

            final T entidadAProcesar;
            try {
                entidadAProcesar = leerEntidadDesdeFormulario(entidadActual);
            } catch (IllegalArgumentException ex) {
                mostrarErrorEnDialogo(lblError, ex.getMessage());
                return;
            }

            btnGuardar.setDisable(true);
            btnCancelar.setDisable(true);
            spinnerGuardar.setVisible(true);

            TareaAsincrona.ejecutar(
                    () -> {
                        guardarEntidadEnBD(entidadAProcesar, esEdicion);
                        return null;
                    },
                    null,
                    ok -> {
                        dialogo.close();
                        mostrarAviso(
                                getNombreSingular() + (esEdicion ? " actualizado correctamente." : " registrado correctamente."),
                                true
                        );
                        recargarDatos();
                    },
                    error -> {
                        btnGuardar.setDisable(false);
                        btnCancelar.setDisable(false);
                        spinnerGuardar.setVisible(false);
                        mostrarErrorEnDialogo(lblError, TareaAsincrona.obtenerMensajeError(error));
                    }
            );
        });

        HBox barraBotones = new HBox(10, spinnerGuardar, btnCancelar, btnGuardar);
        barraBotones.setAlignment(Pos.CENTER_RIGHT);
        barraBotones.setPadding(new Insets(8, 0, 0, 0));

        VBox contenedor = new VBox(16, lblTitulo, gridCampos, lblError, barraBotones);
        contenedor.getStyleClass().add("dialogo-contenedor");
        contenedor.setPrefWidth(410);

        Scene escena = new Scene(contenedor);
        if (getScene() != null) {
            escena.getStylesheets().addAll(getScene().getStylesheets());
        }
        dialogo.setScene(escena);
        dialogo.showAndWait();
    }

    private void mostrarErrorEnDialogo(Label lblError, String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
        if (lblError.getScene() != null && lblError.getScene().getWindow() != null) {
            lblError.getScene().getWindow().sizeToScene();
        }
    }

    private void confirmarYEliminar() {
        T seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText("¿Deseas eliminar este registro de " + getNombreSingular() + "?");
        alerta.setContentText(obtenerDescripcionParaEliminar(seleccionado));

        ButtonType botonSi = new ButtonType("Sí, eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType botonCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        alerta.getButtonTypes().setAll(botonSi, botonCancelar);

        if (getScene() != null && getScene().getWindow() != null) {
            alerta.initOwner(getScene().getWindow());
        }

        alerta.showAndWait().ifPresent(respuesta -> {
            if (respuesta == botonSi) {
                TareaAsincrona.ejecutar(
                        () -> {
                            eliminarEntidadEnBD(seleccionado);
                            return null;
                        },
                        () -> mostrarCargando(true),
                        ok -> {
                            mostrarCargando(false);
                            mostrarAviso(getNombreSingular() + " eliminado correctamente.", true);
                            recargarDatos();
                        },
                        error -> {
                            mostrarCargando(false);
                            mostrarAviso(TareaAsincrona.obtenerMensajeError(error), false);
                        }
                );
            }
        });
    }

    // Métodos que cada vista específica debe implementar
    protected abstract String getNombreSingular();

    protected abstract void configurarColumnas(TableView<T> tabla);

    protected abstract boolean coincideBusqueda(T item, String textoMinusculas);

    protected abstract List<T> cargarEntidadesDesdeBD();

    protected abstract void construirFormulario(GridPane grid, T entidadActual);

    protected abstract T leerEntidadDesdeFormulario(T entidadActual);

    protected abstract void guardarEntidadEnBD(T entidad, boolean esEdicion);

    protected abstract void eliminarEntidadEnBD(T entidad);

    protected abstract String obtenerDescripcionParaEliminar(T entidad);
}
