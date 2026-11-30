package com.uniajc.modelo;

public class Usuario {
    private int idUsuario;
    private String username;
    private String passwordHash;
    private String salt;
    private String rol;

    public Usuario(int idUsuario, String username, String passwordHash, String salt, String rol) {
        this.idUsuario = idUsuario;
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.rol = rol;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }
    public String getRol() { return rol; }
}
