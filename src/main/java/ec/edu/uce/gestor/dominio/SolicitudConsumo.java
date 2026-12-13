package ec.edu.uce.gestor.dominio;

import ec.edu.uce.gestor.Enum.EstadoSolicitud;
import ec.edu.uce.gestor.Enum.TipoContenido;

import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

/**
 * Representa una solicitud de consumo hecha por un usuario.
 * - Tiene Asociación 1 a 1 con el Usuario solicitante.
 * - Tiene Agregación 1 a muchos con Contenido mediante un arreglo: los contenidos existen en el catálogo aunque la solicitud se borre.
 */

public class SolicitudConsumo {

    private int idSolicitud;
    private Date fechaSolicitud;
    private EstadoSolicitud estado;
    private TipoContenido tipoContenido;

    // RELACIÓN: ASOCIACIÓN (Usuario que realiza la solicitud)
    private Usuario solicitante;

    // RELACIÓN: AGREGACIÓN (Contenidos del catálogo incluidos en la solicitud; existen independientemente)
    private Contenido[] catalogo;
    private int cantidadContenidos;

    public SolicitudConsumo() {
        this(0, EstadoSolicitud.PENDIENTE, new Date(), TipoContenido.SIN_ASIGNAR);
    }

    public SolicitudConsumo(int idSolicitud, EstadoSolicitud estado, Date fechaSolicitud, TipoContenido tipoContenido) {
        this.idSolicitud = idSolicitud;
        this.estado = (estado != null) ? estado : EstadoSolicitud.PENDIENTE;
        this.fechaSolicitud = fechaSolicitud;
        this.tipoContenido = (tipoContenido != null) ? tipoContenido : TipoContenido.SIN_ASIGNAR;
        this.solicitante = null;
        this.catalogo = new Contenido[20];
        this.cantidadContenidos = 0;
    }

    // Constructor sobrecargado con Asociación
    // Constructor sobrecargado con Asociación

    public SolicitudConsumo(int idSolicitud, EstadoSolicitud estado, Date fechaSolicitud, TipoContenido tipoContenido, Usuario solicitante) {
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

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public boolean setEstado(EstadoSolicitud estado) {
        if (estado == null) {
            return false;
        }
        this.estado = estado;
        return true;
    }

    public TipoContenido getTipoContenido() {
        return tipoContenido;
    }

    public boolean setTipoContenido(TipoContenido tipoContenido) {
        if (tipoContenido == null) {
            return false;
        }
        this.tipoContenido = tipoContenido;
        return true;
    }

    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    public boolean setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
        return true;
    }

    @Override
    public String toString() {
        return "id: " + this.getIdSolicitud() + "Estado: " + this.getEstado() + "Fecha: " + this.getFechaSolicitud() + "Tipo de contenido:" + this.getTipoContenido();
    }

    // --- SOBRECARGA DE MÉTODOS (incluye referencia de objeto) ---

    public boolean tieneMismoTipoContenido(SolicitudConsumo otraSolicitud) {
        if (otraSolicitud == null || this.tipoContenido == null) {
            return false;
        }
        return this.tipoContenido == otraSolicitud.tipoContenido;
    }

    public boolean actualizarEstado(EstadoSolicitud nuevoEstado) {
        return setEstado(nuevoEstado);
    }

    public boolean actualizarEstado(EstadoSolicitud nuevoEstado, Date nuevaFecha) {
        return setEstado(nuevoEstado) && setFechaSolicitud(nuevaFecha);
    }


    public Usuario getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Usuario solicitante) {
        this.solicitante = solicitante;
    }


    // AGREGACIÓN: GESTIÓN DE CONTENIDOS(Contenido[]) EN LA SOLICITUD

    /**
     * Adjunta un contenido del catálogo a esta solicitud si no está repetido.
     * Si el arreglo está lleno, lo agranda automáticamente con Arrays.copyOf.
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
     * Quita un contenido de la solicitud por título y autor, corre los demás a la izquierda
     * y recorta el arreglo con Arrays.copyOf.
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

    public void visualizarContenido() {
        for (Contenido contenido : listarContenidos()) {
            System.out.println(contenido);
        }
    }

    /**
     * Devuelve una copia limpia del arreglo con solo los contenidos adjuntos usando Arrays.copyOf.
     */
    public Contenido[] listarContenidos() {
        return Arrays.copyOf(catalogo, cantidadContenidos);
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
