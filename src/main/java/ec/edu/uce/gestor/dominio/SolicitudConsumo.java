package ec.edu.uce.gestor.dominio;

import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

/**
 * Representa una solicitud de consumo hecha por un usuario.
 * - Tiene Asociación 1 a 1 con el Usuario solicitante.
 * - Tiene Agregación 1 a muchos con Contenido mediante un arreglo: los contenidos existen en el catálogo
 *   aunque la solicitud se borre.
 */
public class SolicitudConsumo {

    private int idSolicitud;
    private String estado;
    private Date fechaSolicitud;
    private String tipoContenido;

    // RELACIÓN: ASOCIACIÓN (Usuario que realiza la solicitud)
    private Usuario solicitante;

    // RELACIÓN: AGREGACIÓN (Contenidos del catálogo incluidos en la solicitud; existen independientemente)
    private Contenido[] contenidos;
    private int cantidadContenidos;

    public SolicitudConsumo() {
        this(0, "Pendiente", new Date(), "Sin asignar");
    }


    public SolicitudConsumo(int idSolicitud, String estado, Date fechaSolicitud, String tipoContenido) {
        this.idSolicitud = idSolicitud;
        this.estado = estado;
        this.fechaSolicitud = fechaSolicitud;
        this.tipoContenido = tipoContenido;
        this.solicitante = null;
        this.contenidos = new Contenido[20];
        this.cantidadContenidos = 0;
    }

    // Constructor sobrecargado con Asociación
    public SolicitudConsumo(int idSolicitud, String estado, Date fechaSolicitud, String tipoContenido, Usuario solicitante) {
        this(idSolicitud, estado, fechaSolicitud, tipoContenido);
        this.solicitante = solicitante;
    }

    public int getIdSolicitud() {
        return idSolicitud;
    }

    public boolean setIdSolicitud(int idSolicitud) {
        if (idSolicitud > 0) {
            this.idSolicitud = idSolicitud;
            return true;
        }
        return false;
    }

    public String getEstado() {
        return estado;
    }

    public boolean setEstado(String estado) {
        if (estado == null || estado.matches(".*\\d.*")) {
            return false;
        }
        this.estado = estado;
        return true;
    }

    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    public boolean setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
        return true;
    }

    public String getTipoContenido() {
        return tipoContenido;
    }

    public boolean setTipoContenido(String tipoContenido) {
        if (tipoContenido == null || !tipoContenido.matches("[a-zA-ZáéíóÁÉÍÓúñÑ ]+")) {
            return false;
        }
        this.tipoContenido = tipoContenido;
        return true;
    }

    @Override
    public String toString() {
        return "id: " + this.getIdSolicitud() + "Estado: " + this.getEstado() + "Fecha: " + this.getFechaSolicitud() + "Tipo de contenido:" + this.getTipoContenido();
    }

    // --- SOBRECARGA DE MÉTODOS (incluye referencia de objeto) ---
    public boolean actualizarEstado(String nuevoEstado) {
        return setEstado(nuevoEstado);
    }

    public boolean actualizarEstado(String nuevoEstado, Date nuevaFecha) {
        return setEstado(nuevoEstado) && setFechaSolicitud(nuevaFecha);
    }

    public boolean tieneMismoTipoContenido(SolicitudConsumo otraSolicitud) {
        if (otraSolicitud == null || this.tipoContenido == null) {
            return false;
        }
        return this.tipoContenido.equalsIgnoreCase(otraSolicitud.tipoContenido);
    }


    public Usuario getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Usuario solicitante) {
        this.solicitante = solicitante;
    }

    private boolean esContenidoDuplicado(Contenido contenido) {

        for (int i = 0; i < cantidadContenidos; i++) {

            if (contenidos[i].getIdContenido() == contenido.getIdContenido()) {
                return true;
            }

            if (contenidos[i].getTitulo().equalsIgnoreCase(contenido.getTitulo()) && contenidos[i].getAutor().equalsIgnoreCase(contenido.getAutor())) {
                return true;
            }
        }

        return false;
    }


    // =========================================================================
    // AGREGACIÓN: GESTIÓN DE CONTENIDOS EN LA SOLICITUD (Contenido[])
    // =========================================================================

    private int buscarIndiceContenido(String titulo, String autor) {
        if (titulo == null || autor == null) {
            return -1;
        }
        for (int i = 0; i < cantidadContenidos; i++) {
            if (contenidos[i].getTitulo().equalsIgnoreCase(titulo)
                    && contenidos[i].getAutor().equalsIgnoreCase(autor)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Adjunta un contenido del catálogo a esta solicitud si no está repetido.
     * Si el arreglo está lleno, lo agranda automáticamente con Arrays.copyOf.
     */
    public boolean agregarContenido(Contenido contenido) {
        if (contenido == null || esContenidoDuplicado(contenido)) {
            return false;
        }
        if (cantidadContenidos == contenidos.length) {
            contenidos = Arrays.copyOf(contenidos, cantidadContenidos + 1);
        }
        contenidos[cantidadContenidos] = contenido;
        cantidadContenidos++;
        return true;
    }

    /**
     * Busca un contenido adjunto por su título y autor (atributos del negocio).
     */
    public Contenido buscarContenido(String titulo, String autor) {
        int indice = buscarIndiceContenido(titulo, autor);
        return (indice != -1) ? contenidos[indice] : null;
    }

    /**
     * Devuelve el contenido ubicado en la posición indicada dentro de la solicitud.
     */
    public Contenido buscarContenidoPorPosicion(int posicion) {
        if (posicion < 0 || posicion >= cantidadContenidos) {
            return null;
        }
        return contenidos[posicion];
    }

    /**
     * Busca un contenido por título y autor y lo reemplaza por otro contenido del catálogo.
     */
    public boolean reemplazarContenido(String titulo, String autor, Contenido nuevoContenido) {
        return editarContenidoPorPosicion(buscarIndiceContenido(titulo, autor), nuevoContenido);
    }

    /**
     * Reemplaza el contenido ubicado en la posición indicada por uno nuevo.
     */
    public boolean editarContenidoPorPosicion(int posicion, Contenido nuevoContenido) {
        if (nuevoContenido == null || posicion < 0 || posicion >= cantidadContenidos) {
            return false;
        }
        contenidos[posicion] = nuevoContenido;
        return true;
    }

    /**
     * Quita un contenido de la solicitud por título y autor, corre los demás a la izquierda
     * y recorta el arreglo con Arrays.copyOf.
     */
    public boolean eliminarContenido(String titulo, String autor) {
        int i = buscarIndiceContenido(titulo, autor);
        if (i == -1) {
            return false;
        }
        for (int j = i; j < cantidadContenidos - 1; j++) {
            contenidos[j] = contenidos[j + 1];
        }
        cantidadContenidos--;
        contenidos = Arrays.copyOf(contenidos, cantidadContenidos);
        return true;
    }

    public void visualizarContenido() {
        for (Contenido contenido : listarContenidos()) {
            System.out.println(contenido);
        }
    }

    /**
     * Devuelve una copia limpia del arreglo con solo los contenidos adjuntos usando Arrays.copyOf.
     */
    public Contenido[] listarContenidos() {
        return Arrays.copyOf(contenidos, cantidadContenidos);
    }

    public int getCantidadContenidos() {
        return cantidadContenidos;
    }


    // --- EQUALS Y HASHCODE ---
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof SolicitudConsumo s)) {
            return false;
        }
        return this.idSolicitud == s.idSolicitud
                && Objects.equals(this.tipoContenido, s.tipoContenido);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSolicitud, tipoContenido);
    }
}