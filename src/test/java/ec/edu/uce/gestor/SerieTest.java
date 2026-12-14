package ec.edu.uce.gestor;

import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.Serie;
import ec.edu.uce.gestor.dominio.Usuario;
import ec.edu.uce.gestor.dominio.Valoracion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class SerieTest {

    private Serie serie;
    private Date fecha;

    @BeforeEach
    void setUp() {
        fecha = new Date();
        serie = new Serie(1, "Dark", "Baran bo Odar", "Ciencia ficcion", fecha, 3, 26);
    }

    // CONSTRUCTORES

    @Test
    void constructorPorDefectoUsaValoresPorDefecto() {
        Serie s = new Serie();
        assertEquals(0, s.getIdContenido());
        assertEquals("sin titulo", s.getTitulo());
        assertEquals("sin autor", s.getAutor());
        assertEquals("sin genero", s.getGenero());
        assertNull(s.getFechaPublicacion());
        assertEquals(0, s.getNumeroTemporadas());
        assertEquals(0, s.getNumeroEpisodios());
    }

    @Test
    void constructorConParametrosAsignaTodosLosDatos() {
        assertEquals(1, serie.getIdContenido());
        assertEquals("Dark", serie.getTitulo());
        assertEquals("Baran bo Odar", serie.getAutor());
        assertEquals("Ciencia ficcion", serie.getGenero());
        assertEquals(fecha, serie.getFechaPublicacion());
        assertEquals(3, serie.getNumeroTemporadas());
        assertEquals(26, serie.getNumeroEpisodios());
    }

    @Test
    void laSerieNaceSinOpinionesNiValoraciones() {
        assertEquals(0, serie.getCantidadOpiniones());
        assertEquals(0, serie.getCantidadValoraciones());
    }

    // SETTERS

    @Test
    void setNumeroTemporadasPositivoSeAsigna() {
        assertTrue(serie.setNumeroTemporadas(5));
        assertEquals(5, serie.getNumeroTemporadas());
    }

    @Test
    void setNumeroTemporadasCeroONegativoNoCambiaElValor() {
        assertFalse(serie.setNumeroTemporadas(0));
        assertFalse(serie.setNumeroTemporadas(-2));
        assertEquals(3, serie.getNumeroTemporadas());
    }

    @Test
    void setNumeroEpisodiosPositivoSeAsigna() {
        assertTrue(serie.setNumeroEpisodios(10));
        assertEquals(10, serie.getNumeroEpisodios());
    }

    @Test
    void setNumeroEpisodiosCeroONegativoNoCambiaElValor() {
        assertFalse(serie.setNumeroEpisodios(0));
        assertFalse(serie.setNumeroEpisodios(-1));
        assertEquals(26, serie.getNumeroEpisodios());
    }

    // calcularTiempoConsumo (sobreescritura y sobrecarga)

    @Test
    void calcularTiempoConsumoUsa45MinutosPorEpisodio() {
        assertEquals(26 * 45, serie.calcularTiempoConsumo());
    }

    @Test
    void calcularTiempoConsumoConMinutosPorEpisodio() {
        assertEquals(26 * 60, serie.calcularTiempoConsumo(60));
    }

    @Test
    void calcularTiempoConsumoConMinutosInvalidosDevuelveCero() {
        assertEquals(0, serie.calcularTiempoConsumo(0));
        assertEquals(0, serie.calcularTiempoConsumo(-10));
    }

    @Test
    void calcularTiempoConsumoSinEpisodiosDevuelveCero() {
        assertEquals(0, new Serie().calcularTiempoConsumo());
    }

    @Test
    void polimorfismoLaReferenciaContenidoUsaElCalculoDeSerie() {
        Contenido c = serie;
        assertEquals(26 * 45, c.calcularTiempoConsumo());
    }

    // tieneMasTemporadasQue

    @Test
    void tieneMasTemporadasQueCompararTemporadas() {
        Serie menos = new Serie(2, "Otra", "Autor", "Genero", fecha, 1, 8);
        Serie igual = new Serie(3, "Otra2", "Autor", "Genero", fecha, 3, 8);
        Serie mas = new Serie(4, "Otra3", "Autor", "Genero", fecha, 7, 8);

        assertTrue(serie.tieneMasTemporadasQue(menos));
        assertFalse(serie.tieneMasTemporadasQue(igual));
        assertFalse(serie.tieneMasTemporadasQue(mas));
    }

    @Test
    void tieneMasTemporadasQueConNullDevuelveFalse() {
        assertFalse(serie.tieneMasTemporadasQue(null));
    }

    // equals / hashCode / toString

    @Test
    void equalsCompararPorTituloYAutor() {
        Serie mismosDatos = new Serie(99, "Dark", "Baran bo Odar", "Otro genero", null, 1, 1);
        Serie otroTitulo = new Serie(1, "Otra", "Baran bo Odar", "Ciencia ficcion", fecha, 3, 26);
        Serie otroAutor = new Serie(1, "Dark", "Otro autor", "Ciencia ficcion", fecha, 3, 26);

        assertEquals(serie, serie);
        assertEquals(serie, mismosDatos);
        assertNotEquals(serie, otroTitulo);
        assertNotEquals(serie, otroAutor);
        assertNotEquals(serie, null);
        assertNotEquals(serie, "no soy una serie");
    }

    @Test
    void seriesigualesTienenElMismoHashCode() {
        Serie mismosDatos = new Serie(99, "Dark", "Baran bo Odar", "Otro genero", null, 1, 1);
        assertEquals(serie.hashCode(), mismosDatos.hashCode());
    }

    @Test
    void toStringContieneLosDatosDeContenidoYDeSerie() {
        String texto = serie.toString();
        assertTrue(texto.contains("Dark"));
        assertTrue(texto.contains("Baran bo Odar"));
        assertTrue(texto.contains("Temporadas: 3"));
        assertTrue(texto.contains("Episodios: 26"));
    }

    // MÉTODOS HEREDADOS DE CONTENIDO

    @Test
    void heredaElCalculoDelPromedioDeValoraciones() {
        Usuario u1 = new Usuario("Ana", 1);
        Usuario u2 = new Usuario("Luis", 2);

        assertEquals(0.0, serie.calcularPromedioValoraciones());
        assertTrue(serie.agregarValoracion(new Valoracion(1, 4, "13/12/2026", u1, serie)));
        assertTrue(serie.agregarValoracion(new Valoracion(2, 2, "13/12/2026", u2, serie)));
        assertEquals(3.0, serie.calcularPromedioValoraciones());
    }
}