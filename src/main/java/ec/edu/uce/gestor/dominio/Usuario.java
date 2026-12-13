package ec.edu.uce.gestor.dominio;

import ec.edu.uce.gestor.Enum.EstadoSolicitud;
import ec.edu.uce.gestor.Enum.TipoContenido;
import ec.edu.uce.gestor.Util.Validaciones;

import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

/**
 * Representa a un usuario del sistema.
 * - Tiene una relación de Composición 1 a 1 con Cuenta: cada usuario crea su propia cuenta interna.
 * - Tiene una relación de Asociación 1 a muchos con SolicitudConsumo
 * - COMPOSICIÓN 1 a 1, cada usuario crea y posee su propia cuenta
 *   si el usuario desaparece, su cuenta también.
 */

public class Usuario {

    // CONSTANTE
    public static final String NOMBRE_POR_DEFECTO = "Sin nombre";

    // ATRIBUTOS
    private String nombreCompleto;
    private int idUsuario;

    // COMPOSICIÓN (1 a 1),cada usuario crea y posee su propia Cuenta
    private Cuenta cuenta;

    // COMPOSICIÓN (1 a muchos)
    private SolicitudConsumo[] solicitudes;
    private int cantidadSolicitudes;

    // CONSTRUCTORES

    /** Constructor por defecto
     */
    public Usuario() {
        this(NOMBRE_POR_DEFECTO, 0);
    }

    /** Crea un usuario con nombre e id; su cuenta y su arreglo de solicitudes se inicializan aquí. */
    public Usuario(String nombreCompleto, int idUsuario) {
        super();
        this.nombreCompleto = nombreCompleto;
        this.idUsuario = idUsuario;
        this.cuenta = new Cuenta();
        this.solicitudes = new SolicitudConsumo[0];
    }

    /** Crea un usuario con nombre, id y una cuenta ya construida. */
    public Usuario(String nombreCompleto, int idUsuario, Cuenta cuenta) {
        this(nombreCompleto, idUsuario);
        if (cuenta != null) {
            this.cuenta = cuenta;
        }
    }

    // GETTERS Y SETTERS

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    /** Asigna el nombre solo si contiene únicamente letras. */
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

    /** Asigna el id solo si es mayor que 0. */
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

    /** Reemplaza la cuenta solo si la nueva no es null. */
    public boolean setCuenta(Cuenta cuenta) {
        if (cuenta == null) {
            return false;
        }
        this.cuenta = cuenta;
        return true;
    }

    /** Devuelve una copia del arreglo de solicitudes . */
    public SolicitudConsumo[] getSolicitudes() {
        return Arrays.copyOf(solicitudes, solicitudes.length);
    }

    /** Reemplaza las solicitudes por una copia del arreglo recibido (si no es null). */
    public void setSolicitudes(SolicitudConsumo[] solicitudes) {
        if (solicitudes != null) {
            this.solicitudes = Arrays.copyOf(solicitudes, solicitudes.length);
        }
    }

    public int getCantidadSolicitudes() {
        return solicitudes.length;
    }

    // CRUD DE SOLICITUDES DE CONSUMO

    /**
     * Verifica si ya existe una solicitud igual (según equals() de SolicitudConsumo) en este usuario.
     */
    public boolean existeSolicitud(SolicitudConsumo solicitud) {
        if (solicitud == null) return false;
        for (SolicitudConsumo actual : solicitudes) {
            if (actual != null && actual.equals(solicitud)) {
                return true;
            }
            if (actual != null
                    && actual.getEstado() == EstadoSolicitud.PENDIENTE
                    && solicitud.getEstado() == EstadoSolicitud.PENDIENTE
                    && actual.getTipoContenido() != TipoContenido.SIN_ASIGNAR
                    && actual.getTipoContenido() == solicitud.getTipoContenido()) {
                return true;
            }
        }
        return false;
    }


    /**
     * Agrega una solicitud a este usuario.
     * Falla si es null o si ya existe una igual. Al agregarla, marca a este usuario como solicitante.
     * El arreglo crece de una en una posición con Arrays.copyOf.
     *
     * @return true si se agregó, false en caso contrario
     */
    public boolean agregarSolicitud(SolicitudConsumo solicitud) {
        if (solicitud == null || existeSolicitud(solicitud)) {
            return false;
        }
        solicitud.setSolicitante(this);
        solicitudes = Arrays.copyOf(solicitudes, solicitudes.length + 1);
        solicitudes[solicitudes.length - 1] = solicitud;
        return true;
    }

    /**
     * Crea una solicitud a partir de sus datos y la agrega a este usuario.
     * La fecha se asigna automáticamente con la fecha actual.
     * Delega en agregarSolicitud(SolicitudConsumo), que verifica que no exista una igual.
     *
     * @return true si se agregó, false si estaba duplicada
     */
    public boolean agregarSolicitud(int idSolicitud, EstadoSolicitud estado, TipoContenido tipoContenido) {
        SolicitudConsumo nueva = new SolicitudConsumo(idSolicitud, estado, new Date(), tipoContenido);
        return agregarSolicitud(nueva);
    }
    // Consultar

    /** Devuelve la solicitud en la posición indicada (desde 0) o null si está fuera de rango. */
    public SolicitudConsumo consultarSolicitud(int indice) {
        if (indice >= 0 && indice < solicitudes.length) {
            return solicitudes[indice];
        }
        return null;
    }

    /** Devuelve la solicitud almacenada que sea igual a la buscada, o null si no existe. */
    public SolicitudConsumo consultarSolicitud(SolicitudConsumo buscada) {
        if (buscada == null) return null;
        for (SolicitudConsumo s : solicitudes) {
            if (s != null && s.equals(buscada)) {
                return s;
            }
        }
        return null;
    }
    
    /**
     * Reemplaza la solicitud de la posición indicada por una nueva.
     * Falla si el índice es inválido, si la nueva es null o si ya existe otra igual.
     */
    public boolean editarSolicitud(int indice, SolicitudConsumo nuevaSolicitud) {
        if (indice < 0 || indice >= solicitudes.length || nuevaSolicitud == null) {
            return false;
        }
        if (!solicitudes[indice].equals(nuevaSolicitud) && existeSolicitud(nuevaSolicitud)) {
            return false;
        }
        nuevaSolicitud.setSolicitante(this);
        solicitudes[indice] = nuevaSolicitud;
        return true;
    }

    /** Busca la solicitud actual y la reemplaza por la nueva (delegando en la versión por índice). */
    public boolean editarSolicitud(SolicitudConsumo actual, SolicitudConsumo nuevaSolicitud) {
        if (actual == null || nuevaSolicitud == null) return false;
        for (int i = 0; i < solicitudes.length; i++) {
            if (solicitudes[i] != null && solicitudes[i].equals(actual)) {
                return editarSolicitud(i, nuevaSolicitud);
            }
        }
        return false;
    }

    /**
     * Cambia el estado de la solicitud en la posición indicada y actualiza su fecha a hoy.
     *
     * @return true si el estado fue válido y se aplicó
     */
    public boolean actualizarEstadoSolicitud(int indice, EstadoSolicitud nuevoEstado) {
        SolicitudConsumo encontrada = consultarSolicitud(indice);
        if (encontrada == null || nuevoEstado == null) {
            return false;
        }
        if (encontrada.setEstado(nuevoEstado)) {
            encontrada.setFechaSolicitud(new Date());
            return true;
        }
        return false;
    }

    /** Cambia el estado de la solicitud indicada. */
    public boolean actualizarEstadoSolicitud(SolicitudConsumo solicitud, EstadoSolicitud nuevoEstado) {
        if (solicitud == null || nuevoEstado == null) return false;
        for (int i = 0; i < solicitudes.length; i++) {
            if (solicitudes[i] != null && solicitudes[i].equals(solicitud)) {
                return actualizarEstadoSolicitud(i, nuevoEstado);
            }
        }
        return false;

    }

    // Eliminar

    /**
     * Elimina la solicitud de la posición indicada y la devuelve.
     * Construye un arreglo nuevo de tamaño exacto, sin dejar huecos.
     *
     * @return la solicitud eliminada o null si el índice es inválido
     */
    public SolicitudConsumo eliminarSolicitud(int indice) {
        if (indice < 0 || indice >= solicitudes.length) {
            return null;
        }
        SolicitudConsumo eliminada = solicitudes[indice];
        SolicitudConsumo[] nuevo = new SolicitudConsumo[solicitudes.length - 1];
        for (int i = 0, j = 0; i < solicitudes.length; i++) {
            if (i != indice) {
                nuevo[j++] = solicitudes[i];
            }
        }
        solicitudes = nuevo;
        return eliminada;
    }

    /** Elimina la solicitud indicada (buscándola con equals). Devuelve true si se eliminó. */
    public boolean eliminarSolicitud(SolicitudConsumo solicitud) {
        if (solicitud == null) return false;
        for (int i = 0; i < solicitudes.length; i++) {
            if (solicitudes[i] != null && solicitudes[i].equals(solicitud)) {
                eliminarSolicitud(i);
                return true;
            }
        }
        return false;
    }

    // MÉTODOS SOBRESCRITOS

    /** Dos usuarios son iguales si tienen el mismo nombre completo y la misma cuenta. */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Usuario u)) {
            return false;
        }
        return Objects.equals(this.nombreCompleto, u.nombreCompleto)
                && Objects.equals(this.cuenta, u.cuenta);
    }

    /** Genera el hash con los mismos atributos que usa equals(). */
    @Override
    public int hashCode() {
        return Objects.hash(nombreCompleto, cuenta);
    }

    /** Devuelve el id y el nombre del usuario en formato de texto. */
    @Override
    public String toString() {
        return "Id: " + this.getIdUsuario() + ", Nombre: " + this.getNombreCompleto();
    }
}