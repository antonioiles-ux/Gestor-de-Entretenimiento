package ec.edu.uce.gestor;

import ec.edu.uce.gestor.Enum.ClasificacionEdad;
import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.Pelicula;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PeliculaTest {

    private Pelicula pelicula;

    @BeforeEach
    public void setUp() {

        pelicula = new Pelicula(1, "Avatar", "Cameron", "Accion", null, 180, ClasificacionEdad.ADOLESCENTES);
    }

    @Test
    public void peliculaDatosValidos() {

        Pelicula pelicula = new Pelicula(10, "Titanic", "Cameron", "Drama", null, 195, ClasificacionEdad.ADOLESCENTES);
        assertEquals(10, pelicula.getIdContenido());
        assertEquals(195, pelicula.getDuracion());
        assertEquals(ClasificacionEdad.ADOLESCENTES, pelicula.getClasificacion());
    }

    @Test
    public void peliculaDefecto() {

        Pelicula pelicula = new Pelicula();
        assertEquals(0, pelicula.getIdContenido());
        assertEquals(0, pelicula.getDuracion());
        assertEquals(ClasificacionEdad.SIN_CLASIFICACION, pelicula.getClasificacion());
    }

    @Test
    public void testGetDuracion() {

        assertEquals(180, pelicula.getDuracion());
    }

    @Test
    public void testGetClasificacion() {

        assertEquals(ClasificacionEdad.ADOLESCENTES, pelicula.getClasificacion());
    }

    @Test
    public void duracionValida() {

        assertTrue(pelicula.setDuracion(200));
        assertEquals(200, pelicula.getDuracion());
    }

    @Test
    public void duracionInvalida() {

        int valorAnterior = pelicula.getDuracion();
        assertFalse(pelicula.setDuracion(0));
        assertFalse(pelicula.setDuracion(-10));
        assertEquals(valorAnterior, pelicula.getDuracion());
    }

    @Test
    public void clasificacionValida() {

        assertTrue(pelicula.setClasificacion(ClasificacionEdad.ADULTOS));
        assertEquals(ClasificacionEdad.ADULTOS, pelicula.getClasificacion());
    }

    @Test
    public void clasificacionInvalida() {

        ClasificacionEdad anterior = pelicula.getClasificacion();
        assertFalse(pelicula.setClasificacion(null));
        assertEquals(anterior, pelicula.getClasificacion());
    }

    @Test
    public void testCalcularTiempoConsumo() {

        assertEquals(180, pelicula.calcularTiempoConsumo());
    }

    @Test
    public void testCalcularTiempoConsumoSobrecargado() {

        assertEquals(540, pelicula.calcularTiempoConsumo(3));
    }

    @Test
    public void testCalcularTiempoConsumoSobrecargadoInvalido() {

        assertEquals(0, pelicula.calcularTiempoConsumo(0));
        assertEquals(0, pelicula.calcularTiempoConsumo(-1));
    }

    @Test
    public void testTieneMismaClasificacion() {

        Pelicula pelicula2 = new Pelicula(2, "Batman", "Nolan", "Accion", null, 150, ClasificacionEdad.ADOLESCENTES);
        assertTrue(pelicula.tieneMismaClasificacion(pelicula2));
    }

    @Test
    public void testNoTieneMismaClasificacion() {

        Pelicula pelicula2 = new Pelicula(2, "Batman", "Nolan", "Accion", null, 150, ClasificacionEdad.ADULTOS);
        assertFalse(pelicula.tieneMismaClasificacion(pelicula2));
    }

    @Test
    public void testEqualsYHashCode() {

        Pelicula mismaPelicula = new Pelicula(99, "Avatar", "Cameron", "Ciencia Ficcion", null, 200, ClasificacionEdad.ADULTOS);
        Pelicula distintaPelicula = new Pelicula(2, "Titanic", "Cameron", "Drama", null, 195, ClasificacionEdad.ADULTOS);

        assertEquals(pelicula, mismaPelicula);
        assertEquals(pelicula.hashCode(), mismaPelicula.hashCode());
        assertNotEquals(pelicula, distintaPelicula);
    }

    @Test
    public void testToString() {

        assertNotNull(pelicula.toString());
        assertTrue(pelicula.toString().contains("Duracion"));
    }
}