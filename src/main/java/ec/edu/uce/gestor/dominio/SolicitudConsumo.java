package ec.edu.uce.gestor.dominio;

import java.util.Arrays;
import java.util.Date;
import java.util.Objects;
import ec.edu.uce.gestor.Enum.EstadoSolicitud;
import ec.edu.uce.gestor.Enum.TipoContenido;
import ec.edu.uce.gestor.Interface.GestionableContenido;

/**
 * Representa una solicitud de consumo hecha por un usuario.
 */

public class SolicitudConsumo implements GestionableContenido {

    // CONSTANTE (arriba junto a los atributos)
    public static final String TITULO_NO_ESPECIFICADO = "Sin título especificado";

    // NUEVO ATRIBUTO
    private String tituloSolicitado;

    // FINAL: el id se asigna una sola vez, al crear la solicitud
    private final int idSolicitud;
    private Date fechaSolicitud;
    private EstadoSolicitud estado;
    private TipoContenido tipoContenido;

    private Usuario solicitante;

    private Contenido[] catalogo;
    private int cantidadContenidos;

    /** Constructor por defecto. */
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
        this.catalogo = new Contenido[20];
        this.cantidadContenidos = 0;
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

    //CRUD
    /**
     * Verifica si ya existe un contenido igual en esta solicitud
     * (según equals() o con el mismo título y autor, sin distinguir mayúsculas).
     */
    public boolean existeContenido(Contenido contenido) {
        if (contenido == null) {
            return false;
        }
        for (int i = 0; i < cantidadContenidos; i++) {
            if (catalogo[i].equals(contenido)) {
                return true;
            }
            if (catalogo[i].getTitulo().equalsIgnoreCase(contenido.getTitulo())
                    && catalogo[i].getAutor().equalsIgnoreCase(contenido.getAutor())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Adjunta un contenido del catálogo a esta solicitud si no está repetido.
     * Si el arreglo está lleno, lo agranda automáticamente con Arrays.copyOf.
     *
     * @return true si se agregó, false si es null o ya existe
     */
    public boolean agregarContenido(Contenido contenido) {
        if (contenido == null || existeContenido(contenido)) {
            return false;
        }

        if (cantidadContenidos == catalogo.length) {
            catalogo = Arrays.copyOf(catalogo, cantidadContenidos + 1);
        }
        catalogo[cantidadContenidos] = contenido;
        cantidadContenidos++;
        return true;
    }


    /** Devuelve el contenido en la posición indicada (desde 0) o null si está fuera de rango. */
    public Contenido consultarContenido(int indice) {
        if (indice >= 0 && indice < cantidadContenidos) {
            return catalogo[indice];
        }
        return null;
    }

    /**
     * Busca un contenido adjunto por su título y autor (atributos del negocio).
     */
    public Contenido consultarContenido(Contenido buscado) {
        if (buscado == null) {
            return null;
        }
        for (Contenido c : catalogo) {
            if (c != null && c.equals(buscado)) {
                return c;
            }
        }
        return null;
    }

    /**
     * Busca un contenido por título y autor y lo reemplaza por otro contenido del catálogo.
     */
    public boolean editarContenido(Contenido actual, Contenido nuevoContenido) {
        if (actual == null || nuevoContenido == null) {
            return false;
        }
        for (int i = 0; i < cantidadContenidos; i++) {
            if (catalogo[i] != null && catalogo[i].equals(actual)) {
                return editarContenido(i, nuevoContenido);
            }
        }
        return false;
    }


    /**
     * Reemplaza el contenido ubicado en la posición indicada por uno nuevo.
     */
    public boolean editarContenido(int indice, Contenido nuevoContenido) {
        if (indice < 0 || indice >= cantidadContenidos || nuevoContenido == null) {
            return false;
        }
        if (!catalogo[indice].equals(nuevoContenido)
                && existeContenido(nuevoContenido)) {
            return false;
        }
        catalogo[indice] = nuevoContenido;
        return true;
    }

    /**
     * Quita de la solicitud el contenido de la posición indicada y lo devuelve.
     * Construye un arreglo nuevo de tamaño exacto, sin dejar huecos.
     *
     * @return el contenido eliminado o null si el índice es inválido
     */
    public Contenido eliminarContenido(int indice) {
        if (indice < 0 || indice >= cantidadContenidos) {
            return null;
        }
        Contenido eliminado = catalogo[indice];
        Contenido[] nuevo = new Contenido[cantidadContenidos - 1];
        for (int i = 0, j = 0; i < cantidadContenidos; i++) {
            if (i != indice) {
                nuevo[j++] = catalogo[i];
            }
        }
        catalogo = nuevo;
        cantidadContenidos--;
        return eliminado;
    }

    /** Quita de la solicitud el contenido indicado (buscándolo con equals). Devuelve true si se eliminó. */
    public boolean eliminarContenido(Contenido contenido) {
        if (contenido == null) {
            return false;
        }
        for (int i = 0; i < cantidadContenidos; i++) {
            if (catalogo[i] != null && catalogo[i].equals(contenido)) {
                eliminarContenido(i);
                return true;
            }
        }
        return false;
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
