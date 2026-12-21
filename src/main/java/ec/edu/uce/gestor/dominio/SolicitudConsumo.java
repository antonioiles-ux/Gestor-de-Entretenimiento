package ec.edu.uce.gestor.dominio;

import java.util.Date;
import java.util.Objects;
import ec.edu.uce.gestor.Enum.EstadoSolicitud;
import ec.edu.uce.gestor.Enum.TipoContenido;

/**
 * Representa una solicitud de consumo hecha por un usuario.
 */

public class SolicitudConsumo {

    // CONSTANTE (arriba junto a los atributos)
    public static final String TITULO_NO_ESPECIFICADO = "Sin título especificado";

    // NUEVO ATRIBUTO
    private String tituloSolicitado;

    // FINAL: el id se asigna una sola vez, al crear la solicitud
    private final int idSolicitud;
    private Date fechaSolicitud;
    private EstadoSolicitud estado;
    private TipoContenido tipoContenido;
    private Contenido contenido;
    private Usuario solicitante;
    /** Constructor por defecto. */

    public Contenido getContenido() {
        return contenido;
    }

    public void setContenido(Contenido contenido) {
        this.contenido = contenido;
    }

    public SolicitudConsumo() {
        this(0, EstadoSolicitud.PENDIENTE, new Date(), TipoContenido.SIN_ASIGNAR, TITULO_NO_ESPECIFICADO);
    }

    /** Constructor existente (mantiene compatibilidad con todo tu código actual). */
    public SolicitudConsumo(int idSolicitud, EstadoSolicitud estado, Date fechaSolicitud, TipoContenido tipoContenido) {
        this(idSolicitud, estado, fechaSolicitud, tipoContenido, TITULO_NO_ESPECIFICADO);
    }

    /** Nuevo constructor sobrecargado con título solicitado. */
    public SolicitudConsumo(int idSolicitud, EstadoSolicitud estado, Date fechaSolicitud,
                            TipoContenido tipoContenido, String tituloSolicitado) {
        this.idSolicitud = idSolicitud;
        this.estado = (estado != null) ? estado : EstadoSolicitud.PENDIENTE;
        this.fechaSolicitud = fechaSolicitud;
        this.tipoContenido = (tipoContenido != null) ? tipoContenido : TipoContenido.SIN_ASIGNAR;
        this.tituloSolicitado = (tituloSolicitado != null && !tituloSolicitado.trim().isEmpty())
                ? tituloSolicitado.trim() : TITULO_NO_ESPECIFICADO;
        this.solicitante = null;
    }

    /** Constructor con solicitante. */
    public SolicitudConsumo(int idSolicitud, EstadoSolicitud estado, Date fechaSolicitud,
                            TipoContenido tipoContenido, Usuario solicitante) {
        this(idSolicitud, estado, fechaSolicitud, tipoContenido, TITULO_NO_ESPECIFICADO);
        this.solicitante = solicitante;
    }


    public String getTituloSolicitado() {
        return tituloSolicitado;
    }

    public boolean setTituloSolicitado(String tituloSolicitado) {
        if (!ec.edu.uce.gestor.Util.Validaciones.validarTextoConLetras(tituloSolicitado)) {
            return false;
        }
        this.tituloSolicitado = tituloSolicitado.trim();
        return true;
    }


    /** Devuelve el id de la solicitud. */
    public int getIdSolicitud() {
        return idSolicitud;
    }


    public EstadoSolicitud getEstado() {
        return estado;
    }

    /** Devuelve el estado de la solicitud. */
    public boolean setEstado(EstadoSolicitud estado) {
        if (estado == null) return false;
        this.estado = estado;
        return true;
    }

    /** Devuelve el tipo de contenido solicitado. */
    public TipoContenido getTipoContenido() {
        return tipoContenido;
    }

    /** Asigna el tipo de contenido solo si contiene únicamente letras y espacios. */
    public boolean setTipoContenido(TipoContenido tipoContenido) {
        if (tipoContenido == null) return false;
        this.tipoContenido = tipoContenido;
        return true;
    }


    /** Devuelve la fecha en que se hizo la solicitud. */
    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    /** Asigna la fecha de la solicitud. */
    public boolean setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
        return true;
    }

    // --- SOBRECARGA DE MÉTODOS (incluye referencia de objeto) ---

    /** Cambia el estado de la solicitud. Devuelve false si el estado no es válido. */
    public boolean actualizarEstado(EstadoSolicitud nuevoEstado) {
        return setEstado(nuevoEstado);
    }



    /** Cambia el estado y la fecha de la solicitud. Devuelve false si el estado no es válido. */
    public boolean actualizarEstado(EstadoSolicitud nuevoEstado, Date nuevaFecha) {
        return setEstado(nuevoEstado) && setFechaSolicitud(nuevaFecha);
    }

    /** Indica si esta solicitud y la otra piden el mismo tipo de contenido (sin distinguir mayúsculas). */
    public boolean tieneMismoTipoContenido(SolicitudConsumo otraSolicitud) {
        if (otraSolicitud == null || this.tipoContenido == null) {
            return false;
        }
        return this.tipoContenido == otraSolicitud.tipoContenido;
    }


    /** Devuelve el usuario que realizó la solicitud. */
    public Usuario getSolicitante() {
        return solicitante;
    }

    /** Asigna el usuario que realiza la solicitud. */
    public void setSolicitante(Usuario solicitante) {
        this.solicitante = solicitante;
    }

    @Override
    public String toString() {
        return "ID: " + this.getIdSolicitud()
                + " | Título: " + this.getTituloSolicitado()
                + " | Tipo: " + this.getTipoContenido()
                + " | Estado: " + this.getEstado()
                + " | Fecha: " + this.getFechaSolicitud();
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof SolicitudConsumo s)) {
            return false;
        }
        return Objects.equals(this.tipoContenido, s.tipoContenido)
                && Objects.equals(this.tituloSolicitado.toLowerCase(), s.tituloSolicitado.toLowerCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(tipoContenido, tituloSolicitado.toLowerCase());
    }

}
