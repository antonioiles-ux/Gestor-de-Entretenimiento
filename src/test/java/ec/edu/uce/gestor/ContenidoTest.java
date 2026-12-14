package ec.edu.uce.gestor;

import ec.edu.uce.gestor.dominio.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ContenidoTest {

    private Contenido contenido;

    @BeforeEach
    public void setUp() {
        contenido = new Libro(1, "Harry Potter", "Rowling", "Fantasia", null, 200, "Descripcion");
    }

    @Test
    public void testGetIdContenido() {
        assertEquals(1, contenido.getIdContenido());
    }

    @Test
    public void testGetTitulo() {
        assertEquals("Harry Potter", contenido.getTitulo());
    }

    @Test
    public void testGetAutor() {
        assertEquals("Rowling", contenido.getAutor());
    }

    @Test
    public void tituloValido() {
        assertTrue(contenido.setTitulo("Avatar"));
        assertEquals("Avatar", contenido.getTitulo());
    }

    @Test
    public void tituloInvalido() {

        String tituloAnterior = contenido.getTitulo();
        assertFalse(contenido.setTitulo("12345"));
        assertEquals(tituloAnterior, contenido.getTitulo());
    }

    @Test
    public void autorValido() {
        assertTrue(contenido.setAutor("Cameron"));
        assertEquals("Cameron", contenido.getAutor());
    }

    @Test
    public void agregarOpinionValida() {

        Usuario usuario = new Usuario("Antonio", 1);
        Opinion opinion = new Opinion(1, "Excelente", "01/01/2025", "01/01/2025", usuario, contenido);

        assertTrue(contenido.agregarOpinion(opinion));
        assertEquals(1, contenido.getCantidadOpiniones());
    }

    @Test
    public void agregarOpinionDuplicada() {

        Usuario usuario = new Usuario("Antonio", 1);
        Opinion opinion1 = new Opinion(1, "Excelente", "01/01/2025", "01/01/2025", usuario, contenido);
        Opinion opinion2 = new Opinion(2, "Excelente", "02/01/2025", "02/01/2025", usuario, contenido);

        assertTrue(contenido.agregarOpinion(opinion1));
        assertFalse(contenido.agregarOpinion(opinion2));
    }

    @Test
    public void eliminarOpinionValida() {

        Usuario usuario = new Usuario("Antonio", 1);
        Opinion opinion = new Opinion(1, "Excelente", "01/01/2025", "01/01/2025", usuario, contenido);

        contenido.agregarOpinion(opinion);
        assertNotNull(contenido.eliminarOpinion(0));
        assertEquals(0, contenido.getCantidadOpiniones());
    }

    @Test
    public void agregarValoracionValida() {

        Usuario usuario = new Usuario("Antonio", 1);
        Valoracion valoracion = new Valoracion(1, 5, "01/01/2025", usuario, contenido);

        assertTrue(contenido.agregarValoracion(valoracion));
        assertEquals(1, contenido.getCantidadValoraciones());
    }

    @Test
    public void eliminarValoracionValida() {

        Usuario usuario = new Usuario("Antonio", 1);
        Valoracion valoracion = new Valoracion(1, 5, "01/01/2025", usuario, contenido);
        contenido.agregarValoracion(valoracion);

        assertNotNull(contenido.eliminarValoracion(0));
        assertEquals(0, contenido.getCantidadValoraciones());
    }

    @Test
    public void calcularPromedioValoraciones() {

        Usuario u1 = new Usuario("A", 1);
        Usuario u2 = new Usuario("B", 2);

        contenido.agregarValoracion(new Valoracion(1, 5, "01/01/2025", u1, contenido));
        contenido.agregarValoracion(new Valoracion(2, 3, "01/01/2025", u2, contenido));

        assertEquals(4.0, contenido.calcularPromedioValoraciones());
    }

    @Test
    public void testEqualsYHashCode() {

        Contenido mismoContenido = new Libro(99, "Harry Potter", "Rowling", "Drama", null, 300, "Otra descripcion");
        Contenido diferente = new Libro(2, "Avatar", "Cameron", "Accion", null, 100, "Descripcion");

        assertEquals(contenido, mismoContenido);
        assertEquals(contenido.hashCode(), mismoContenido.hashCode());
        assertNotEquals(contenido, diferente);
    }

    @Test
    public void testToString() {
        assertNotNull(contenido.toString());
    }
}