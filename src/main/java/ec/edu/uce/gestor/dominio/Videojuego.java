package ec.edu.uce.gestor.dominio;

import java.util.Date;
import ec.edu.uce.gestor.Util.Validaciones;
import java.util.Objects;

/**
 * Representa un videojuego dentro del catálogo.
 * <p>Hereda de {@link Contenido} y aplica <b>Polimorfismo / Sobreescritura</b> en {@link #calcularTiempoConsumo()}
 * y <b>Sobrecarga</b> en {@link #calcularTiempoConsumo(int)}.</p>
 */
public class Videojuego extends Contenido {
    private String plataforma;
    private String clasificacionEdad;

    public Videojuego() {
        super();
        this.plataforma = "Sin plataforma";
        this.clasificacionEdad = "Sin Clasificacion";
    }

    public Videojuego(int idContenido, String titulo, String autor, String genero, Date fechaPublicacion, String plataforma, String clasificacionEdad) {
        this();
        setIdContenido(idContenido);
        setTitulo(titulo);
        setAutor(autor);
        setGenero(genero);
        setFechaPublicacion(fechaPublicacion);
        setPlataforma(plataforma);
        setClasificacionEdad(clasificacionEdad);
    }

    public String getPlataforma(){
        return plataforma;
    }

    public String getClasificacionEdad(){
        return clasificacionEdad;
    }

    public boolean setPlataforma(String plataforma) {
        if (!Validaciones.validarTextoConLetras(plataforma)) {
            return false;
        }
        this.plataforma = plataforma.trim();
        return true;
    }

    public boolean setClasificacionEdad(String clasificacionEdad) {
        if (!Validaciones.validarClasificacionEdad(clasificacionEdad)) {
            return false;
        }
        this.clasificacionEdad = clasificacionEdad.trim();
        return true;
    }

    @Override
    public String toString(){
        return super.toString() + "Plataforma: " + this.getPlataforma() + ", clasificacionEdad: " +
                this.getClasificacionEdad() + ", ";
    }

    /**
     * Devuelve el tiempo base estimado para completar el videojuego (600 minutos).
     *
     * @return tiempo base en minutos
     */
    @Override
    public int calcularTiempoConsumo() {
        return 600;
    }

    /**
     * Sobrecarga: convierte horas jugadas a minutos.
     *
     * @param horasJugadas cantidad de horas jugadas
     * @return minutos totales o 0 si el valor no es positivo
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
        return Objects.equals(this.plataforma, v.plataforma)
                && Objects.equals(this.clasificacionEdad, v.clasificacionEdad)
                && super.equals(v);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), plataforma, clasificacionEdad);
    }
}
