package com.uniajc.modelo;

import java.time.LocalDateTime;

public class Estudiante {

    private int id;
    private String name;
    private String program; // Equivalente a specialty en Docente
    private String email;
    private LocalDateTime createdAt;

    // Constructor vacío (Requerido para algunos frameworks y mapeos)
    public Estudiante() {
    }

    // Constructor con parámetros completos
    public Estudiante(int id, String name, String program, String email, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.program = program;
        this.email = email;
        this.createdAt = createdAt;
    }

    // Constructor sin id ni fecha para creación de nuevos estudiantes
    public Estudiante(String name, String program, String email) {
        this.name = name;
        this.program = program;
        this.email = email;
    }

    // --- Getters y Setters ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}