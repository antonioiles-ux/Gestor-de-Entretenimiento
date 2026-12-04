package ec.edu.uce.gestor.dominio;

import ec.edu.uce.gestor.Util.Validaciones;

import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

/**
 * Clase base del catálogo de entretenimiento.
 * <p>Aplica <b>Herencia</b> hacia {@link Libro}, {@link Pelicula}, {@link Serie} y {@link Videojuego},
 * <b>Polimorfismo</b> en {@link #calcularTiempoConsumo()}, <b>Sobrecarga</b> en {@link #obtenerFicha()},
 * y relación de <b>Composición (1 a muchos)</b> con {@link Opinion} y {@link Valoracion} mediante arreglos.</p>
 */
public class Contenido {
    private int idContenido;
    private String titulo;
    private String autor;
    private String genero;
    private Date fechaPublicacion;

    // RELACIÓN: COMPOSICIÓN (Si se elimina el Contenido, desaparecen sus opiniones y valoraciones)
    private Opinion[] opiniones;
    private int cantidadOpiniones;

    private Valoracion[] valoraciones;
    private int cantidadValoraciones;

    public Contenido() {
        this(0, "sin titulo", "sin autor", "sin genero", null);
    }

    public Contenido(int idContenido, String titulo, String autor, String genero, Date fechaPublicacion) {
        this.idContenido = idContenido;
        this.titulo = titulo;
        this.autor = autor;
        this.genero = genero;
        this.fechaPublicacion = fechaPublicacion;
        this.opiniones = new Opinion[50];
        this.cantidadOpiniones = 0;
        this.valoraciones = new Valoracion[50];
        this.cantidadValoraciones = 0;
    }

    // ---------- GET ----------
    public int getIdContenido() {
        return idContenido;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getGenero() {
        return genero;
    }

    public Date getFechaPublicacion() {
        return fechaPublicacion;
    }

    public int getCantidadOpiniones() {
        return cantidadOpiniones;
    }

    public int getCantidadValoraciones() {
        return cantidadValoraciones;
    }

    // ---------- SET CON VALIDACIONES ----------
    public boolean setIdContenido(int idContenido) {
        if (idContenido <= 0) {
            return false;
        }
        this.idContenido = idContenido;
        return true;
    }

    public boolean setTitulo(String titulo) {
        if (!Validaciones.validarLetras(titulo)) {
            return false;
        }
        this.titulo = titulo.trim();
        return true;
    }

    public boolean setAutor(String autor) {
        if (!Validaciones.validarLetras(autor)) {
            return false;
        }
        this.autor = autor.trim();
        return true;
    }

    public boolean setGenero(String genero) {
        if (!Validaciones.validarLetras(genero)) {
            return false;
        }
        this.genero = genero.trim();
        return true;
    }

    public boolean setFechaPublicacion(Date fechaPublicacion) {
        if (fechaPublicacion == null) {
            return false;
        }
        this.fechaPublicacion = fechaPublicacion;
        return true;
    }

    @Override
    public String toString() {
        return "ID CONTENIDO:" + this.getIdContenido() +
                "  Titulo:" + this.getTitulo() + "  Autor:" + this.getAutor() +
                "  Genero:" + this.getGenero() + "  Fecha Publicacion:" +
                this.getFechaPublicacion();
    }

    // ---------- POLIMORFISMO (método base que se sobrescribe) ----------
    public int calcularTiempoConsumo() {
        return 0;
    }

    // ---------- SOBRECARGA DE MÉTODOS ----------
    public String obtenerFicha() {
        return "[" + this.idContenido + "] " + this.titulo + " (" + this.genero + ")";
    }

    public String obtenerFicha(boolean incluirAutor) {
        if (incluirAutor) {
            return obtenerFicha() + " - Autor: " + this.autor;
        }
        return obtenerFicha();
    }

    // Sobrecarga con referencia de objeto
    public boolean tieneMismoGenero(Contenido otro) {
        if (otro == null || this.genero == null) {
            return false;
        }
        return this.genero.equalsIgnoreCase(otro.genero);
    }

    // =========================================================================
    // COMPOSICIÓN 1: GESTIÓN DE OPINIONES (Opinion[]), clave de negocio: comentario
    // =========================================================================

    private int buscarIndiceOpinion(String comentario) {
        if (comentario == null) {
            return -1;
        }
        String objetivo = comentario.trim();
        for (int i = 0; i < cantidadOpiniones; i++) {
            if (opiniones[i].getComentario().equalsIgnoreCase(objetivo)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Agrega una opinión al arreglo, redimensionándolo con {@code Arrays.copyOf} si está lleno.
     *
     * @param opinion opinión a registrar
     * @return {@code true} si se agregó; {@code false} si es nula o está duplicada
     */
    public boolean agregarOpinion(Opinion opinion) {
        if (opinion == null || buscarIndiceOpinion(opinion.getComentario()) != -1) {
            return false;
        }
        if (cantidadOpiniones == opiniones.length) {
            opiniones = Arrays.copyOf(opiniones, opiniones.length + 1);
        }
        opinion.setContenido(this);
        opiniones[cantidadOpiniones++] = opinion;
        return true;
    }

    /**
     * Lista las opiniones registradas usando {@code Arrays.copyOf} para evitar posiciones nulas.
     *
     * @return copia del arreglo de opiniones activas
     */
    public Opinion[] listarOpiniones() {
        return Arrays.copyOf(opiniones, cantidadOpiniones);
    }

    /**
     * Busca una opinión por su comentario (clave de negocio).
     *
     * @param comentario texto del comentario a buscar
     * @return la opinión encontrada o {@code null} si no existe
     */
    public Opinion buscarOpinion(String comentario) {
        int indice = buscarIndiceOpinion(comentario);
        return (indice != -1) ? opiniones[indice] : null;
    }

    /**
     * Busca una opinión por su posición dentro del arreglo.
     *
     * @param posicion índice en base 0
     * @return la opinión en esa posición o {@code null} si el índice es inválido
     */
    public Opinion buscarOpinionPorPosicion(int posicion) {
        if (posicion < 0 || posicion >= cantidadOpiniones) {
            return null;
        }
        return opiniones[posicion];
    }

    /**
     * Edita una opinión buscándola por su comentario actual.
     *
     * @param comentario comentario actual
     * @param nuevoComentario nuevo texto
     * @param nuevaFechaEdicion fecha de edición en formato dd/MM/yyyy
     * @return {@code true} si se actualizó correctamente
     */
    public boolean editarOpinion(String comentario, String nuevoComentario, String nuevaFechaEdicion) {
        int indice = buscarIndiceOpinion(comentario);
        if (indice == -1) {
            return false;
        }
        return editarOpinionPorPosicion(indice, nuevoComentario, nuevaFechaEdicion);
    }

    /**
     * Edita una opinión ubicada en la posición indicada.
     *
     * @param posicion índice en base 0
     * @param nuevoComentario nuevo texto
     * @param nuevaFechaEdicion fecha de edición en formato dd/MM/yyyy
     * @return {@code true} si se actualizó correctamente
     */
    public boolean editarOpinionPorPosicion(int posicion, String nuevoComentario, String nuevaFechaEdicion) {
        if (posicion < 0 || posicion >= cantidadOpiniones) {
            return false;
        }
        int indiceDuplicado = buscarIndiceOpinion(nuevoComentario);
        if (indiceDuplicado != -1) {
            return false;
        }
        return opiniones[posicion].actualizarComentario(nuevoComentario, nuevaFechaEdicion);
    }

    /**
     * Elimina una opinión por comentario desplazando elementos y redimensionando con {@code Arrays.copyOf}.
     *
     * @param comentario comentario de la opinión a eliminar
     * @return {@code true} si se eliminó
     */
    public boolean eliminarOpinion(String comentario) {
        int posicion = buscarIndiceOpinion(comentario);
        if (posicion == -1) {
            return false;
        }
        for (int j = posicion; j < cantidadOpiniones - 1; j++) {
            opiniones[j] = opiniones[j + 1];
        }
        cantidadOpiniones--;
        opiniones = Arrays.copyOf(opiniones, cantidadOpiniones);
        return true;
    }

    // =========================================================================
    // COMPOSICIÓN 2: GESTIÓN DE VALORACIONES (Valoracion[]), clave de negocio: autor
    // =========================================================================

    private int buscarIndiceValoracion(String autor) {
        if (autor == null) {
            return -1;
        }
        for (int i = 0; i < cantidadValoraciones; i++) {
            if (valoraciones[i].getAutor() != null
                    && valoraciones[i].getAutor().getNombreCompleto().equals(autor)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Agrega una valoración al arreglo, redimensionándolo con {@code Arrays.copyOf} si está lleno.
     *
     * @param valoracion valoración a registrar
     * @return {@code true} si se agregó; {@code false} si es inválida o el autor ya valoró este contenido
     */
    public boolean agregarValoracion(Valoracion valoracion) {
        if (valoracion == null || valoracion.getAutor() == null
                || buscarIndiceValoracion(valoracion.getAutor().getNombreCompleto()) != -1) {
            return false;
        }
        if (cantidadValoraciones == valoraciones.length) {
            valoraciones = Arrays.copyOf(valoraciones, valoraciones.length + 1);
        }
        valoracion.setContenido(this);
        valoraciones[cantidadValoraciones++] = valoracion;
        return true;
    }

    /**
     * Lista las valoraciones activas usando {@code Arrays.copyOf}.
     *
     * @return copia del arreglo de valoraciones
     */
    public Valoracion[] listarValoraciones() {
        return Arrays.copyOf(valoraciones, cantidadValoraciones);
    }

    /**
     * Busca una valoración por el nombre completo del autor (clave de negocio).
     *
     * @param autor nombre completo del autor
     * @return valoración encontrada o {@code null} si no existe
     */
    public Valoracion buscarValoracion(String autor) {
        int indice = buscarIndiceValoracion(autor);
        return (indice != -1) ? valoraciones[indice] : null;
    }

    /**
     * Busca una valoración por su posición en el arreglo.
     *
     * @param posicion índice en base 0
     * @return valoración en esa posición o {@code null} si el índice es inválido
     */
    public Valoracion buscarValoracionPorPosicion(int posicion) {
        if (posicion < 0 || posicion >= cantidadValoraciones) {
            return null;
        }
        return valoraciones[posicion];
    }

    /**
     * Edita la calificación y fecha de una valoración buscada por autor.
     *
     * @param autor nombre completo del autor
     * @param nuevaCalificacion calificación entre 1 y 5
     * @param nuevaFecha nueva fecha de valoración
     * @return {@code true} si se actualizó
     */
    public boolean editarValoracion(String autor, int nuevaCalificacion, String nuevaFecha) {
        int indice = buscarIndiceValoracion(autor);
        if (indice == -1) {
            return false;
        }
        return editarValoracionPorPosicion(indice, nuevaCalificacion, nuevaFecha);
    }

    /**
     * Edita una valoración ubicada en la posición indicada.
     *
     * @param posicion índice en base 0
     * @param nuevaCalificacion calificación entre 1 y 5
     * @param nuevaFecha nueva fecha de valoración
     * @return {@code true} si se actualizó
     */
    public boolean editarValoracionPorPosicion(int posicion, int nuevaCalificacion, String nuevaFecha) {
        if (posicion < 0 || posicion >= cantidadValoraciones) {
            return false;
        }
        return valoraciones[posicion].actualizarValoracion(nuevaCalificacion, nuevaFecha);
    }

    /**
     * Elimina una valoración por autor desplazando elementos y redimensionando con {@code Arrays.copyOf}.
     *
     * @param autor nombre completo del autor
     * @return {@code true} si se eliminó
     */
    public boolean eliminarValoracion(String autor) {
        int posicion = buscarIndiceValoracion(autor);
        if (posicion == -1) {
            return false;
        }
        for (int j = posicion; j < cantidadValoraciones - 1; j++) {
            valoraciones[j] = valoraciones[j + 1];
        }
        cantidadValoraciones--;
        valoraciones = Arrays.copyOf(valoraciones, cantidadValoraciones);
        return true;
    }

    public double calcularPromedioValoraciones() {
        if (cantidadValoraciones == 0) {
            return 0.0;
        }
        int suma = 0;
        for (Valoracion val : listarValoraciones()) {
            suma += val.getCalificacion();
        }
        return (double) suma / cantidadValoraciones;
    }

    // ---------- EQUALS Y HASHCODE ----------
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Contenido c)) {
            return false;
        }
        return this.idContenido == c.idContenido;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idContenido);
    }
}