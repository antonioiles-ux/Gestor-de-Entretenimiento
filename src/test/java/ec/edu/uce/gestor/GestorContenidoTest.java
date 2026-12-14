package ec.edu.uce.gestor;

import ec.edu.uce.gestor.Enum.EstadoCuenta;
import ec.edu.uce.gestor.Interface.GestionableContenido;
import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.Cuenta;
import ec.edu.uce.gestor.dominio.GestorContenido;
import ec.edu.uce.gestor.dominio.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class GestorContenidoTest {

    private GestorContenido gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorContenido(1);
    }

    /** Contenido es abstracta: se crea una subclase mínima solo para las pruebas. */
    private Contenido contenido(String titulo, String autor) {
        return new Contenido(1, titulo, autor, "Genero", null) {
            @Override
            public int calcularTiempoConsumo() {
                return 0;
            }
        };
    }

    /** Crea un usuario con cuenta propia (el correo debe ser distinto en cada usuario). */
    private Usuario usuario(String nombre, int id, String correo) {
        return new Usuario(nombre, id, new Cuenta(id, correo, "clave123", new Date()));
    }

    // ---------- CONSTRUCTORES E ID ----------

    @Test
    void constructorPorDefectoTieneIdCeroYSinElementos() {
        GestorContenido g = new GestorContenido();
        assertEquals(0, g.getIdGestor());
        assertEquals(0, g.getCantidadContenidos());
        assertEquals(0, g.getCantidadUsuarios());
    }

    @Test
    void constructorConIdAsignaElId() {
        assertEquals(1, gestor.getIdGestor());
        assertEquals(0, gestor.getCantidadContenidos());
        assertEquals(0, gestor.getCantidadUsuarios());
    }

    @Test
    void setIdGestorPositivoSeAsigna() {
        assertTrue(gestor.setIdGestor(7));
        assertEquals(7, gestor.getIdGestor());
    }

    @Test
    void setIdGestorCeroONegativoNoCambiaElValor() {
        assertFalse(gestor.setIdGestor(0));
        assertFalse(gestor.setIdGestor(-4));
        assertEquals(1, gestor.getIdGestor());
    }

    @Test
    void elGestorImplementaLaInterfazGestionableContenido() {
        assertInstanceOf(GestionableContenido.class, gestor);
    }

    // ---------- MÉTODOS DEL DIAGRAMA (sin parámetros) ----------

    @Test
    void metodosSinParametrosDependenDelIdDelGestor() {
        assertTrue(gestor.suspenderCuenta());
        assertTrue(gestor.reactivarCuenta());
        assertTrue(gestor.eliminarCuenta());
        assertTrue(gestor.eliminarOpinion());

        GestorContenido sinId = new GestorContenido(0);
        assertFalse(sinId.suspenderCuenta());
        assertFalse(sinId.reactivarCuenta());
        assertFalse(sinId.eliminarCuenta());
        assertFalse(sinId.eliminarOpinion());
    }

    // ---------- CONTENIDOS: agregar y existir ----------

    @Test
    void agregarContenidoValidoSeGuarda() {
        Contenido c = contenido("Dune", "Herbert");
        assertTrue(gestor.agregarContenido(c));
        assertEquals(1, gestor.getCantidadContenidos());
        assertSame(c, gestor.consultarContenido(0));
    }

    @Test
    void agregarContenidoNullDevuelveFalse() {
        assertFalse(gestor.agregarContenido(null));
        assertEquals(0, gestor.getCantidadContenidos());
    }

    @Test
    void agregarContenidoDuplicadoPorTituloYAutorSinDistinguirMayusculas() {
        gestor.agregarContenido(contenido("Dune", "Herbert"));
        assertFalse(gestor.agregarContenido(contenido("DUNE", "herbert")));
        assertEquals(1, gestor.getCantidadContenidos());
    }

    @Test
    void existeContenidoDetectaIgualesYNoIguales() {
        gestor.agregarContenido(contenido("Dune", "Herbert"));
        assertTrue(gestor.existeContenido(contenido("Dune", "Herbert")));
        assertFalse(gestor.existeContenido(contenido("Otro", "Autor")));
        assertFalse(gestor.existeContenido(null));
    }

    @Test
    void agregarMasContenidosQueLaCapacidadInicialAgrandaElArreglo() {
        int total = GestorContenido.TAMANIO_INICIAL_ARREGLO + 5;
        for (int i = 0; i < total; i++) {
            assertTrue(gestor.agregarContenido(contenido("Titulo" + i, "Autor" + i)));
        }
        assertEquals(total, gestor.getCantidadContenidos());
        assertNotNull(gestor.consultarContenido(total - 1));
    }

    // ---------- CONTENIDOS: consultar ----------

    @Test
    void consultarContenidoPorIndiceFueraDeRangoDevuelveNull() {
        gestor.agregarContenido(contenido("Dune", "Herbert"));
        assertNull(gestor.consultarContenido(-1));
        assertNull(gestor.consultarContenido(1));
    }

    @Test
    void consultarContenidoPorObjetoDevuelveElAlmacenado() {
        Contenido guardado = contenido("Dune", "Herbert");
        gestor.agregarContenido(guardado);

        assertSame(guardado, gestor.consultarContenido(contenido("Dune", "Herbert")));
        assertNull(gestor.consultarContenido(contenido("Otro", "Autor")));
        assertNull(gestor.consultarContenido((Contenido) null));
    }

    // ---------- CONTENIDOS: editar ----------

    @Test
    void editarContenidoPorIndiceReemplazaElContenido() {
        gestor.agregarContenido(contenido("Dune", "Herbert"));
        Contenido nuevo = contenido("Emma", "Austen");

        assertTrue(gestor.editarContenido(0, nuevo));
        assertSame(nuevo, gestor.consultarContenido(0));
    }

    @Test
    void editarContenidoPorIndiceInvalidoONullDevuelveFalse() {
        gestor.agregarContenido(contenido("Dune", "Herbert"));
        assertFalse(gestor.editarContenido(-1, contenido("Emma", "Austen")));
        assertFalse(gestor.editarContenido(3, contenido("Emma", "Austen")));
        assertFalse(gestor.editarContenido(0, null));
    }

    @Test
    void editarContenidoConUnoQueYaExisteEnOtraPosicionDevuelveFalse() {
        gestor.agregarContenido(contenido("Dune", "Herbert"));
        gestor.agregarContenido(contenido("Emma", "Austen"));

        assertFalse(gestor.editarContenido(0, contenido("Emma", "Austen")));
        assertEquals("Dune", gestor.consultarContenido(0).getTitulo());
    }

    @Test
    void editarContenidoPorObjetoLoBuscaYReemplaza() {
        gestor.agregarContenido(contenido("Dune", "Herbert"));
        Contenido nuevo = contenido("Emma", "Austen");

        assertTrue(gestor.editarContenido(contenido("Dune", "Herbert"), nuevo));
        assertSame(nuevo, gestor.consultarContenido(0));
        assertFalse(gestor.editarContenido(contenido("NoExiste", "Nadie"), contenido("X", "Y")));
        assertFalse(gestor.editarContenido(null, nuevo));
    }

    // ---------- CONTENIDOS: eliminar y listar ----------

    @Test
    void eliminarContenidoPorIndiceLoDevuelveYCompactaElArreglo() {
        Contenido a = contenido("Dune", "Herbert");
        Contenido b = contenido("Emma", "Austen");
        gestor.agregarContenido(a);
        gestor.agregarContenido(b);

        assertSame(a, gestor.eliminarContenido(0));
        assertEquals(1, gestor.getCantidadContenidos());
        assertSame(b, gestor.consultarContenido(0));
    }

    @Test
    void eliminarContenidoPorIndiceInvalidoDevuelveNull() {
        gestor.agregarContenido(contenido("Dune", "Herbert"));
        assertNull(gestor.eliminarContenido(-1));
        assertNull(gestor.eliminarContenido(1));
        assertEquals(1, gestor.getCantidadContenidos());
    }

    @Test
    void eliminarContenidoPorObjeto() {
        gestor.agregarContenido(contenido("Dune", "Herbert"));

        assertTrue(gestor.eliminarContenido(contenido("Dune", "Herbert")));
        assertEquals(0, gestor.getCantidadContenidos());
        assertFalse(gestor.eliminarContenido(contenido("Dune", "Herbert")));
        assertFalse(gestor.eliminarContenido((Contenido) null));
    }

    @Test
    void sePuedeAgregarDespuesDeEliminar() {
        gestor.agregarContenido(contenido("Dune", "Herbert"));
        gestor.eliminarContenido(0);

        assertTrue(gestor.agregarContenido(contenido("Emma", "Austen")));
        assertEquals(1, gestor.getCantidadContenidos());
        assertEquals("Emma", gestor.consultarContenido(0).getTitulo());
    }

    @Test
    void listarContenidosDevuelveUnaCopiaDelTamanioExacto() {
        gestor.agregarContenido(contenido("Dune", "Herbert"));
        gestor.agregarContenido(contenido("Emma", "Austen"));

        Contenido[] lista = gestor.listarContenidos();
        assertEquals(2, lista.length);

        lista[0] = null; // modificar la copia no afecta al gestor
        assertNotNull(gestor.consultarContenido(0));
    }

    @Test
    void listarContenidosSinElementosDevuelveArregloVacio() {
        assertEquals(0, gestor.listarContenidos().length);
    }

    // ---------- USUARIOS: agregar y existir ----------

    @Test
    void agregarUsuarioValidoSeGuarda() {
        Usuario u = usuario("Ana", 1, "ana@uce.edu.ec");
        assertTrue(gestor.agregarUsuario(u));
        assertEquals(1, gestor.getCantidadUsuarios());
        assertSame(u, gestor.consultarUsuario(0));
    }

    @Test
    void agregarUsuarioNullDevuelveFalse() {
        assertFalse(gestor.agregarUsuario((Usuario) null));
        assertEquals(0, gestor.getCantidadUsuarios());
    }

    @Test
    void agregarUsuarioConCorreoDuplicadoDevuelveFalse() {
        gestor.agregarUsuario(usuario("Ana", 1, "ana@uce.edu.ec"));
        assertFalse(gestor.agregarUsuario(usuario("Otra", 2, "ANA@uce.edu.ec")));
        assertEquals(1, gestor.getCantidadUsuarios());
    }

    @Test
    void existeUsuarioDetectaPorCorreoYNoIguales() {
        gestor.agregarUsuario(usuario("Ana", 1, "ana@uce.edu.ec"));
        assertTrue(gestor.existeUsuario(usuario("Otra", 2, "ana@uce.edu.ec")));
        assertFalse(gestor.existeUsuario(usuario("Luis", 3, "luis@uce.edu.ec")));
        assertFalse(gestor.existeUsuario(null));
    }

    @Test
    void agregarUsuarioPorNombreEIdCreaUnUsuarioConCuentaPorDefecto() {
        assertTrue(gestor.agregarUsuario("Ana", 1));
        assertEquals(1, gestor.getCantidadUsuarios());
        assertEquals("Ana", gestor.consultarUsuario(0).getNombreCompleto());
    }

    @Test
    void agregarUsuarioPorNombreEIdUnSegundoSinCorreoSeRechazaPorCorreoDuplicado() {
        // Ambos usuarios quedan con el correo por defecto "Sin correo", por eso el segundo se detecta como duplicado.
        assertTrue(gestor.agregarUsuario("Ana", 1));
        assertFalse(gestor.agregarUsuario("Luis", 2));
        assertEquals(1, gestor.getCantidadUsuarios());
    }

    @Test
    void agregarMasUsuariosQueLaCapacidadInicialAgrandaElArreglo() {
        int total = GestorContenido.TAMANIO_INICIAL_ARREGLO + 5;
        for (int i = 0; i < total; i++) {
            assertTrue(gestor.agregarUsuario(usuario("Usuario", i + 1, "u" + i + "@uce.edu.ec")));
        }
        assertEquals(total, gestor.getCantidadUsuarios());
        assertNotNull(gestor.consultarUsuario(total - 1));
    }

    // ---------- USUARIOS: consultar ----------

    @Test
    void consultarUsuarioPorIndiceFueraDeRangoDevuelveNull() {
        gestor.agregarUsuario(usuario("Ana", 1, "ana@uce.edu.ec"));
        assertNull(gestor.consultarUsuario(-1));
        assertNull(gestor.consultarUsuario(1));
    }

    @Test
    void consultarUsuarioPorObjetoDevuelveElAlmacenado() {
        Usuario guardado = usuario("Ana", 1, "ana@uce.edu.ec");
        gestor.agregarUsuario(guardado);

        assertSame(guardado, gestor.consultarUsuario(usuario("Ana", 99, "ana@uce.edu.ec")));
        assertNull(gestor.consultarUsuario(usuario("Luis", 2, "luis@uce.edu.ec")));
        assertNull(gestor.consultarUsuario((Usuario) null));
    }

    // ---------- USUARIOS: editar ----------

    @Test
    void editarUsuarioPorIndiceReemplazaElUsuario() {
        gestor.agregarUsuario(usuario("Ana", 1, "ana@uce.edu.ec"));
        Usuario nuevo = usuario("Luis", 2, "luis@uce.edu.ec");

        assertTrue(gestor.editarUsuario(0, nuevo));
        assertSame(nuevo, gestor.consultarUsuario(0));
    }

    @Test
    void editarUsuarioPorIndiceInvalidoONullDevuelveFalse() {
        gestor.agregarUsuario(usuario("Ana", 1, "ana@uce.edu.ec"));
        assertFalse(gestor.editarUsuario(-1, usuario("Luis", 2, "luis@uce.edu.ec")));
        assertFalse(gestor.editarUsuario(5, usuario("Luis", 2, "luis@uce.edu.ec")));
        assertFalse(gestor.editarUsuario(0, null));
    }

    @Test
    void editarUsuarioConCorreoDeOtroUsuarioDevuelveFalse() {
        gestor.agregarUsuario(usuario("Ana", 1, "ana@uce.edu.ec"));
        gestor.agregarUsuario(usuario("Luis", 2, "luis@uce.edu.ec"));

        assertFalse(gestor.editarUsuario(0, usuario("Otro", 3, "luis@uce.edu.ec")));
        assertEquals("Ana", gestor.consultarUsuario(0).getNombreCompleto());
    }

    @Test
    void editarUsuarioPorObjetoLoBuscaYReemplaza() {
        gestor.agregarUsuario(usuario("Ana", 1, "ana@uce.edu.ec"));
        Usuario nuevo = usuario("Luis", 2, "luis@uce.edu.ec");

        assertTrue(gestor.editarUsuario(usuario("Ana", 1, "ana@uce.edu.ec"), nuevo));
        assertSame(nuevo, gestor.consultarUsuario(0));
        assertFalse(gestor.editarUsuario(usuario("Nadie", 9, "nadie@uce.edu.ec"), nuevo));
        assertFalse(gestor.editarUsuario(null, nuevo));
    }

    // ---------- USUARIOS: eliminar y listar ----------

    @Test
    void eliminarUsuarioPorIndiceLoDevuelveYCompactaElArreglo() {
        Usuario a = usuario("Ana", 1, "ana@uce.edu.ec");
        Usuario b = usuario("Luis", 2, "luis@uce.edu.ec");
        gestor.agregarUsuario(a);
        gestor.agregarUsuario(b);

        assertSame(a, gestor.eliminarUsuario(0));
        assertEquals(1, gestor.getCantidadUsuarios());
        assertSame(b, gestor.consultarUsuario(0));
    }

    @Test
    void eliminarUsuarioPorIndiceInvalidoDevuelveNull() {
        gestor.agregarUsuario(usuario("Ana", 1, "ana@uce.edu.ec"));
        assertNull(gestor.eliminarUsuario(-1));
        assertNull(gestor.eliminarUsuario(1));
        assertEquals(1, gestor.getCantidadUsuarios());
    }

    @Test
    void eliminarUsuarioPorObjeto() {
        gestor.agregarUsuario(usuario("Ana", 1, "ana@uce.edu.ec"));

        assertTrue(gestor.eliminarUsuario(usuario("Ana", 1, "ana@uce.edu.ec")));
        assertEquals(0, gestor.getCantidadUsuarios());
        assertFalse(gestor.eliminarUsuario(usuario("Ana", 1, "ana@uce.edu.ec")));
        assertFalse(gestor.eliminarUsuario((Usuario) null));
    }

    @Test
    void listarUsuariosDevuelveUnaCopiaDelTamanioExacto() {
        gestor.agregarUsuario(usuario("Ana", 1, "ana@uce.edu.ec"));
        gestor.agregarUsuario(usuario("Luis", 2, "luis@uce.edu.ec"));

        Usuario[] lista = gestor.listarUsuarios();
        assertEquals(2, lista.length);

        lista[0] = null; // modificar la copia no afecta al gestor
        assertNotNull(gestor.consultarUsuario(0));
    }

    @Test
    void listarUsuariosSinElementosDevuelveArregloVacio() {
        assertEquals(0, gestor.listarUsuarios().length);
    }

    // ---------- NEGOCIO: suspender y reactivar ----------

    @Test
    void suspenderCuentaCambiaElEstadoASuspendida() {
        Usuario u = usuario("Ana", 1, "ana@uce.edu.ec");
        gestor.agregarUsuario(u);

        assertTrue(gestor.suspenderCuenta(0));
        assertEquals(EstadoCuenta.SUSPENDIDA, u.getCuenta().getEstado());
    }

    @Test
    void reactivarCuentaCambiaElEstadoAActiva() {
        Usuario u = usuario("Ana", 1, "ana@uce.edu.ec");
        gestor.agregarUsuario(u);
        gestor.suspenderCuenta(0);

        assertTrue(gestor.reactivarCuenta(0));
        assertEquals(EstadoCuenta.ACTIVA, u.getCuenta().getEstado());
    }

    @Test
    void suspenderYReactivarConIndiceInvalidoDevuelvenFalse() {
        gestor.agregarUsuario(usuario("Ana", 1, "ana@uce.edu.ec"));
        assertFalse(gestor.suspenderCuenta(-1));
        assertFalse(gestor.suspenderCuenta(4));
        assertFalse(gestor.reactivarCuenta(-1));
        assertFalse(gestor.reactivarCuenta(4));
    }

    @Test
    void suspenderYReactivarSinIdDeGestorDevuelvenFalseYNoCambianElEstado() {
        GestorContenido sinId = new GestorContenido(0);
        Usuario u = usuario("Ana", 1, "ana@uce.edu.ec");
        sinId.agregarUsuario(u);

        assertFalse(sinId.suspenderCuenta(0));
        assertFalse(sinId.reactivarCuenta(0));
        assertEquals(EstadoCuenta.ACTIVA, u.getCuenta().getEstado());
    }

    // ---------- equals / hashCode / toString ----------

    @Test
    void equalsCompararPorIdDelGestor() {
        GestorContenido mismoId = new GestorContenido(1);
        GestorContenido otroId = new GestorContenido(2);

        assertEquals(gestor, gestor);
        assertEquals(gestor, mismoId);
        assertNotEquals(gestor, otroId);
        assertNotEquals(gestor, null);
        assertNotEquals(gestor, "no soy un gestor");
    }

    @Test
    void gestoresigualesTienenElMismoHashCode() {
        assertEquals(gestor.hashCode(), new GestorContenido(1).hashCode());
    }

    @Test
    void toStringContieneElIdDelGestor() {
        String texto = gestor.toString();
        assertTrue(texto.contains("Gestor Contenido"));
        assertTrue(texto.contains("Id gestor: 1"));
    }
}