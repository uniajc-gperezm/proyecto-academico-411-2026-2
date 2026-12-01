package com.uniajc.db;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionDatabase {

    // Conexión reutilizable; se vuelve a abrir si es null o fue cerrada
    private static Connection connection = null;

    /**
     * Obtiene la conexión a la base de datos usando variables de entorno
     * (DB_URL, DB_USERNAME, DB_PASSWORD) y/o el archivo config.properties.
     * Si la conexión no existe o está cerrada, crea una nueva.
     *
     * @return Objeto Connection listo para usar.
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Leer primero las variables de entorno opcionales
                String envUrl = leerVariableEntorno("DB_URL");
                String envUser = leerVariableEntorno("DB_USERNAME");
                String envPassword = leerVariableEntorno("DB_PASSWORD");

                Properties properties = new Properties();
                boolean faltanVariables = (envUrl == null || envUser == null || envPassword == null);

                if (faltanVariables) {
                    File archivoConfig = new File("config.properties");
                    if (!archivoConfig.exists() || !archivoConfig.isFile()) {
                        throw new IllegalStateException(
                            "No se encontró el archivo config.properties en: " + archivoConfig.getAbsolutePath()
                                + ". Crea el archivo a partir de config.properties.example o define las variables de entorno DB_URL, DB_USERNAME y DB_PASSWORD."
                        );
                    }

                    try (FileInputStream fis = new FileInputStream(archivoConfig)) {
                        properties.load(fis);
                    }
                }

                // Prioridad por clave: variable de entorno -> config.properties
                String url = resolverPropiedad(envUrl, properties, "URL", "DB_URL");
                String user = resolverPropiedad(envUser, properties, "USERNAME", "DB_USERNAME");
                String password = resolverPropiedad(envPassword, properties, "PASSWORD", "DB_PASSWORD");

                connection = DriverManager.getConnection(url, user, password);
            }
            return connection;
        } catch (SQLException error) {
            throw new IllegalStateException(
                "No se pudo conectar a la base de datos. Revisa config.properties. Detalle: " + error.getMessage(),
                error
            );
        } catch (IOException e) {
            throw new IllegalStateException(
                "Error al leer config.properties: " + e.getMessage(),
                e
            );
        }
    }

    /**
     * Cierra la conexión a la base de datos si está abierta.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                throw new IllegalStateException("No se pudo cerrar la conexión: " + e.getMessage(), e);
            }
        }
    }

    private static String leerVariableEntorno(String nombre) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private static String resolverPropiedad(String valorEntorno, Properties properties, String key, String envKey) {
        if (valorEntorno != null) {
            return valorEntorno;
        }
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                "Falta la propiedad requerida " + key + " en config.properties (o la variable de entorno " + envKey + ")."
            );
        }
        return value.trim();
    }
}
