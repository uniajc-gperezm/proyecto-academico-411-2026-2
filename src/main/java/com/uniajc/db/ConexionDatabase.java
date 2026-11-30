package com.uniajc.db;

// 1. Importar las clases necesarias de JDBC
import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.SQLException;

// Otras importaciones necesarias para gestionar archivos de propiedades
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import java.util.Properties;

public class ConexionDatabase {
    // Conexión única (singleton)
    private static Connection connection = null;

    /**
     * Obtiene la conexión a la base de datos. Si no existe, la crea usando
     * config.properties.
     * 
     * @return Objeto Connection listo para usar.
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

    /**
     * Cierra la conexión a la base de datos si está abierta.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Connection closed successfully.");
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("Failed to close connection. " + e.getMessage());
            }
        }
    }
}
