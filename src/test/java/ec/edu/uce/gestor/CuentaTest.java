package ec.edu.uce.gestor;

import java.util.Date;

import ec.edu.uce.gestor.Enum.EstadoCuenta;
import ec.edu.uce.gestor.dominio.Cuenta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CuentaTest {

    private Cuenta cuenta;
    private Date fecha;

    @BeforeEach
    void setUp() {
        fecha = new Date();
        cuenta = new Cuenta(1, "jose@uce.edu.ec", "clave123", fecha);
    }

    // CONSTRUCTORES

    @Test
    void constructorPorDefectoUsaValoresPorDefecto() {
        Cuenta c = new Cuenta();
        assertEquals(0, c.getIdCuenta());
        assertEquals(Cuenta.CORREO_POR_DEFECTO, c.getCorreoElectronico());
        assertEquals(Cuenta.CONTRASENA_POR_DEFECTO, c.getContrasena());
        assertNotNull(c.getFechaRegistro());
        assertEquals(EstadoCuenta.ACTIVA, c.getEstado());
    }

    @Test
    void constructorConParametrosAsignaTodosLosDatos() {
        assertEquals(1, cuenta.getIdCuenta());
        assertEquals("jose@uce.edu.ec", cuenta.getCorreoElectronico());
        assertEquals("clave123", cuenta.getContrasena());
        assertEquals(fecha, cuenta.getFechaRegistro());
        assertEquals(EstadoCuenta.ACTIVA, cuenta.getEstado());
    }

    // SETTERS CON VALIDACIÓN

    @Test
    void setCorreoValidoSeAsignaYSeRecorta() {
        assertTrue(cuenta.setCorreoElectronico("  nuevo@uce.edu.ec  "));
        assertEquals("nuevo@uce.edu.ec", cuenta.getCorreoElectronico());
    }

    @Test
    void setCorreoInvalidoNoCambiaElValor() {
        assertFalse(cuenta.setCorreoElectronico("correoSinArroba"));
        assertEquals("jose@uce.edu.ec", cuenta.getCorreoElectronico());
    }

    @Test
    void setContrasenaValidaSeAsigna() {
        assertTrue(cuenta.setContrasena("nuevaClave1"));
        assertEquals("nuevaClave1", cuenta.getContrasena());
    }

    @Test
    void setContrasenaCortaNoCambiaElValor() {
        assertFalse(cuenta.setContrasena("abc"));
        assertEquals("clave123", cuenta.getContrasena());
    }

    @Test
    void setContrasenaConEspaciosNoCambiaElValor() {
        assertFalse(cuenta.setContrasena("abc 12345"));
        assertEquals("clave123", cuenta.getContrasena());
    }

    @Test
    void setEstadoValidoCambiaElEstado() {
        assertTrue(cuenta.setEstado(EstadoCuenta.SUSPENDIDA));
        assertEquals(EstadoCuenta.SUSPENDIDA, cuenta.getEstado());
    }

    @Test
    void setEstadoNullDevuelveFalseYNoCambia() {
        assertFalse(cuenta.setEstado(null));
        assertEquals(EstadoCuenta.ACTIVA, cuenta.getEstado());
    }

    // validarCredenciales (sobrecarga)

    @Test
    void validarCredencialesCorreoYClaveCorrectos() {
        assertTrue(cuenta.validarCredenciales("jose@uce.edu.ec", "clave123"));
    }

    @Test
    void validarCredencialesCorreoYClaveIncorrectos() {
        assertFalse(cuenta.validarCredenciales("jose@uce.edu.ec", "otraClave"));
        assertFalse(cuenta.validarCredenciales("otro@uce.edu.ec", "clave123"));
    }

    @Test
    void validarCredencialesSoloClave() {
        assertTrue(cuenta.validarCredenciales("clave123"));
        assertFalse(cuenta.validarCredenciales("incorrecta"));
    }

    @Test
    void validarCredencialesConOtraCuenta() {
        Cuenta igual = new Cuenta(2, "jose@uce.edu.ec", "clave123", new Date());
        Cuenta distinta = new Cuenta(3, "jose@uce.edu.ec", "otraClave", new Date());
        assertTrue(cuenta.validarCredenciales(igual));
        assertFalse(cuenta.validarCredenciales(distinta));
    }

    @Test
    void validarCredencialesConCuentaNullDevuelveFalse() {
        assertFalse(cuenta.validarCredenciales((Cuenta) null));
    }

    // equals / hashCode / toString

    @Test
    void equalsCompararPorCorreo() {
        Cuenta mismoCorreo = new Cuenta(99, "jose@uce.edu.ec", "otraClave", new Date());
        Cuenta otroCorreo = new Cuenta(1, "otro@uce.edu.ec", "clave123", fecha);

        assertEquals(cuenta, cuenta);
        assertEquals(cuenta, mismoCorreo);
        assertNotEquals(cuenta, otroCorreo);
        assertNotEquals(cuenta, null);
        assertNotEquals(cuenta, "no soy una cuenta");
    }

    @Test
    void cuentasIgualesDebenTenerElMismoHashCode() {
        // Este test FALLA con tu código actual: equals usa solo el correo,
        // pero hashCode usa idCuenta + correo. Ver nota de corrección.
        Cuenta mismoCorreo = new Cuenta(99, "jose@uce.edu.ec", "otraClave", new Date());
        assertEquals(cuenta.hashCode(), mismoCorreo.hashCode());
    }

    @Test
    void toStringContieneLosDatosPrincipales() {
        String texto = cuenta.toString();
        assertTrue(texto.contains("Id Cuenta: 1"));
        assertTrue(texto.contains("jose@uce.edu.ec"));
        assertTrue(texto.contains("Activa"));
    }
}