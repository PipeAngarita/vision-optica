package com.magmasoft.vision;

import com.magmasoft.vision.seguridad.LimitadorIntentos;
import org.junit.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

/** Pruebas del bloqueo por intentos fallidos de inicio de sesion. */
public class LimitadorIntentosTest {

    /** Reloj que se puede adelantar a voluntad. */
    private static class RelojManual extends Clock {
        private Instant ahora = Instant.parse("2026-11-26T12:00:00Z");
        void avanzarMinutos(long m) { ahora = ahora.plusSeconds(m * 60); }
        @Override public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId z) { return this; }
        @Override public Instant instant() { return ahora; }
    }

    @Test
    public void sinFallosNoEstaBloqueado() {
        assertFalse(new LimitadorIntentos().estaBloqueado("admin|1.1.1.1"));
    }

    @Test
    public void cuatroFallosTodaviaPermiten() {
        LimitadorIntentos l = new LimitadorIntentos(new RelojManual());
        for (int i = 0; i < 4; i++) l.registrarFallo("a");
        assertFalse(l.estaBloqueado("a"));
    }

    @Test
    public void elQuintoFalloBloquea() {
        LimitadorIntentos l = new LimitadorIntentos(new RelojManual());
        for (int i = 0; i < LimitadorIntentos.MAX_INTENTOS; i++) l.registrarFallo("a");
        assertTrue(l.estaBloqueado("a"));
        assertEquals(5, l.minutosRestantes("a"));
    }

    @Test
    public void elBloqueoTerminaConElTiempo() {
        RelojManual r = new RelojManual();
        LimitadorIntentos l = new LimitadorIntentos(r);
        for (int i = 0; i < 5; i++) l.registrarFallo("a");
        r.avanzarMinutos(6);
        assertFalse(l.estaBloqueado("a"));
        l.registrarFallo("a");
        assertFalse("Tras el bloqueo el conteo empieza de nuevo", l.estaBloqueado("a"));
    }

    @Test
    public void unIngresoCorrectoBorraLosFallos() {
        LimitadorIntentos l = new LimitadorIntentos(new RelojManual());
        for (int i = 0; i < 4; i++) l.registrarFallo("a");
        l.registrarExito("a");
        l.registrarFallo("a");
        assertFalse(l.estaBloqueado("a"));
    }

    @Test
    public void losUsuariosSeBloqueanPorSeparado() {
        LimitadorIntentos l = new LimitadorIntentos(new RelojManual());
        for (int i = 0; i < 5; i++) l.registrarFallo("a");
        assertTrue(l.estaBloqueado("a"));
        assertFalse(l.estaBloqueado("b"));
    }
}
