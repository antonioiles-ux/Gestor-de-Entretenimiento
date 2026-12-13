package ec.edu.uce.gestor.dominio;

import ec.edu.uce.gestor.Util.Validaciones;
import java.util.Objects;

/**
 * Comentario escrito por un usuario sobre un contenido.
 * Tiene Asociación 1 a 1 con el Usuario que la escribió y con el Contenido opinado,
 * y vive dentro de Contenido en un arreglo por Composición 1 a muchos.
 */
public class Opinion {

    //CONSTANTE
    public static final String SIN_FECHA_EDICION = "Sin fecha de edicion";

    // ATRIBUTOS
    private int idOpinion;
    private String comentario;
    private String fechaRegistroOp;
    private String fechaEdicion;

    private Usuario usuario;
    private Contenido contenido;

    // CONSTRUCTORES

    /** Constructor por defecto. */
    public Opinion() {
        this(0, "sin comentario", "sin fecha de registro", SIN_FECHA_EDICION);
    }

    /** Crea una opinión con sus datos básicos, sin usuario ni contenido asociados. */
    public Opinion(int idOpinion, String comentario, String fechaRegistroOp, String fechaEdicion) {
        this.idOpinion = idOpinion;
        this.comentario = comentario;
        this.fechaRegistroOp = fechaRegistroOp;
        this.fechaEdicion = fechaEdicion;
    }

    /** Crea una opinión con sus datos básicos y la asocia con el usuario que la escribió y el contenido opinado. */
    public Opinion(int idOpinion, String comentario, String fechaRegistroOp, String fechaEdicion,
                   Usuario usuario, Contenido contenido) {
        this(idOpinion, comentario, fechaRegistroOp, fechaEdicion);
        this.usuario = usuario;
        this.contenido = contenido;
    }

    // GETTERS Y SETTERS

    /** Devuelve el id de la opinión. */
    public int getIdOpinion() {
        return idOpinion;
    }

    /** Asigna el id solo si es mayor que 0. */
    public boolean setIdOpinion(int idOpinion) {
        if (idOpinion <= 0) {
            return false;
        }
        this.idOpinion = idOpinion;
        return true;
    }

    /** Devuelve el texto del comentario. */
    public String getComentario() {
        return comentario;
    }

    /** Asigna el comentario solo si no es null ni está vacío. */
    public boolean setComentario(String comentario) {
        if (comentario == null || comentario.trim().isEmpty()) {
            return false;
        }
        this.comentario = comentario;
        return true;
    }

    /** Devuelve la fecha en que se registró la opinión. */
    public String getFechaRegistroOp() {
        return fechaRegistroOp;
    }

    /** Asigna la fecha de registro solo si tiene un formato de fecha válido. */
    public boolean setFechaRegistro(String fechaRegistroOp) {
        if (!Validaciones.validarFecha(fechaRegistroOp)) {
            return false;
        }
        this.fechaRegistroOp = fechaRegistroOp;
        return true;
    }

    /** Devuelve la fecha de la última edición de la opinión. */
    public String getFechaEdicion() {
        return fechaEdicion;
    }

    /** Asigna la fecha de edición solo si tiene un formato de fecha válido. */
    public boolean setFechaEdicion(String fechaEdicion) {
        if (!Validaciones.validarFecha(fechaEdicion)) {
            return false;
        }
        this.fechaEdicion = fechaEdicion;
        return true;
    }

    /** Devuelve el usuario que escribió la opinión. */
    public Usuario getUsuario() {
        return usuario;
    }

    /** Asigna el usuario que escribió la opinión. */
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    /** Devuelve el contenido sobre el que se escribió la opinión. */
    public Contenido getContenido() {
        return contenido;
    }

    /** Asigna el contenido sobre el que se escribió la opinión. */
    public void setContenido(Contenido contenido) {
        this.contenido = contenido;
    }

    // OTROS MÉTODOS

    /** Copia el comentario de otra opinión en esta. Devuelve false si la otra es null o su comentario no es válido. */
    public boolean copiarDesde(Opinion otraOpinion) {
        if (otraOpinion == null) {
            return false;
        }
        return setComentario(otraOpinion.comentario);
    }

    // MÉTODOS SOBRESCRITOS

    /** Devuelve el id, el comentario y las fechas de la opinión en formato de texto. */
    @Override
    public String toString() {
        return "ID OPINION:" + this.getIdOpinion() + "  Comentario:" + this.getComentario()
                + "  Fecha de Registro:" + this.getFechaRegistroOp() + "  Fecha de Edicion:" + this.getFechaEdicion();
    }

    /** Dos opiniones son iguales si tienen el mismo id y el mismo comentario. */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Opinion o)) {
            return false;
        }
        return this.idOpinion == o.idOpinion
                && Objects.equals(this.comentario, o.comentario);
    }

    /** Genera el hash con los mismos atributos que usa equals(). */
    @Override
    public int hashCode() {
        return Objects.hash(idOpinion, comentario);
    }
}