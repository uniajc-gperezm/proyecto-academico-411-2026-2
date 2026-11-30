package com.uniajc.servicios;

import static org.junit.jupiter.api.Assertions.*;

import com.uniajc.dao.UsuarioDao;
import com.uniajc.modelo.Usuario;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UsuarioServiceTest {

    /** DAO en memoria: así las pruebas no dependen de la base de datos remota. */
    static class DaoFalso extends UsuarioDao {
        final Map<String, Usuario> datos = new HashMap<>();

        @Override
        public void guardar(Usuario u) { datos.put(u.getUsername(), u); }

        @Override
        public Optional<Usuario> buscarPorUsername(String username) {
            return Optional.ofNullable(datos.get(username));
        }
    }

    private DaoFalso dao;
    private UsuarioService servicio;

    @BeforeEach
    void iniciar() {
        dao = new DaoFalso();
        servicio = new UsuarioService(dao);
    }

    @Test
    void registrarGuardaHashYNoLaContrasenaEnTextoPlano() {
        servicio.registrar("samir", "clave123", "ADMIN");
        Usuario guardado = dao.datos.get("samir");
        assertNotNull(guardado);
        assertNotEquals("clave123", guardado.getPasswordHash());
        assertEquals(128, guardado.getPasswordHash().length());
    }

    @Test
    void registrarUsuarioDuplicadoLanzaExcepcion() {
        servicio.registrar("samir", "clave123", "ADMIN");
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar("samir", "otra1234", "ADMIN"));
    }

    @Test
    void registrarConContrasenaCortaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar("samir", "123", "ADMIN"));
    }

    @Test
    void registrarSinUsuarioLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar("  ", "clave123", "ADMIN"));
    }

    @Test
    void autenticarConCredencialesCorrectas() {
        servicio.registrar("samir", "clave123", "ADMIN");
        assertTrue(servicio.autenticar("samir", "clave123"));
    }

    @Test
    void autenticarConContrasenaIncorrectaFalla() {
        servicio.registrar("samir", "clave123", "ADMIN");
        assertFalse(servicio.autenticar("samir", "incorrecta"));
    }

    @Test
    void autenticarUsuarioInexistenteFalla() {
        assertFalse(servicio.autenticar("nadie", "clave123"));
    }
}
