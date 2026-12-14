package pe.edu.unsa.menteencasa.autenticacion.domain;

import org.junit.jupiter.api.Test;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.InMemoryUsuarioRepository;
import pe.edu.unsa.menteencasa.autenticacion.infrastructure.Pbkdf2PasswordHasher;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioYHasherTest {

    @Test
    void usuarioValidaInvariantesYOcultaHashEnToString() {
        Clock c1 = Clock.fixed(Instant.parse("2026-12-14T10:00:00Z"), ZoneOffset.UTC);
        Clock c2 = Clock.fixed(Instant.parse("2026-12-14T11:00:00Z"), ZoneOffset.UTC);

        Usuario u = new Usuario(
                UUID.randomUUID(),
                "20239999",
                "Ana Perez",
                "pbkdf2_sha256$65536$salt$secretoHash",
                RolUsuario.ESTUDIANTE,
                true,
                c1
        );

        assertTrue(u.isActivo());
        assertFalse(u.toString().contains("secretoHash"));
        u.desactivar(c2);
        assertFalse(u.isActivo());
        assertEquals(c2.instant(), u.getAuditoria().getActualizadoEn().toInstant(ZoneOffset.UTC));
        u.activar(c2);
        assertTrue(u.isActivo());

        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("123", "Ana", "hash", RolUsuario.ESTUDIANTE));
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("20239999", "  ", "hash", RolUsuario.ESTUDIANTE));
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("20239999", "Ana", "", RolUsuario.ESTUDIANTE));
        assertThrows(IllegalArgumentException.class, () -> RolUsuario.desdeTexto("ADMIN"));
        assertEquals(RolUsuario.PSICOLOGO, RolUsuario.desdeTexto("psicologo"));
    }

    @Test
    void pbkdf2UsaSalAleatoriaYVerificaCorrectamente() {
        Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();
        String hash1 = hasher.hashear("ClaveSegura123");
        String hash2 = hasher.hashear("ClaveSegura123");

        assertNotEquals("ClaveSegura123", hash1);
        assertNotEquals(hash1, hash2);
        assertTrue(hash1.startsWith("pbkdf2_sha256$"));
        assertTrue(hasher.verificar("ClaveSegura123", hash1));
        assertTrue(hasher.verificar("ClaveSegura123", hash2));
        assertFalse(hasher.verificar("OtraClave123", hash1));
        assertFalse(hasher.verificar(null, hash1));
        assertFalse(hasher.verificar("ClaveSegura123", "formato_invalido"));
    }

    @Test
    void inMemoryUsuarioRepositoryPrecargaCincoUsuariosExactos() {
        Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();
        InMemoryUsuarioRepository repo = new InMemoryUsuarioRepository(hasher);

        Usuario est1 = repo.buscarPorCodigo("20214567").orElseThrow();
        assertEquals("Diego Canqui", est1.getNombreCompleto());
        assertEquals(RolUsuario.ESTUDIANTE, est1.getRol());
        assertEquals(Sesion.generarEstudianteIdDeterministico("20214567"), est1.getId());
        assertTrue(hasher.verificar("Password123*", est1.getHashContrasena()));

        Usuario est2 = repo.buscarPorCodigo("20261234").orElseThrow();
        assertEquals("Diego Villanueva", est2.getNombreCompleto());
        assertEquals(RolUsuario.ESTUDIANTE, est2.getRol());
        assertEquals(Sesion.generarEstudianteIdDeterministico("20261234"), est2.getId());
        assertTrue(hasher.verificar("password", est2.getHashContrasena()));

        Usuario psi1 = repo.buscarPorId(UUID.fromString("11111111-1111-1111-1111-111111111111")).orElseThrow();
        assertEquals("10000001", psi1.getCodigoUniversitario());
        assertEquals("Dr. Rodrigo Rogers Maslow", psi1.getNombreCompleto());
        assertEquals(RolUsuario.PSICOLOGO, psi1.getRol());
        assertTrue(hasher.verificar("Psico123*", psi1.getHashContrasena()));

        Usuario psi2 = repo.buscarPorId(UUID.fromString("22222222-2222-2222-2222-222222222222")).orElseThrow();
        assertEquals("10000002", psi2.getCodigoUniversitario());
        assertEquals("Dr. Johan Jung Erikson", psi2.getNombreCompleto());
        assertEquals(RolUsuario.PSICOLOGO, psi2.getRol());
        assertTrue(hasher.verificar("Psico123*", psi2.getHashContrasena()));

        Usuario psi3 = repo.buscarPorId(UUID.fromString("44444444-4444-4444-4444-444444444444")).orElseThrow();
        assertEquals("10000003", psi3.getCodigoUniversitario());
        assertEquals("Dr. Luis Pavlov Skinner", psi3.getNombreCompleto());
        assertEquals(RolUsuario.PSICOLOGO, psi3.getRol());
        assertTrue(hasher.verificar("Psico123*", psi3.getHashContrasena()));
    }
}
