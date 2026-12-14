package ec.edu.uce.gestor;
import ec.edu.uce.gestor.Enum.EstadoSolicitud;
import ec.edu.uce.gestor.Enum.TipoContenido;
import ec.edu.uce.gestor.dominio.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;

public class ValoracionTest {

    private Valoracion valoracion;

    @BeforeEach
    void setUp() {
        valoracion = new Valoracion(1, 4, "13/12/2026");
    }

    /** Contenido es abstracta: se crea una subclase mínima solo para las pruebas. */
    private Contenido contenidoDePrueba() {
        return new Contenido(1, "Titulo", "Autor", "Genero", null) {
            @Override
            public int calcularTiempoConsumo() {
                return 0;
            }
        };
    }

    // CONSTRUCTORES

    @Test
    void constructorPorDefectoUsaValoresPorDefecto() {
        Valoracion v = new Valoracion();
        assertEquals(0, v.getIdValoracion());
        assertEquals(1, v.getCalificacion());
        assertEquals("sin fecha", v.getFechaValoracion());
        assertNull(v.getUsuario());
        assertNull(v.getContenido());
        assertNull(v.getSolicitudConsumo());
    }

    @Test
    void constructorBasicoAsignaDatosSinAsociaciones() {
        assertEquals(1, valoracion.getIdValoracion());
        assertEquals(4, valoracion.getCalificacion());
        assertEquals("13/12/2026", valoracion.getFechaValoracion());
        assertNull(valoracion.getUsuario());
        assertNull(valoracion.getContenido());
    }

    @Test
    void constructorCompletoAsociaUsuarioYContenido() {
        Usuario usuario = new Usuario("Jose", 1);
        Contenido contenido = contenidoDePrueba();
        Valoracion v = new Valoracion(2, 5, "13/12/2026", usuario, contenido);

        assertSame(usuario, v.getUsuario());
        assertSame(contenido, v.getContenido());
    }

    // SETTERS

    @Test
    void setCalificacionEnLosLimitesValidosSeAsigna() {
        assertTrue(valoracion.setCalificacion(1));
        assertEquals(1, valoracion.getCalificacion());
        assertTrue(valoracion.setCalificacion(5));
        assertEquals(5, valoracion.getCalificacion());
    }

    @Test
    void setCalificacionFueraDeRangoNoCambiaElValor() {
        assertFalse(valoracion.setCalificacion(0));
        assertFalse(valoracion.setCalificacion(6));
        assertFalse(valoracion.setCalificacion(-3));
        assertEquals(4, valoracion.getCalificacion());
    }

    @Test
    void setUsuarioContenidoYSolicitudAsignanLasReferencias() {
        Usuario usuario = new Usuario("Jose", 1);
        Contenido contenido = contenidoDePrueba();
        SolicitudConsumo solicitud =
                new SolicitudConsumo(1, EstadoSolicitud.PENDIENTE, new Date(), TipoContenido.SIN_ASIGNAR);

        valoracion.setUsuario(usuario);
        valoracion.setContenido(contenido);
        valoracion.setSolicitudConsumo(solicitud);

        assertSame(usuario, valoracion.getUsuario());
        assertSame(contenido, valoracion.getContenido());
        assertSame(solicitud, valoracion.getSolicitudConsumo());
    }

    // esMejorQue

    @Test
    void esMejorQueCompararCalificaciones() {
        Valoracion menor = new Valoracion(2, 2, "13/12/2026");
        Valoracion igual = new Valoracion(3, 4, "13/12/2026");
        Valoracion mayor = new Valoracion(4, 5, "13/12/2026");

        assertTrue(valoracion.esMejorQue(menor));
        assertFalse(valoracion.esMejorQue(igual));
        assertFalse(valoracion.esMejorQue(mayor));
    }

    @Test
    void esMejorQueConNullDevuelveFalse() {
        assertFalse(valoracion.esMejorQue(null));
    }

    // equals / hashCode / toString

    @Test
    void equalsCompararSoloPorId() {
        Valoracion mismoId = new Valoracion(1, 2, "otra fecha");
        Valoracion otroId = new Valoracion(2, 4, "13/12/2026");

        assertEquals(valoracion, valoracion);
        assertEquals(valoracion, mismoId);
        assertNotEquals(valoracion, otroId);
        assertNotEquals(valoracion, null);
        assertNotEquals(valoracion, "no soy una valoracion");
    }

    @Test
    void valoracionesIgualesDebenTenerElMismoHashCode() {
        // Este test FALLA con tu código actual: equals usa solo el id,
        // pero hashCode usa id + calificacion. Ver nota de corrección.
        Valoracion mismoId = new Valoracion(1, 2, "otra fecha");
        assertEquals(valoracion.hashCode(), mismoId.hashCode());
    }

    @Test
    void toStringContieneLosDatosPrincipales() {
        String texto = valoracion.toString();
        assertTrue(texto.contains("Id valoracion: 1"));
        assertTrue(texto.contains("Calificacion: 4"));
        assertTrue(texto.contains("13/12/2026"));
    }
}