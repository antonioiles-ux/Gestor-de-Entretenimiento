package ec.edu.uce.gestor.dominio;

import ec.edu.uce.gestor.Util.Validaciones;
import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

/**
 * Representa a un usuario del sistema.
 * - Tiene una relación de Composición 1 a 1 con Cuenta: cada usuario crea su propia cuenta interna.
 * - Tiene una relación de Asociación 1 a muchos con SolicitudConsumo usando un arreglo redimensionable.
 */

public class Usuario {

    // =========================================================================
    // 1. ATRIBUTOS
    // =========================================================================
    private String nombreCompleto;
    private int idUsuario;

    // Composición (1 a 1): cada usuario crea y posee su propia Cuenta
    private Cuenta cuenta;

    // Asociación (1 a muchos): solicitudes de consumo del usuario
    private SolicitudConsumo[] solicitudes;
    private int cantidadSolicitudes;

    // =========================================================================
    // 2. CONSTRUCTORES
    // =========================================================================
    public Usuario() {
        this(50);
    }

    public Usuario(int capacidadSolicitudes) {
        if (capacidadSolicitudes <= 0) {
            capacidadSolicitudes = 50;
        }
        this.nombreCompleto = "sin nombre";
        this.idUsuario = 0;
        this.cuenta = new Cuenta();
        this.solicitudes = new SolicitudConsumo[capacidadSolicitudes];
        this.cantidadSolicitudes = 0;
    }

    public Usuario(String nombreCompleto, int idUsuario) {
        this(50);
        this.nombreCompleto = nombreCompleto;
        this.idUsuario = idUsuario;
    }

    public Usuario(String nombreCompleto, int idUsuario, Cuenta cuenta) {
        this(nombreCompleto, idUsuario);
        if (cuenta != null) {
            this.cuenta = cuenta;
        }
    }

    // =========================================================================
    // 3. GETTERS Y SETTERS
    // =========================================================================
    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public boolean setNombreCompleto(String nombreCompleto) {
        if (!Validaciones.validarLetras(nombreCompleto)) {
            return false;
        }
        this.nombreCompleto = nombreCompleto.trim();
        return true;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public boolean setIdUsuario(int idUsuario) {
        if (idUsuario <= 0) {
            return false;
        }
        this.idUsuario = idUsuario;
        return true;
    }

    public Cuenta getCuenta() {
        return cuenta;
    }

    public boolean setCuenta(Cuenta cuenta) {
        if (cuenta == null) {
            return false;
        }
        this.cuenta = cuenta;
        return true;
    }

    public int getCantidadSolicitudes() {
        return cantidadSolicitudes;
    }

    // =========================================================================
    // 4. MÉTODOS SOBRECARGA
    // =========================================================================
    public String obtenerRol() {
        return "Usuario Registrado";
    }

    public String mostrarPerfil() {
        return this.toString();
    }

    public String mostrarPerfil(boolean incluirRol) {
        if (incluirRol) {
            return this.toString() + ", Rol: " + obtenerRol();
        }
        return mostrarPerfil();
    }

    public boolean esMismoUsuario(Usuario otroUsuario) {
        if (otroUsuario == null) {
            return false;
        }
        return this.idUsuario == otroUsuario.idUsuario;
    }

    private boolean esSolicitudDuplicada(SolicitudConsumo solicitud) {
        for (SolicitudConsumo actual : listarSolicitudes()) {
            if (actual.getIdSolicitud() == solicitud.getIdSolicitud()) {
                return true;
            }
            if ("Pendiente".equalsIgnoreCase(actual.getEstado())
                    && "Pendiente".equalsIgnoreCase(solicitud.getEstado())
                    && actual.getTipoContenido() != null
                    && solicitud.getTipoContenido() != null
                    && !actual.getTipoContenido().equalsIgnoreCase("Sin asignar")
                    && actual.getTipoContenido().trim().equalsIgnoreCase(solicitud.getTipoContenido().trim())) {

                if (actual.getCantidadContenidos() == 0 && solicitud.getCantidadContenidos() == 0) {
                    return true;
                }
                for (Contenido c : solicitud.listarContenidos()) {
                    if (actual.buscarContenido(c.getTitulo(), c.getAutor()) != null) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // =========================================================================
    // 5. CRUD DE SOLICITUDES DE CONSUMO (ASOCIACIÓN: SolicitudConsumo[])
    // =========================================================================

    private boolean aplicarCambioEstado(SolicitudConsumo encontrada, String nuevoEstado) {
        if (encontrada == null || nuevoEstado == null || nuevoEstado.isBlank()) {
            return false;
        }
        if (encontrada.setEstado(nuevoEstado)) {
            encontrada.setFechaSolicitud(new Date());
            return true;
        }
        return false;
    }

    private boolean eliminarSolicitudEnPosicion(int pos) {
        if (pos < 0 || pos >= cantidadSolicitudes) {
            return false;
        }
        for (int j = pos; j < cantidadSolicitudes - 1; j++) {
            solicitudes[j] = solicitudes[j + 1];
        }
        cantidadSolicitudes--;
        solicitudes = Arrays.copyOf(solicitudes, cantidadSolicitudes);
        return true;
    }

    /**
     * Registra una nueva solicitud para este usuario.
     * Revisa que no esté repetida, agranda el arreglo con Arrays.copyOf si está lleno
     * y marca a este usuario como solicitante.
     */
    public boolean agregarSolicitud(SolicitudConsumo solicitud) {
        if (solicitud == null || esSolicitudDuplicada(solicitud)) {
            return false;
        }
        if (cantidadSolicitudes == solicitudes.length) {
            solicitudes = Arrays.copyOf(solicitudes, cantidadSolicitudes + 1);
        }

        solicitud.setSolicitante(this);
        solicitudes[cantidadSolicitudes] = solicitud;
        cantidadSolicitudes++;
        return true;
    }

    /**
     * Devuelve una copia del arreglo solo con las solicitudes activas (sin espacios null) usando Arrays.copyOf.
     */
    public SolicitudConsumo[] listarSolicitudes() {
        return Arrays.copyOf(solicitudes, cantidadSolicitudes);
    }

    /**
     * Busca la primera solicitud que coincida con el tipo de contenido indicado (por ejemplo, Libro o Pelicula).
     */
    public SolicitudConsumo buscarSolicitud(String tipoContenido) {
        if (tipoContenido == null || tipoContenido.isBlank()) {
            return null;
        }
        String objetivo = tipoContenido.trim();
        for (int i = 0; i < cantidadSolicitudes; i++) {
            if (objetivo.equalsIgnoreCase(solicitudes[i].getTipoContenido())) {
                return solicitudes[i];
            }
        }
        return null;
    }

    /**
     * Sobrecarga: busca una solicitud comparando directamente otro objeto SolicitudConsumo con equals.
     */
    public SolicitudConsumo buscarSolicitud(SolicitudConsumo solicitud) {
        if (solicitud == null) {
            return null;
        }
        for (int i = 0; i < cantidadSolicitudes; i++) {
            if (solicitudes[i].equals(solicitud)) {
                return solicitudes[i];
            }
        }
        return null;
    }

    /**
     * Sobrecarga: busca una solicitud por su ID numérico.
     */
    public SolicitudConsumo buscarSolicitud(int idSolicitud) {
        for (int i = 0; i < cantidadSolicitudes; i++) {
            if (solicitudes[i].getIdSolicitud() == idSolicitud) {
                return solicitudes[i];
            }
        }
        return null;
    }

    /**
     * Devuelve la solicitud ubicada en la posición indicada del arreglo (empezando en 0).
     */
    public SolicitudConsumo buscarSolicitudPorPosicion(int posicion) {
        if (posicion < 0 || posicion >= cantidadSolicitudes) {
            return null;
        }
        return solicitudes[posicion];
    }

    public boolean actualizarEstadoSolicitud(String tipoContenido, String nuevoEstado) {
        return aplicarCambioEstado(buscarSolicitud(tipoContenido), nuevoEstado);
    }

    public boolean actualizarEstadoSolicitud(SolicitudConsumo solicitud, String nuevoEstado) {
        return aplicarCambioEstado(buscarSolicitud(solicitud), nuevoEstado);
    }

    public boolean actualizarEstadoSolicitud(int idSolicitud, String nuevoEstado) {
        return aplicarCambioEstado(buscarSolicitud(idSolicitud), nuevoEstado);
    }

    public boolean editarSolicitud(int idSolicitud, String nuevoEstado) {
        return actualizarEstadoSolicitud(idSolicitud, nuevoEstado);
    }

    /**
     * Cambia el estado de la solicitud que está en la posición indicada y actualiza su fecha.
     */
    public boolean editarSolicitudPorPosicion(int posicion, String nuevoEstado) {
        return aplicarCambioEstado(buscarSolicitudPorPosicion(posicion), nuevoEstado);
    }

    public boolean eliminarSolicitud(String tipoContenido) {
        if (tipoContenido == null || tipoContenido.isBlank()) {
            return false;
        }
        String objetivo = tipoContenido.trim();
        for (int i = 0; i < cantidadSolicitudes; i++) {
            if (objetivo.equalsIgnoreCase(solicitudes[i].getTipoContenido())) {
                return eliminarSolicitudEnPosicion(i);
            }
        }
        return false;
    }

    public boolean eliminarSolicitud(SolicitudConsumo solicitud) {
        if (solicitud == null) {
            return false;
        }
        for (int i = 0; i < cantidadSolicitudes; i++) {
            if (solicitudes[i].equals(solicitud)) {
                return eliminarSolicitudEnPosicion(i);
            }
        }
        return false;
    }

    public boolean eliminarSolicitud(int idSolicitud) {
        for (int i = 0; i < cantidadSolicitudes; i++) {
            if (solicitudes[i].getIdSolicitud() == idSolicitud) {
                return eliminarSolicitudEnPosicion(i);
            }
        }
        return false;
    }

    // =========================================================================
    // 6. MÉTODOS SOBRESCRITOS (@Override)
    // =========================================================================
    @Override
    public String toString() {
        return "Id: " + this.getIdUsuario() + ", Nombre: " + this.getNombreCompleto();
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Usuario u)) {
            return false;
        }
        return this.idUsuario == u.idUsuario
                && Objects.equals(this.nombreCompleto, u.nombreCompleto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUsuario, nombreCompleto);
    }
}