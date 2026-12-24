package ec.edu.uce.gestor.dominio;

import ec.edu.uce.gestor.Enum.EstadoCuenta;
import ec.edu.uce.gestor.Util.Validaciones;
import java.util.Date;
import java.util.Objects;

/**
 * Cuenta de acceso que pertenece por completo a un Usuario (relación de Composición 1 a 1).
 * Almacena el correo, contraseña y estado activo, y valida el ingreso con métodos sobrecargados.
 */
public class Cuenta {

    //CONSTANTE
    public static final String CORREO_POR_DEFECTO = "Sin correo";
    public static final String CONTRASENA_POR_DEFECTO = "Sin contraseña";
    // ATRIBUTO ID AUTOMATIC
    private static int contador=1;
    private final int idCuenta;
    // ATRIBUTOS
    // FINAL: el id y la fecha de registro se asignan una sola vez, al crear la cuenta
    private String correoElectronico;
    private String contrasena;
    private final Date fechaRegistro;
    private EstadoCuenta estado;

    // CONSTRUCTORES

    /** Constructor por defecto: la fecha de registro es la fecha actual. */
    public Cuenta() {
        this(CORREO_POR_DEFECTO, CONTRASENA_POR_DEFECTO, new Date());
    }

    /** Crea una cuenta con sus datos básicos */
    public Cuenta( String correoElectronico, String contrasena, Date fechaRegistro) {
        this.idCuenta = contador++;
        this.correoElectronico = correoElectronico;
        this.contrasena = contrasena;
        this.fechaRegistro = fechaRegistro;
        this.estado = EstadoCuenta.ACTIVA;
    }

    // GETTERS Y SETTERS

    /** Devuelve el id de la cuenta. */
    public int getIdCuenta() {
        return idCuenta;
    }

    /** Devuelve el correo electrónico de la cuenta. */
    public String getCorreoElectronico() {
        return correoElectronico;
    }

    /** Asigna el correo solo si tiene un formato válido. */
    public boolean setCorreoElectronico(String correoElectronico) {
        if (!Validaciones.validarCorreo(correoElectronico)) {
            return false;
        }
        this.correoElectronico = correoElectronico.trim();
        return true;
    }

    /** Devuelve la contraseña de la cuenta. */
    public String getContrasena() {
        return contrasena;
    }

    /** Asigna la contraseña solo si cumple las reglas de validación. */
    public boolean setContrasena(String contrasena) {
        if (!Validaciones.validarContrasena(contrasena)) {
            return false;
        }
        this.contrasena = contrasena.trim();
        return true;
    }

    /** Devuelve la fecha en que se registró la cuenta. */
    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    /** Devuelve el estado actual de la cuenta. */
    public EstadoCuenta getEstado() {
        return estado;
    }

    /** Cambia el estado de la cuenta si no es null. */
    public boolean setEstado(EstadoCuenta estado) {
        if (estado == null) {
            return false;
        }
        this.estado = estado;
        return true;
    }

    // MÉTODOS SOBRECARGADOS

    /** Valida el ingreso comparando correo y contraseña. */
    public boolean validarCredenciales(String correo, String clave) {
        return this.correoElectronico.equals(correo) && this.contrasena.equals(clave);
    }

    /** Valida el ingreso comparando solo la contraseña. */
    public boolean validarCredenciales(String clave) {
        return this.contrasena.equals(clave);
    }

    /** Valida el ingreso comparando correo y contraseña con los de otra cuenta. */
    public boolean validarCredenciales(Cuenta otraCuenta) {
        if (otraCuenta == null) {
            return false;
        }
        return this.correoElectronico.equals(otraCuenta.correoElectronico)
                && this.contrasena.equals(otraCuenta.contrasena);
    }

    // MÉTODOS SOBRESCRITOS (@Override)

    /** Devuelve el id, el correo, la contraseña y la fecha de registro en formato de texto. */
    @Override
    public String toString() {
        return "Id Cuenta: " + this.getIdCuenta()
                + ", Correo: " + this.getCorreoElectronico()
                + ", Contraseña: " + this.getContrasena()
                + ", Fecha de registro: " + this.getFechaRegistro()
                + ", Estado: " + this.getEstado();
    }

    /** Dos cuentas son iguales si tienen el mismo correo. */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Cuenta c)) {
            return false;
        }
        return Objects.equals(this.correoElectronico, c.correoElectronico);
    }

    /** Genera el hash con los mismos atributos que usa equals(). */
    @Override
    public int hashCode() {
        return Objects.hash(correoElectronico);
    }
}