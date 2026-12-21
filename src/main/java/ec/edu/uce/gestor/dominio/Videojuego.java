package ec.edu.uce.gestor.dominio;

import java.util.Date;

import ec.edu.uce.gestor.Enum.ClasificacionEdad;
import ec.edu.uce.gestor.Util.Validaciones;
import java.util.Objects;

/**
 * Representa un videojuego del catálogo.
 * Hereda de Contenido y adapta el tiempo de consumo a juegos (sobreescritura y sobrecarga)
 */
public class Videojuego extends Contenido {
    private String plataforma;
    private ClasificacionEdad clasificacionEdad;

    public Videojuego() {
        this(0, "sin titulo", "sin autor", "sin genero", null, "Sin plataforma", ClasificacionEdad.SIN_CLASIFICACION);
    }

    public Videojuego(int idContenido, String titulo, String autor, String genero, Date fechaPublicacion, String plataforma, ClasificacionEdad clasificacionEdad) {
        super(idContenido, titulo, autor, genero, fechaPublicacion);
        this.plataforma = plataforma;
        this.clasificacionEdad = (clasificacionEdad != null) ? clasificacionEdad : ClasificacionEdad.SIN_CLASIFICACION;
    }

    public String getPlataforma(){
        return plataforma;
    }

    public ClasificacionEdad getClasificacionEdad() {
        return clasificacionEdad;
    }

    public boolean setClasificacionEdad(ClasificacionEdad clasificacionEdad) {
        if (clasificacionEdad == null) {
            return false;
        }
        this.clasificacionEdad = clasificacionEdad;
        return true;
    }

    public boolean setPlataforma(String plataforma) {
        if (!Validaciones.validarTextoConLetras(plataforma)) {
            return false;
        }
        this.plataforma = plataforma.trim();
        return true;
    }


    @Override
    public String toString(){
        return super.toString() + ", Plataforma: " + this.getPlataforma() + ", Clasificacion de Edad: " +
                this.getClasificacionEdad() + ", ";
    }

    /**
     * Sobreescritura: devuelve un tiempo base estimado de 600 minutos (10 horas) para el videojuego.
     */

    @Override
    public int calcularTiempoConsumo() {
        return 600;
    }

    /**
     * Sobrecarga: convierte las horas jugadas a minutos.
     */
    public int calcularTiempoConsumo(int horasJugadas) {
        if (horasJugadas <= 0) {
            return 0;
        }
        return horasJugadas * 60;
    }

    public boolean esCompatibleCon(Videojuego otroVideojuego) {
        if (otroVideojuego == null || this.plataforma == null) {
            return false;
        }
        return this.plataforma.equalsIgnoreCase(otroVideojuego.plataforma);
    }

    // --- EQUALS Y HASHCODE ---
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Videojuego v)) {
            return false;
        }
        return super.equals(v);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode());
    }
}