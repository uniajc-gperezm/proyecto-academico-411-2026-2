package com.uniajc.servicios;

import com.uniajc.dao.UsuarioDao;
import com.uniajc.modelo.Usuario;
import com.uniajc.util.PasswordUtil;

public class UsuarioService {

    private final UsuarioDao dao;

    public UsuarioService() { this(new UsuarioDao()); }

    // Constructor con DAO inyectado: permite probar el servicio con JUnit sin base de datos.
    public UsuarioService(UsuarioDao dao) { this.dao = dao; }

    public void registrar(String username, String password, String rol) {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("El usuario es obligatorio");
        if (password == null || password.length() < 6)
            throw new IllegalArgumentException("La contraseña debe tener mínimo 6 caracteres");
        String nombre = username.trim();
        if (dao.buscarPorUsername(nombre).isPresent())
            throw new IllegalArgumentException("El usuario ya existe");

        String salt = PasswordUtil.generarSalt();
        String hash = PasswordUtil.hash(password, salt);
        dao.guardar(new Usuario(0, nombre, hash, salt, rol == null || rol.isBlank() ? "ADMIN" : rol));
    }

    public boolean autenticar(String username, String password) {
        if (username == null || password == null) return false;
        return dao.buscarPorUsername(username.trim())
                .map(u -> PasswordUtil.verificar(password, u.getSalt(), u.getPasswordHash()))
                .orElse(false);
    }
}
