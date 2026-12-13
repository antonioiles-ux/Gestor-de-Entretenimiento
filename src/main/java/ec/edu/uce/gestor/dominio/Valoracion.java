package ec.edu.uce.gestor.dominio;

import java.util.Objects;

/**
 * Calificación de 1 a 5 estrellas que da un usuario a un contenido.
 * Tiene Asociación 1 a 1 con el Usuario que la dio, el Contenido valorado y la SolicitudConsumo,
 * y pertenece al arreglo interno de Contenido por Composición 1 a muchos.
 */
public class Valoracion {

    // ATRIBUTOS
    private int idValoracion;
    private int calificacion;
    private String fechaValoracion;

    private Usuario usuario;
    private Contenido contenido;
    private SolicitudConsumo solicitudConsumo;

    // CONSTRUCTORES

    /** Constructor por defecto. */
    public Valoracion() {
        this(0, 1, "sin fecha");
    }

    /** Crea una valoración con sus datos básicos, sin usuario ni contenido asociados. */
    public Valoracion(int idValoracion, int calificacion, String fechaValoracion) {
        this.idValoracion = idValoracion;
        this.calificacion = calificacion;
        this.fechaValoracion = fechaValoracion;
    }

    /** Crea una valoración con sus datos básicos y la asocia con el usuario que la dio y el contenido valorado. */
    public Valoracion(int idValoracion, int calificacion, String fechaValoracion,
                      Usuario usuario, Contenido contenido) {
        this(idValoracion, calificacion, fechaValoracion);
        this.usuario = usuario;
        this.contenido = contenido;
    }

    // GETTERS Y SETTERS

    /** Devuelve el id de la valoración. */
    public int getIdValoracion() {
        return idValoracion;
    }

    /** Asigna el id solo si es mayor que 0. */
    public boolean setIdValoracion(int idValoracion) {
        if (idValoracion <= 0) {
            return false;
        }
        this.idValoracion = idValoracion;
        return true;
    }

    /** Devuelve la calificación (de 1 a 5). */
    public int getCalificacion() {
        return calificacion;
    }

    /** Asigna la calificación solo si está entre 1 y 5. */
    public boolean setCalificacion(int calificacion) {
        if (calificacion < 1 || calificacion > 5) {
            return false;
        }
        this.calificacion = calificacion;
        return true;
    }

    /** Devuelve la fecha en que se hizo la valoración. */
    public String getFechaValoracion() {
        return fechaValoracion;
    }

    /** Asigna la fecha solo si no es null ni está vacía. */
    public boolean setFechaValoracion(String fechaValoracion) {
        if (fechaValoracion == null || fechaValoracion.equals("")) {
            return false;
        }
        this.fechaValoracion = fechaValoracion;
        return true;
    }

    /** Devuelve el usuario que dio la valoración. */
    public Usuario getUsuario() {
        return usuario;
    }

    /** Asigna el usuario que dio la valoración. */
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    /** Devuelve el contenido que fue valorado. */
    public Contenido getContenido() {
        return contenido;
    }

    /** Asigna el contenido que fue valorado. */
    public void setContenido(Contenido contenido) {
        this.contenido = contenido;
    }

    /** Devuelve la solicitud de consumo asociada a la valoración. */
    public SolicitudConsumo getSolicitudConsumo() {
        return solicitudConsumo;
    }

    /** Asigna la solicitud de consumo asociada a la valoración. */
    public void setSolicitudConsumo(SolicitudConsumo solicitudConsumo) {
        this.solicitudConsumo = solicitudConsumo;
    }

    // OTROS MÉTODOS

    /** Indica si esta valoración tiene una calificación mayor que la otra. Devuelve false si la otra es null. */
    public boolean esMejorQue(Valoracion otraValoracion) {
        if (otraValoracion == null) {
            return false;
        }
        return this.calificacion > otraValoracion.calificacion;
    }

    // MÉTODOS SOBRESCRITOS

    /** Devuelve el id, la calificación y la fecha de la valoración en formato de texto. */
    @Override
    public String toString() {
        return "Id valoracion: " + this.getIdValoracion() + ", Calificacion: " + this.getCalificacion() +
                ", Fecha de valoracion: " + this.getFechaValoracion();
    }

    /** Dos valoraciones son iguales si tienen el mismo id . */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Valoracion v)) {
            return false;
        }
        return this.idValoracion == v.idValoracion;
    }

    /** Genera el hash con los mismos atributos que usa equals(). */
    @Override
    public int hashCode() {
        return Objects.hash(idValoracion, calificacion);
    }
}