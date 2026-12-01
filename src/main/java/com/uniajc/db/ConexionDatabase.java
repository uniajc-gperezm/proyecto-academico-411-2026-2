package com.uniajc.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConexionDatabase {
    /**
     * Crea una conexión nueva usando los valores de config.properties.
     * 
     * @return Conexión JDBC lista para usar y cerrar por quien la solicitó.
     * @throws SQLException si no se puede leer la configuración o conectar.
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                File archivoConfig = new File("config.properties");
                if (!archivoConfig.exists() || !archivoConfig.isFile()) {
                    throw new IllegalStateException(
                        "No se encontró el archivo config.properties. Crea el archivo a partir de config.properties.example."
                    );
                }

                Properties properties = new Properties();
                try (FileInputStream fis = new FileInputStream(archivoConfig)) {
                    properties.load(fis);
                }

                String url = properties.getProperty("URL");
                String user = properties.getProperty("USERNAME");
                String password = properties.getProperty("PASSWORD");

                if (url == null || url.isBlank() || user == null || user.isBlank() || password == null) {
                    throw new IllegalStateException(
                        "El archivo config.properties debe contener las claves URL, USERNAME y PASSWORD."
                    );
                }

                connection = DriverManager.getConnection(url.trim(), user.trim(), password.trim());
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

    private static String getRequiredProperty(Properties properties, String key) throws SQLException {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new SQLException("Falta la propiedad requerida " + key + " en config.properties.");
        }
        return value;
    }
}
