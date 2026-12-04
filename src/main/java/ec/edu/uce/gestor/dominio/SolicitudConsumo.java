package ec.edu.uce.gestor.dominio;

import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

/**
 * Solicitud de consumo realizada por un {@link Usuario}.
 * <p>Representa <b>Asociación (1 a 1)</b> con {@link Usuario} ({@code solicitante})
 * y <b>Agregación (1 a muchos)</b> con {@link Contenido} mediante un arreglo redimensionable con {@code Arrays.copyOf}.</p>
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
     * Agrega un contenido a la solicitud, redimensionando el arreglo con {@code Arrays.copyOf} si está lleno.
     *
     * @param contenido contenido del catálogo a adjuntar
     * @return {@code true} si se agregó; {@code false} si es nulo o duplicado
     */
    public boolean agregarContenido(Contenido contenido) {
        if (contenido == null || esContenidoDuplicado(contenido)) {
            return false;
        }
        if (cantidadContenidos == contenidos.length) {
            contenidos = Arrays.copyOf(contenidos, contenidos.length + 1);
        }
        contenidos[cantidadContenidos++] = contenido;
        return true;
    }

    /**
     * Busca un contenido dentro de la solicitud por título y autor.
     *
     * @param titulo título del contenido
     * @param autor autor del contenido
     * @return el contenido encontrado o {@code null}
     */
    public Contenido buscarContenido(String titulo, String autor) {
        int indice = buscarIndiceContenido(titulo, autor);
        return (indice != -1) ? contenidos[indice] : null;
    }

    /**
     * Devuelve un contenido de la solicitud por su posición en el arreglo.
     *
     * @param posicion índice en base 0
     * @return el contenido en esa posición o {@code null} si el índice es inválido
     */
    public Contenido buscarContenidoPorPosicion(int posicion) {
        if (posicion < 0 || posicion >= cantidadContenidos) {
            return null;
        }
        return contenidos[posicion];
    }

    /**
     * Reemplaza un contenido buscado por título y autor.
     *
     * @param titulo título actual
     * @param autor autor actual
     * @param nuevoContenido nuevo contenido
     * @return {@code true} si se reemplazó
     */
    public boolean reemplazarContenido(String titulo, String autor, Contenido nuevoContenido) {
        return editarContenidoPorPosicion(buscarIndiceContenido(titulo, autor), nuevoContenido);
    }

    /**
     * Reemplaza el contenido ubicado en la posición indicada.
     *
     * @param posicion índice en base 0
     * @param nuevoContenido nuevo contenido
     * @return {@code true} si se reemplazó
     */
    public boolean editarContenidoPorPosicion(int posicion, Contenido nuevoContenido) {
        if (nuevoContenido == null || posicion < 0 || posicion >= cantidadContenidos) {
            return false;
        }
        contenidos[posicion] = nuevoContenido;
        return true;
    }

    /**
     * Elimina un contenido desplazando elementos y redimensionando con {@code Arrays.copyOf}.
     *
     * @param titulo título del contenido
     * @param autor autor del contenido
     * @return {@code true} si se eliminó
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
     * Lista los contenidos de la solicitud usando {@code Arrays.copyOf}.
     *
     * @return copia del arreglo de contenidos activos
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