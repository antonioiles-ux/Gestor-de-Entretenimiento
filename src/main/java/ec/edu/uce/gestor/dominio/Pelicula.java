package ec.edu.uce.gestor.dominio;

import ec.edu.uce.gestor.Enum.ClasificacionEdad;

import java.util.Date;
import java.util.Objects;

/**
 * Representa una película del catálogo.
 * Hereda de Contenido y redefine el tiempo de consumo devolviendo su duración en minutos.
 */
public class Pelicula extends Contenido {
    private int duracion;
    private ClasificacionEdad clasificacion;

    public Pelicula() {
        this(0, "sin titulo", "sin autor", "sin genero", null, 0, ClasificacionEdad.SIN_CLASIFICACION);
    }

    public Pelicula(int idContenido, String titulo, String autor, String genero, Date fechaPublicacion, int duracion, ClasificacionEdad clasificacion) {
        super(idContenido, titulo, autor, genero, fechaPublicacion);
        this.duracion = duracion;
        this.clasificacion = (clasificacion != null) ? clasificacion : ClasificacionEdad.SIN_CLASIFICACION;
    }

    public int getDuracion(){
        return duracion;
    }

    public boolean setDuracion(int duracion){
        if (duracion <= 0){
            return false;
        }
        this.duracion = duracion;
        return true;
    }

    public ClasificacionEdad getClasificacion() {
        return clasificacion;
    }

    public boolean setClasificacion(ClasificacionEdad clasificacion) {
        if (clasificacion == null) {
            return false;
        }
        this.clasificacion = clasificacion;
        return true;
    }

    @Override
    public String toString() {
        return super.toString() + ", Duracion: " + this.getDuracion() + ", Clasificacion: " + this.getClasificacion() + ", ";
    }

    /**
     * Sobreescritura: devuelve directamente la duración de la película en minutos.
     */
    @Override
    public int calcularTiempoConsumo() {
        return this.duracion;
    }

    /**
     * Sobrecarga: calcula el tiempo total multiplicando la duración por las veces que se ve la película.
     */
    public int calcularTiempoConsumo(int repeticiones) {
        if (repeticiones <= 0) {
            return 0;
        }
        return this.duracion * repeticiones;
    }

    public boolean tieneMismaClasificacion(Pelicula otraPelicula) {
        if (otraPelicula == null || this.clasificacion == null) {
            return false;
        }
        return this.clasificacion == otraPelicula.clasificacion;
    }

    // --- EQUALS Y HASHCODE ---
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Pelicula p)) {
            return false;
        }
        return super.equals(p);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode());
    }
}