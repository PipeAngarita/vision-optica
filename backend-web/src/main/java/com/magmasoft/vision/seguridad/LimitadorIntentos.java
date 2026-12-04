package com.magmasoft.vision.seguridad;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Limita los intentos fallidos de inicio de sesion para frenar los ataques de
 * fuerza bruta: tras {@value #MAX_INTENTOS} fallos seguidos la clave (usuario y
 * direccion) queda bloqueada durante {@link #BLOQUEO}.
 *
 * Es seguro entre hilos y recibe el reloj por constructor para poder probarlo.
 */
public class LimitadorIntentos {

    /** Fallos permitidos antes de bloquear. */
    public static final int MAX_INTENTOS = 5;
    /** Duracion del bloqueo. */
    public static final Duration BLOQUEO = Duration.ofMinutes(5);

    private static final class Registro {
        int fallos;
        Instant bloqueadoHasta = Instant.MIN;
    }

    private final Clock reloj;
    private final ConcurrentMap<String, Registro> registros = new ConcurrentHashMap<>();

    public LimitadorIntentos() {
        this(Clock.systemUTC());
    }

    public LimitadorIntentos(Clock reloj) {
        this.reloj = reloj;
    }

    /** Indica si la clave esta bloqueada en este momento. */
    public boolean estaBloqueado(String clave) {
        Registro r = registros.get(clave);
        if (r == null) {
            return false;
        }
        synchronized (r) {
            if (r.bloqueadoHasta.isAfter(reloj.instant())) {
                return true;
            }
            if (r.fallos >= MAX_INTENTOS) {   // el bloqueo ya vencio
                r.fallos = 0;
            }
            return false;
        }
    }

    /** Minutos que faltan para que termine el bloqueo (0 si no esta bloqueada). */
    public long minutosRestantes(String clave) {
        Registro r = registros.get(clave);
        if (r == null) {
            return 0;
        }
        synchronized (r) {
            long s = Duration.between(reloj.instant(), r.bloqueadoHasta).getSeconds();
            return s <= 0 ? 0 : (s + 59) / 60;
        }
    }

    /** Anota un intento fallido y bloquea la clave al llegar al maximo. */
    public void registrarFallo(String clave) {
        Registro r = registros.computeIfAbsent(clave, k -> new Registro());
        synchronized (r) {
            r.fallos++;
            if (r.fallos >= MAX_INTENTOS) {
                r.bloqueadoHasta = reloj.instant().plus(BLOQUEO);
            }
        }
    }

    /** Borra el historial de fallos tras un ingreso correcto. */
    public void registrarExito(String clave) {
        registros.remove(clave);
    }
}
