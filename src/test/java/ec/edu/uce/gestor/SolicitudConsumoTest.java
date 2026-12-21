package ec.edu.uce.gestor;

import ec.edu.uce.gestor.Enum.EstadoSolicitud;
import ec.edu.uce.gestor.Enum.TipoContenido;
import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.Libro;
import ec.edu.uce.gestor.dominio.SolicitudConsumo;
import ec.edu.uce.gestor.dominio.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class SolicitudConsumoTest {

    private SolicitudConsumo solicitud;
    private Date fecha;

    @BeforeEach
    void setUp() {
        fecha = new Date();
        solicitud = new SolicitudConsumo(1, EstadoSolicitud.PENDIENTE, fecha, TipoContenido.SIN_ASIGNAR);
    }

    // ---------- AYUDAS ----------

    /** Contenido es abstracta: se crea una subclase mínima solo para las pruebas. */
    private Contenido contenido(String titulo, String autor) {
        return new Contenido(1, titulo, autor, "Genero", null) {
            @Override
            public int calcularTiempoConsumo() {
                return 0;
            }
        };
    }

    /** Devuelve un estado distinto de PENDIENTE (sin depender de los nombres de tu enum). */
    private EstadoSolicitud otroEstado() {
        for (EstadoSolicitud e : EstadoSolicitud.values()) {
            if (e != EstadoSolicitud.PENDIENTE) {
                return e;
            }
        }
        throw new IllegalStateException("EstadoSolicitud necesita al menos un valor distinto de PENDIENTE");
    }

    /** Devuelve un tipo distinto de SIN_ASIGNAR (sin depender de los nombres de tu enum). */
    private TipoContenido otroTipo() {
        for (TipoContenido t : TipoContenido.values()) {
            if (t != TipoContenido.SIN_ASIGNAR) {
                return t;
            }
        }
        throw new IllegalStateException("TipoContenido necesita al menos un valor distinto de SIN_ASIGNAR");
    }

    // ---------- CONSTRUCTORES ----------

    @Test
    void constructorPorDefectoUsaValoresPorDefecto() {
        SolicitudConsumo s = new SolicitudConsumo();
        assertEquals(0, s.getIdSolicitud());
        assertEquals(EstadoSolicitud.PENDIENTE, s.getEstado());
        assertEquals(TipoContenido.SIN_ASIGNAR, s.getTipoContenido());
        assertNotNull(s.getFechaSolicitud());
        assertNull(s.getSolicitante());
    }

    @Test
    void constructorBasicoAsignaDatos() {
        assertEquals(1, solicitud.getIdSolicitud());
        assertEquals(EstadoSolicitud.PENDIENTE, solicitud.getEstado());
        assertEquals(fecha, solicitud.getFechaSolicitud());
        assertEquals(TipoContenido.SIN_ASIGNAR, solicitud.getTipoContenido());
        assertNull(solicitud.getSolicitante());
    }

    @Test
    void constructorConEstadoYTipoNullUsaValoresPorDefecto() {
        SolicitudConsumo s = new SolicitudConsumo(2, null, fecha, null);
        assertEquals(EstadoSolicitud.PENDIENTE, s.getEstado());
        assertEquals(TipoContenido.SIN_ASIGNAR, s.getTipoContenido());
    }

    @Test
    void constructorConSolicitanteLoAsocia() {
        Usuario usuario = new Usuario("Jose", 1);
        SolicitudConsumo s = new SolicitudConsumo(3, EstadoSolicitud.PENDIENTE, fecha,
                TipoContenido.SIN_ASIGNAR, usuario);
        assertSame(usuario, s.getSolicitante());
    }

    // ---------- SETTERS ----------

    @Test
    void setEstadoValidoCambiaElEstado() {
        EstadoSolicitud nuevo = otroEstado();
        assertTrue(solicitud.setEstado(nuevo));
        assertEquals(nuevo, solicitud.getEstado());
    }

    @Test
    void setEstadoNullDevuelveFalseYNoCambia() {
        assertFalse(solicitud.setEstado(null));
        assertEquals(EstadoSolicitud.PENDIENTE, solicitud.getEstado());
    }

    @Test
    void setTipoContenidoValidoCambiaElTipo() {
        TipoContenido nuevo = otroTipo();
        assertTrue(solicitud.setTipoContenido(nuevo));
        assertEquals(nuevo, solicitud.getTipoContenido());
    }

    @Test
    void setTipoContenidoNullDevuelveFalseYNoCambia() {
        assertFalse(solicitud.setTipoContenido(null));
        assertEquals(TipoContenido.SIN_ASIGNAR, solicitud.getTipoContenido());
    }

    @Test
    void setFechaSolicitudAsignaLaFecha() {
        Date nueva = new Date(0);
        assertTrue(solicitud.setFechaSolicitud(nueva));
        assertEquals(nueva, solicitud.getFechaSolicitud());
    }

    @Test
    void setSolicitanteAsignaLaReferencia() {
        Usuario usuario = new Usuario("Jose", 1);
        solicitud.setSolicitante(usuario);
        assertSame(usuario, solicitud.getSolicitante());
    }

    // ---------- actualizarEstado (sobrecarga) ----------

    @Test
    void actualizarEstadoSoloEstado() {
        EstadoSolicitud nuevo = otroEstado();
        assertTrue(solicitud.actualizarEstado(nuevo));
        assertEquals(nuevo, solicitud.getEstado());
        assertEquals(fecha, solicitud.getFechaSolicitud());
    }

    @Test
    void actualizarEstadoYFecha() {
        EstadoSolicitud nuevo = otroEstado();
        Date nueva = new Date(0);
        assertTrue(solicitud.actualizarEstado(nuevo, nueva));
        assertEquals(nuevo, solicitud.getEstado());
        assertEquals(nueva, solicitud.getFechaSolicitud());
    }

    @Test
    void actualizarEstadoNullNoCambiaNadaNiLaFecha() {
        assertFalse(solicitud.actualizarEstado(null));
        assertFalse(solicitud.actualizarEstado(null, new Date(0)));
        assertEquals(EstadoSolicitud.PENDIENTE, solicitud.getEstado());
        assertEquals(fecha, solicitud.getFechaSolicitud());
    }

    // ---------- tieneMismoTipoContenido ----------

    @Test
    void tieneMismoTipoContenidoCompararTipos() {
        SolicitudConsumo mismoTipo = new SolicitudConsumo(2, EstadoSolicitud.PENDIENTE, fecha,
                TipoContenido.SIN_ASIGNAR);
        SolicitudConsumo otroTipoSol = new SolicitudConsumo(3, EstadoSolicitud.PENDIENTE, fecha, otroTipo());

        assertTrue(solicitud.tieneMismoTipoContenido(mismoTipo));
        assertFalse(solicitud.tieneMismoTipoContenido(otroTipoSol));
        assertFalse(solicitud.tieneMismoTipoContenido(null));
    }


    // ---------- equals / hashCode / toString ----------

    @Test
    void equalsCompararSoloPorTipoContenido() {
        SolicitudConsumo mismoTipo = new SolicitudConsumo(99, otroEstado(), new Date(0),
                TipoContenido.SIN_ASIGNAR);
        SolicitudConsumo otroTipoSol = new SolicitudConsumo(1, EstadoSolicitud.PENDIENTE, fecha, otroTipo());

        assertEquals(solicitud, solicitud);
        assertEquals(solicitud, mismoTipo);
        assertNotEquals(solicitud, otroTipoSol);
        assertNotEquals(solicitud, null);
        assertNotEquals(solicitud, "no soy una solicitud");
    }

    @Test
    void solicitudesigualesTienenElMismoHashCode() {
        SolicitudConsumo mismoTipo = new SolicitudConsumo(99, otroEstado(), new Date(0),
                TipoContenido.SIN_ASIGNAR);
        assertEquals(solicitud.hashCode(), mismoTipo.hashCode());
    }

    @Test
    void toStringContieneLosDatosPrincipales() {
        solicitud.setTituloSolicitado("Harry Potter");
        String texto = solicitud.toString();

        assertTrue(texto.contains("ID: 1"));
        assertTrue(texto.contains("Harry Potter"));
        assertTrue(texto.contains(String.valueOf(EstadoSolicitud.PENDIENTE)));
        assertTrue(texto.contains(String.valueOf(TipoContenido.SIN_ASIGNAR)));
    }
}