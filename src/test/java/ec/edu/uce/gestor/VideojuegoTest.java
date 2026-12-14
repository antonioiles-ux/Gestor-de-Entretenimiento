package ec.edu.uce.gestor;

import ec.edu.uce.gestor.Enum.ClasificacionEdad;
import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.Usuario;
import ec.edu.uce.gestor.dominio.Valoracion;
import ec.edu.uce.gestor.dominio.Videojuego;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class VideojuegoTest {

    private Videojuego juego;
    private Date fecha;

    @BeforeEach
    void setUp() {
        fecha = new Date();
        juego = new Videojuego(1, "Zelda", "Nintendo", "Aventura", fecha, "Switch",
                ClasificacionEdad.SIN_CLASIFICACION);
    }

    /** Devuelve una clasificación distinta de SIN_CLASIFICACION (sin depender de los nombres de tu enum). */
    private ClasificacionEdad otraClasificacion() {
        for (ClasificacionEdad c : ClasificacionEdad.values()) {
            if (c != ClasificacionEdad.SIN_CLASIFICACION) {
                return c;
            }
        }
        throw new IllegalStateException("ClasificacionEdad necesita al menos un valor distinto de SIN_CLASIFICACION");
    }

    // CONSTRUCTORES

    @Test
    void constructorPorDefectoUsaValoresPorDefecto() {
        Videojuego v = new Videojuego();
        assertEquals(0, v.getIdContenido());
        assertEquals("sin titulo", v.getTitulo());
        assertEquals("sin autor", v.getAutor());
        assertEquals("sin genero", v.getGenero());
        assertNull(v.getFechaPublicacion());
        assertEquals("Sin plataforma", v.getPlataforma());
        assertEquals(ClasificacionEdad.SIN_CLASIFICACION, v.getClasificacionEdad());
    }

    @Test
    void constructorConParametrosAsignaTodosLosDatos() {
        ClasificacionEdad clasificacion = otraClasificacion();
        Videojuego v = new Videojuego(2, "Halo", "Bungie", "Accion", fecha, "Xbox", clasificacion);

        assertEquals(2, v.getIdContenido());
        assertEquals("Halo", v.getTitulo());
        assertEquals("Bungie", v.getAutor());
        assertEquals("Accion", v.getGenero());
        assertEquals(fecha, v.getFechaPublicacion());
        assertEquals("Xbox", v.getPlataforma());
        assertEquals(clasificacion, v.getClasificacionEdad());
    }

    @Test
    void constructorConClasificacionNullUsaSinClasificacion() {
        Videojuego v = new Videojuego(3, "Halo", "Bungie", "Accion", fecha, "Xbox", null);
        assertEquals(ClasificacionEdad.SIN_CLASIFICACION, v.getClasificacionEdad());
    }

    @Test
    void elVideojuegoNaceSinOpinionesNiValoraciones() {
        assertEquals(0, juego.getCantidadOpiniones());
        assertEquals(0, juego.getCantidadValoraciones());
    }

    // SETTERS

    @Test
    void setClasificacionEdadValidaSeAsigna() {
        ClasificacionEdad nueva = otraClasificacion();
        assertTrue(juego.setClasificacionEdad(nueva));
        assertEquals(nueva, juego.getClasificacionEdad());
    }

    @Test
    void setClasificacionEdadNullNoCambiaElValor() {
        assertFalse(juego.setClasificacionEdad(null));
        assertEquals(ClasificacionEdad.SIN_CLASIFICACION, juego.getClasificacionEdad());
    }

    @Test
    void setPlataformaValidaSeAsigna() {
        assertTrue(juego.setPlataforma("PlayStation"));
        assertEquals("PlayStation", juego.getPlataforma());
    }

    @Test
    void setPlataformaConEspaciosAlBordeSeRecorta() {
        assertTrue(juego.setPlataforma("  Xbox  "));
        assertEquals("Xbox", juego.getPlataforma());
    }

    @Test
    void setPlataformaInvalidaNoCambiaElValor() {
        assertFalse(juego.setPlataforma("###"));
        assertEquals("Switch", juego.getPlataforma());
    }

    // calcularTiempoConsumo (sobreescritura y sobrecarga)

    @Test
    void calcularTiempoConsumoDevuelve600Minutos() {
        assertEquals(600, juego.calcularTiempoConsumo());
    }

    @Test
    void calcularTiempoConsumoConHorasJugadasLasConvierteAMinutos() {
        assertEquals(120, juego.calcularTiempoConsumo(2));
        assertEquals(60, juego.calcularTiempoConsumo(1));
    }

    @Test
    void calcularTiempoConsumoConHorasInvalidasDevuelveCero() {
        assertEquals(0, juego.calcularTiempoConsumo(0));
        assertEquals(0, juego.calcularTiempoConsumo(-5));
    }

    @Test
    void polimorfismoLaReferenciaContenidoUsaElCalculoDeVideojuego() {
        Contenido c = juego;
        assertEquals(600, c.calcularTiempoConsumo());
    }

    // esCompatibleCon

    @Test
    void esCompatibleConMismaPlataformaSinDistinguirMayusculas() {
        Videojuego mismo = new Videojuego(2, "Otro", "Autor", "Genero", fecha, "SWITCH", null);
        Videojuego distinto = new Videojuego(3, "Otro2", "Autor", "Genero", fecha, "Xbox", null);

        assertTrue(juego.esCompatibleCon(mismo));
        assertFalse(juego.esCompatibleCon(distinto));
    }

    @Test
    void esCompatibleConNullDevuelveFalse() {
        assertFalse(juego.esCompatibleCon(null));
    }

    @Test
    void esCompatibleConPlataformaNullDevuelveFalse() {
        Videojuego sinPlataforma = new Videojuego(4, "Otro", "Autor", "Genero", fecha, null, null);
        assertFalse(sinPlataforma.esCompatibleCon(juego));
    }

    // equals / hashCode / toString

    @Test
    void equalsCompararPorTituloYAutor() {
        Videojuego mismosDatos = new Videojuego(99, "Zelda", "Nintendo", "Otro genero", null, "Xbox", null);
        Videojuego otroTitulo = new Videojuego(1, "Mario", "Nintendo", "Aventura", fecha, "Switch", null);
        Videojuego otroAutor = new Videojuego(1, "Zelda", "Otro", "Aventura", fecha, "Switch", null);

        assertEquals(juego, juego);
        assertEquals(juego, mismosDatos);
        assertNotEquals(juego, otroTitulo);
        assertNotEquals(juego, otroAutor);
        assertNotEquals(juego, null);
        assertNotEquals(juego, "no soy un videojuego");
    }

    @Test
    void videojuegosigualesTienenElMismoHashCode() {
        Videojuego mismosDatos = new Videojuego(99, "Zelda", "Nintendo", "Otro genero", null, "Xbox", null);
        assertEquals(juego.hashCode(), mismosDatos.hashCode());
    }

    @Test
    void toStringContieneLosDatosDeContenidoYDeVideojuego() {
        String texto = juego.toString();
        assertTrue(texto.contains("Zelda"));
        assertTrue(texto.contains("Nintendo"));
        assertTrue(texto.contains("Plataforma: Switch"));
        assertTrue(texto.contains(String.valueOf(ClasificacionEdad.SIN_CLASIFICACION)));
    }

    // MÉTODOS HEREDADOS DE CONTENIDO

    @Test
    void heredaElCalculoDelPromedioDeValoraciones() {
        Usuario u1 = new Usuario("Ana", 1);
        Usuario u2 = new Usuario("Luis", 2);

        assertEquals(0.0, juego.calcularPromedioValoraciones());
        assertTrue(juego.agregarValoracion(new Valoracion(1, 5, "13/12/2026", u1, juego)));
        assertTrue(juego.agregarValoracion(new Valoracion(2, 3, "13/12/2026", u2, juego)));
        assertEquals(4.0, juego.calcularPromedioValoraciones());
    }
}