package com.magmasoft.vision;

import com.magmasoft.vision.seguridad.GestorClaves;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Pruebas unitarias del modulo de Seguridad (GestorClaves).
 * No requieren base de datos: validan la logica de cifrado de forma aislada.
 *
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 */
public class GestorClavesTest {

    @Test
    public void saltDebeTener32CaracteresHexadecimales() {
        String salt = GestorClaves.generarSalt();
        assertEquals("La sal debe tener 32 caracteres", 32, salt.length());
        assertTrue("La sal debe ser hexadecimal", salt.matches("[0-9a-f]{32}"));
    }

    @Test
    public void dosSaltsConsecutivosDebenSerDiferentes() {
        assertNotEquals("Cada sal debe ser aleatoria",
                GestorClaves.generarSalt(), GestorClaves.generarSalt());
    }

    @Test
    public void hashDebeTener64CaracteresHexadecimales() {
        String hash = GestorClaves.calcularHash("clave123", GestorClaves.generarSalt());
        assertEquals("SHA-256 produce 64 caracteres hex", 64, hash.length());
        assertTrue(hash.matches("[0-9a-f]{64}"));
    }

    @Test
    public void mismaClaveYMismaSalProducenElMismoHash() {
        String salt = GestorClaves.generarSalt();
        assertEquals(GestorClaves.calcularHash("secreta2026", salt),
                     GestorClaves.calcularHash("secreta2026", salt));
    }

    @Test
    public void mismaClaveConSalesDistintasProduceHashesDistintos() {
        assertNotEquals("La sal debe evitar hashes identicos entre usuarios",
                GestorClaves.calcularHash("secreta2026", GestorClaves.generarSalt()),
                GestorClaves.calcularHash("secreta2026", GestorClaves.generarSalt()));
    }

    @Test
    public void verificarAceptaLaClaveCorrecta() {
        String salt = GestorClaves.generarSalt();
        String hash = GestorClaves.calcularHash("miClaveSegura", salt);
        assertTrue(GestorClaves.verificar("miClaveSegura", salt, hash));
    }

    @Test
    public void verificarRechazaLaClaveIncorrecta() {
        String salt = GestorClaves.generarSalt();
        String hash = GestorClaves.calcularHash("miClaveSegura", salt);
        assertFalse(GestorClaves.verificar("claveEquivocada", salt, hash));
    }

    @Test
    public void verificarRechazaValoresNulos() {
        String salt = GestorClaves.generarSalt();
        String hash = GestorClaves.calcularHash("abc", salt);
        assertFalse(GestorClaves.verificar(null, salt, hash));
        assertFalse(GestorClaves.verificar("abc", null, hash));
        assertFalse(GestorClaves.verificar("abc", salt, null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void calcularHashConClaveNulaLanzaExcepcion() {
        GestorClaves.calcularHash(null, GestorClaves.generarSalt());
    }
}
