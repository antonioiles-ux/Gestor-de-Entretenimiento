package ec.edu.uce.gestor;

import ec.edu.uce.gestor.Enum.EstadoSolicitud;
import ec.edu.uce.gestor.Enum.TipoContenido;
import ec.edu.uce.gestor.Interface.IAdminCrud;
import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.Cuenta;
import ec.edu.uce.gestor.dominio.SolicitudConsumo;
import ec.edu.uce.gestor.dominio.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class UsuarioTest {

    private Usuario usuario;

    @BeforeEach
    public void setUp() {
        usuario = new Usuario("Antonio", 1);
    }

    @Test
    public void usuarioDefecto() {
        Usuario usuario = new Usuario();
        assertEquals(Usuario.NOMBRE_POR_DEFECTO, usuario.getNombreCompleto());
        assertEquals(0, usuario.getIdUsuario());
    }

    @Test
    public void usuarioDatosValidos() {
        Usuario usuario = new Usuario("Carlos", 10);
        assertEquals("Carlos", usuario.getNombreCompleto());
        assertEquals(10, usuario.getIdUsuario());
    }

    @Test
    public void testCrearUsuario() {
        assertNotNull(usuario);
    }

    @Test
    public void testGetNombreCompleto() {
        assertEquals("Antonio", usuario.getNombreCompleto());
    }

    @Test
    public void testGetIdUsuario() {
        assertEquals(1, usuario.getIdUsuario());
    }

    @Test
    public void testGetCuenta() {
        assertNotNull(usuario.getCuenta());
    }

    @Test
    public void nombreValido() {
        assertTrue(usuario.setNombreCompleto("Maria"));
        assertEquals("Maria", usuario.getNombreCompleto());
    }

    @Test
    public void nombreInvalido() {
        String nombreAnterior = usuario.getNombreCompleto();
        assertFalse(usuario.setNombreCompleto("123"));
        assertEquals(nombreAnterior, usuario.getNombreCompleto());
    }

    @Test
    public void cuentaValida() {
        Cuenta cuenta = new Cuenta();
        assertTrue(usuario.setCuenta(cuenta));
    }

    @Test
    public void cuentaInvalida() {
        assertFalse(usuario.setCuenta(null));
    }

    @Test
    public void agregarSolicitudValida() {

        SolicitudConsumo solicitud = new SolicitudConsumo(1, EstadoSolicitud.PENDIENTE, new java.util.Date(), TipoContenido.LIBRO);
        assertTrue(usuario.agregar(solicitud));
        assertEquals(1, usuario.getCantidadSolicitudes());
    }

    @Test
    public void agregarSolicitudDuplicada() {

        SolicitudConsumo solicitud1 = new SolicitudConsumo(1, EstadoSolicitud.PENDIENTE, new java.util.Date(), TipoContenido.LIBRO);
        SolicitudConsumo solicitud2 = new SolicitudConsumo(2, EstadoSolicitud.PENDIENTE, new java.util.Date(), TipoContenido.LIBRO);
        assertTrue(usuario.agregar(solicitud1));
        assertFalse(usuario.agregar(solicitud2));
    }

    @Test
    public void consultarSolicitudExistente() {

        SolicitudConsumo solicitud = new SolicitudConsumo(1, EstadoSolicitud.PENDIENTE, new java.util.Date(), TipoContenido.SERIE);
        usuario.agregar(solicitud);
        assertNotNull(usuario.consultar(0));
    }

    @Test
    public void editarSolicitudValida() {

        SolicitudConsumo solicitud1 = new SolicitudConsumo(1, EstadoSolicitud.PENDIENTE, new java.util.Date(), TipoContenido.LIBRO);
        SolicitudConsumo solicitud2 = new SolicitudConsumo(2, EstadoSolicitud.APROBADA, new java.util.Date(), TipoContenido.PELICULA);
        usuario.agregar(solicitud1);
        assertTrue(usuario.editar(0, solicitud2));
    }

    @Test
    public void eliminarSolicitudValida() {

        SolicitudConsumo solicitud = new SolicitudConsumo(1, EstadoSolicitud.PENDIENTE, new java.util.Date(), TipoContenido.VIDEOJUEGO);
        usuario.agregar(solicitud);
        assertNotNull(usuario.eliminar(0));
        assertEquals(0, usuario.getCantidadSolicitudes());
    }



    @Test
    public void actualizarEstadoSolicitud() {

        SolicitudConsumo solicitud = new SolicitudConsumo(1, EstadoSolicitud.PENDIENTE,
                new java.util.Date(),
                TipoContenido.SERIE
        );
        usuario.agregar(
                solicitud
        );

        assertTrue(usuario.actualizarEstadoSolicitud(0, EstadoSolicitud.APROBADA));
    }

    @Test
    public void testEqualsYHashCode() {

        Cuenta cuenta1 = new Cuenta(1, "antonio@uce.edu.ec", "1234", new java.util.Date());
        Cuenta cuenta2 = new Cuenta(99, "antonio@uce.edu.ec", "abcd", new java.util.Date());

        Usuario usuario1 = new Usuario("Antonio", 1, cuenta1);
        Usuario usuario2 = new Usuario("Antonio", 20, cuenta2);
        Usuario usuario3 = new Usuario("Pedro", 1);

        assertEquals(usuario1, usuario2);
        assertEquals(usuario1.hashCode(), usuario2.hashCode());
        assertNotEquals(usuario1, usuario3);
        assertFalse(usuario1.equals(null));
    }

    @Test
    public void testToString() {

        assertEquals("Id: 1, Nombre: Antonio", usuario.toString());
    }

    // Pruebas del contrato IAdminCrud aplicado a las solicitudes.
    @Test
    void crudGenericoGestionaSolicitudesPorObjetoYPorIndice() {
        IAdminCrud crud = usuario;
        SolicitudConsumo primera = new SolicitudConsumo(1, EstadoSolicitud.PENDIENTE,
                new Date(), TipoContenido.LIBRO, "Dune");
        SolicitudConsumo segunda = new SolicitudConsumo(2, EstadoSolicitud.PENDIENTE,
                new Date(), TipoContenido.SERIE, "Dark");
        SolicitudConsumo editada = new SolicitudConsumo(3, EstadoSolicitud.PENDIENTE,
                new Date(), TipoContenido.PELICULA, "Interestelar");
        SolicitudConsumo otra = new SolicitudConsumo(4, EstadoSolicitud.PENDIENTE,
                new Date(), TipoContenido.VIDEOJUEGO, "Zelda");

        assertTrue(crud.agregar(primera));
        assertFalse(crud.agregar(primera));
        assertTrue(crud.existe(primera));
        assertSame(primera, crud.consultar(0));
        assertSame(primera, crud.consultar(primera));
        assertTrue(crud.editar(0, segunda));
        assertTrue(crud.editar(segunda, editada));
        assertSame(editada, crud.consultar(0));
        assertSame(usuario, editada.getSolicitante());
        assertTrue(crud.agregar(otra));
        assertSame(editada, crud.eliminar(0));
        assertSame(otra, crud.consultar(0));
        assertTrue(crud.eliminar(otra));
        assertEquals(0, usuario.getCantidadSolicitudes());
    }

    @Test
    void crudGenericoRechazaTiposIncorrectosYNulos() {
        IAdminCrud crud = usuario;
        SolicitudConsumo solicitud = new SolicitudConsumo();

        assertFalse(crud.existe("Solicitud"));
        assertFalse(crud.agregar("Solicitud"));
        assertFalse(crud.agregar(null));
        assertNull(crud.consultar("Solicitud"));
        assertNull(crud.consultar((Object) null));
        assertNull(crud.consultar(-1));
        assertFalse(crud.editar(0, "Solicitud"));
        assertFalse(crud.editar("Solicitud", solicitud));
        assertFalse(crud.editar(solicitud, null));
        assertNull(crud.eliminar(0));
        assertFalse(crud.eliminar("Solicitud"));
        assertEquals(0, usuario.getCantidadSolicitudes());
    }

    @Test
    void agregarSolicitudMedianteSobrecargaDeDatos() {
        assertTrue(usuario.agregar(10, EstadoSolicitud.PENDIENTE, TipoContenido.LIBRO));
        SolicitudConsumo solicitud = usuario.consultar(0);
        assertNotNull(solicitud);
        assertEquals(10, solicitud.getIdSolicitud());
        assertSame(usuario, solicitud.getSolicitante());
    }

}