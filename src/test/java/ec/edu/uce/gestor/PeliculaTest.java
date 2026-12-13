package ec.edu.uce.gestor;

import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.Pelicula;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PeliculaTest {
    //Objeto de prueba
    private Pelicula pelicula;
    private Date fechaContenido;

    //Preparar el objeto de prueba
    @BeforeEach
    public void setUp(){
        fechaContenido = new Date();
        pelicula = new Pelicula(1, "StarWars", "George Lucas", "Ciencia Ficcion", fechaContenido, 120,"+18");

    }

    @Test
    public void peliculaPorDefecto() {
        Pelicula pelicula = new Pelicula();

        // Valores por defecto del padre
        assertEquals(0, pelicula.getIdContenido());
        assertEquals("sin titulo", pelicula.getTitulo());
        assertEquals("sin autor",pelicula.getAutor());
        assertEquals("sin genero",pelicula.getGenero());
        assertEquals(null,pelicula.getFechaPublicacion());

        // Valores por defecto del hijo
        assertEquals(0, pelicula.getDuracion());
        assertEquals("sin clasificacion", pelicula.getClasificacion());
    }

    @Test
    public void peliculaValida(){

        assertEquals(1, pelicula.getIdContenido());
        assertEquals("StarWars", pelicula.getTitulo());
        assertEquals("George Lucas", pelicula.getAutor());
        assertEquals("Ciencia Ficcion", pelicula.getGenero());
        assertEquals(fechaContenido, pelicula.getFechaPublicacion());

        assertEquals(120, pelicula.getDuracion());
        assertEquals("+18",pelicula.getClasificacion());
    }

    @Test
    public void testCrearPelicula() {
        assertNotNull(pelicula);
    }

    @Test
    public void testGetDuracion() {
        assertEquals(120, pelicula.getDuracion());
    }

    @Test
    public void testGetClasificacion() {
        assertEquals("+18", pelicula.getClasificacion());
    }

    @Test
    public void testSetDuracion() {
        assertTrue(pelicula.setDuracion(130));
        assertEquals(130, pelicula.getDuracion());

        // Comprobación de rechazo (0 o negativo)
        assertFalse(pelicula.setDuracion(0));
        assertFalse(pelicula.setDuracion(-120));
    }

    @Test
    public void testSetClasificacion() {
        assertTrue(pelicula.setClasificacion("+15"));
        assertEquals("+15", pelicula.getClasificacion());

        // Comprobación de rechazo (vacio)
        assertFalse(pelicula.setClasificacion(""));
    }



    // --- Nuevos tests: Polimorfismo, instanceof, Sobrecarga, equals y hashCode ---

    @Test
    public void testPolimorfismoYInstanceof() {
        Contenido contPolimorfico = pelicula;

        assertEquals(120, contPolimorfico.calcularTiempoConsumo());
        assertTrue(contPolimorfico instanceof Pelicula);

        if (contPolimorfico instanceof Pelicula p) {
            assertEquals("+18", p.getClasificacion());
        }
    }

    @Test
    public void testSobrecargaCalcularTiempoConsumo() {
        assertEquals(120, pelicula.calcularTiempoConsumo());
        assertEquals(240, pelicula.calcularTiempoConsumo(2));
        assertEquals(0, pelicula.calcularTiempoConsumo(0));
        assertEquals(0, pelicula.calcularTiempoConsumo(-1));
    }

    @Test
    public void testEqualsYHashCode() {
        Pelicula mismaPelicula = new Pelicula(1, "StarWars", "George Lucas", "Ciencia Ficcion", new Date(), 150, "+18");
        Pelicula distintaPelicula = new Pelicula(20, "StarWars", "Richard Marquand", "Ciencia Ficcion", fechaContenido, 120, "PG-13");

        assertEquals(pelicula, pelicula);
        assertEquals(pelicula, mismaPelicula);
        assertEquals(pelicula.hashCode(), mismaPelicula.hashCode());
        assertNotEquals(pelicula, distintaPelicula);
        assertFalse(pelicula.equals(null));
    }
}