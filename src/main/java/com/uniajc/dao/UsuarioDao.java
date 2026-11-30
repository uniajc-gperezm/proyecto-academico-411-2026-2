package com.uniajc.dao;

import com.uniajc.config.ConexionDatabase;
import com.uniajc.modelo.Usuario;
import java.sql.*;
import java.util.Optional;

public class UsuarioDao {

    // CREATE
    public void guardar(Usuario u) {
        String sql = "INSERT INTO usuario(username, password_hash, salt, rol) VALUES (?, ?, ?, ?)";
        try (Connection c = ConexionDatabase.getConexion();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getSalt());
            ps.setString(4, u.getRol());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) u.setIdUsuario(k.getInt(1)); }
        } catch (SQLException e) { throw new DaoException("Error al guardar usuario: " + e.getMessage(), e); }
    }

    // READ - By Field (username)
    public Optional<Usuario> buscarPorUsername(String username) {
        String sql = "SELECT * FROM usuario WHERE username = ?";
        try (Connection c = ConexionDatabase.getConexion(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new Usuario(rs.getInt("id_usuario"), rs.getString("username"),
                        rs.getString("password_hash"), rs.getString("salt"), rs.getString("rol")));
            }
        } catch (SQLException e) { throw new DaoException("Error al consultar usuario: " + e.getMessage(), e); }
    }
}
