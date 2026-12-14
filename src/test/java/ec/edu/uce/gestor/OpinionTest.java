package ec.edu.uce.gestor;

import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.Opinion;
import ec.edu.uce.gestor.dominio.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OpinionTest {

    private Opinion opinion;

    @BeforeEach
    void setUp() {
        opinion = new Opinion(1, "Muy buen contenido", "13/12/2026", Opinion.SIN_FECHA_EDICION);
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
        Opinion o = new Opinion();
        assertEquals(0, o.getIdOpinion());
        assertEquals("sin comentario", o.getComentario());
        assertEquals("sin fecha de registro", o.getFechaRegistroOp());
        assertEquals(Opinion.SIN_FECHA_EDICION, o.getFechaEdicion());
        assertNull(o.getUsuario());
        assertNull(o.getContenido());
    }

    @Test
    void constructorBasicoNoAsociaUsuarioNiContenido() {
        assertEquals(1, opinion.getIdOpinion());
        assertEquals("Muy buen contenido", opinion.getComentario());
        assertEquals("13/12/2026", opinion.getFechaRegistroOp());
        assertEquals(Opinion.SIN_FECHA_EDICION, opinion.getFechaEdicion());
        assertNull(opinion.getUsuario());
        assertNull(opinion.getContenido());
    }

    @Test
    void constructorCompletoAsociaUsuarioYContenido() {
        Usuario usuario = new Usuario("Jose", 1);
        Contenido contenido = contenidoDePrueba();
        Opinion o = new Opinion(2, "Comentario", "13/12/2026", Opinion.SIN_FECHA_EDICION, usuario, contenido);

        assertSame(usuario, o.getUsuario());
        assertSame(contenido, o.getContenido());
    }

    // SETTERS

    @Test
    void setComentarioValidoSeAsigna() {
        assertTrue(opinion.setComentario("Otro comentario"));
        assertEquals("Otro comentario", opinion.getComentario());
    }

    @Test
    void setComentarioNullNoCambiaElValor() {
        assertFalse(opinion.setComentario(null));
        assertEquals("Muy buen contenido", opinion.getComentario());
    }

    @Test
    void setComentarioVacioOSoloEspaciosNoCambiaElValor() {
        assertFalse(opinion.setComentario(""));
        assertFalse(opinion.setComentario("   "));
        assertEquals("Muy buen contenido", opinion.getComentario());
    }

    @Test
    void setFechaEdicionValidaSeAsigna() {
        assertTrue(opinion.setFechaEdicion("14/12/2026"));
        assertEquals("14/12/2026", opinion.getFechaEdicion());
    }

    @Test
    void setFechaEdicionInvalidaNoCambiaElValor() {
        assertFalse(opinion.setFechaEdicion("esto no es una fecha"));
        assertEquals(Opinion.SIN_FECHA_EDICION, opinion.getFechaEdicion());
    }

    @Test
    void setUsuarioYSetContenidoAsignanLasReferencias() {
        Usuario usuario = new Usuario("Jose", 1);
        Contenido contenido = contenidoDePrueba();

        opinion.setUsuario(usuario);
        opinion.setContenido(contenido);

        assertSame(usuario, opinion.getUsuario());
        assertSame(contenido, opinion.getContenido());
    }

    // copiarDesde

    @Test
    void copiarDesdeCopiaElComentario() {
        Opinion otra = new Opinion(2, "Comentario copiado", "13/12/2026", Opinion.SIN_FECHA_EDICION);
        assertTrue(opinion.copiarDesde(otra));
        assertEquals("Comentario copiado", opinion.getComentario());
        assertEquals(1, opinion.getIdOpinion()); // el id no cambia
    }

    @Test
    void copiarDesdeNullDevuelveFalse() {
        assertFalse(opinion.copiarDesde(null));
        assertEquals("Muy buen contenido", opinion.getComentario());
    }

    @Test
    void copiarDesdeConComentarioInvalidoDevuelveFalse() {
        Opinion vacia = new Opinion(2, "", "13/12/2026", Opinion.SIN_FECHA_EDICION);
        assertFalse(opinion.copiarDesde(vacia));
        assertEquals("Muy buen contenido", opinion.getComentario());
    }

    // equals / hashCode / toString

    @Test
    void equalsCompararPorIdYComentario() {
        Opinion igual = new Opinion(1, "Muy buen contenido", "otra fecha", "otra edicion");
        Opinion otroId = new Opinion(2, "Muy buen contenido", "13/12/2026", Opinion.SIN_FECHA_EDICION);
        Opinion otroComentario = new Opinion(1, "Distinto", "13/12/2026", Opinion.SIN_FECHA_EDICION);

        assertEquals(opinion, opinion);
        assertEquals(opinion, igual);
        assertNotEquals(opinion, otroId);
        assertNotEquals(opinion, otroComentario);
        assertNotEquals(opinion, null);
        assertNotEquals(opinion, "no soy una opinion");
    }

    @Test
    void opinionesigualesTienenElMismoHashCode() {
        Opinion igual = new Opinion(1, "Muy buen contenido", "otra fecha", "otra edicion");
        assertEquals(opinion.hashCode(), igual.hashCode());
    }

    @Test
    void toStringContieneLosDatosPrincipales() {
        String texto = opinion.toString();
        assertTrue(texto.contains("ID OPINION:1"));
        assertTrue(texto.contains("Muy buen contenido"));
        assertTrue(texto.contains("13/12/2026"));
        assertTrue(texto.contains(Opinion.SIN_FECHA_EDICION));
    }
}