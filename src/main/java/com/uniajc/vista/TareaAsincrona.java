package com.uniajc.vista;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javafx.concurrent.Task;

/**
 * Clase auxiliar para ejecutar consultas y operaciones de base de datos
 * fuera del hilo de interfaz gráfica de JavaFX (evita congelar la ventana).
 */
public final class TareaAsincrona {

    private TareaAsincrona() {
    }

    /**
     * Ejecuta una operación en un hilo en segundo plano.
     *
     * @param operacion       Lógica que accede a la base de datos.
     * @param alIniciar       Acción en el hilo JavaFX antes de empezar (ej. mostrar indicador).
     * @param alCompletar     Acción en el hilo JavaFX cuando termina con éxito.
     * @param alFallar        Acción en el hilo JavaFX si ocurre una excepción.
     * @param <T>             Tipo de resultado.
     */
    public static <T> void ejecutar(
            Callable<T> operacion,
            Runnable alIniciar,
            Consumer<T> alCompletar,
            Consumer<Throwable> alFallar) {

        if (alIniciar != null) {
            alIniciar.run();
        }

        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return operacion.call();
            }
        };

        task.setOnSucceeded(evento -> {
            if (alCompletar != null) {
                alCompletar.accept(task.getValue());
            }
        });

        task.setOnFailed(evento -> {
            if (alFallar != null) {
                alFallar.accept(task.getException());
            }
        });

        Thread hilo = new Thread(task, "hilo-bd-uniajc");
        hilo.setDaemon(true);
        hilo.start();
    }

    /**
     * Convierte una excepción en un mensaje claro para el usuario en español.
     */
    public static String obtenerMensajeError(Throwable error) {
        if (error == null) {
            return "Ocurrió un error inesperado.";
        }
        String msg = error.getMessage() != null ? error.getMessage() : "";
        if (error instanceof IllegalStateException
                || msg.toLowerCase().contains("config.properties")
                || msg.toLowerCase().contains("conectar a la base de datos")
                || msg.toLowerCase().contains("connection")) {
            return "No se pudo conectar a la base de datos. Revisa config.properties.";
        }
        return msg.isEmpty() ? "Ocurrió un error al procesar la solicitud." : msg;
    }
}
