package ec.edu.uce.gestor.dominio;

import ec.edu.uce.gestor.Util.Validaciones;

import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

/**
 * Clase padre contenido del catálogo (libro, película, serie o videojuego).
 * De aquí heredan las clases hijas y adaptan el cálculo del tiempo de consumo (polimorfismo).
 * Si el contenido desaparece, sus opiniones y valoraciones también.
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


    public boolean tieneMismoGenero(Contenido otro) {
        if (otro == null || this.genero == null) {
            return false;
        }
        return this.genero.equalsIgnoreCase(otro.genero);
    }


    //Metodo para que el usuario solo pueda opinar una ves sobre un contenido
    public boolean existeOpinion(Opinion opinion) {
        if (opinion == null) {
            return false;
        }
        for (int i = 0; i < cantidadOpiniones; i++) {
            if (opiniones[i].equals(opinion)) {
                return true;
            }
            if (opiniones[i].getComentario().equalsIgnoreCase(opinion.getComentario().trim())) {
                return true;
            }
            if (opiniones[i].getAutor() != null && opinion.getAutor() != null
                    && opiniones[i].getAutor().equals(opinion.getAutor())) {
                return true;
            }
        }
        return false;
    }



    // GESTIÓN DE OPINIONES (Opinion[]), clave de negocio: comentario

    /**
     * Guarda una nueva opinión dentro de este contenido.
     * Primero revisa que no venga vacía ni repetida; si el arreglo alcanzó su límite,
     * Ademas verifica que que si ya existe una opinion no se pueda volver a ingresar otra usando el mismo metodo.
     * lo agranda en 1 posición usando Arrays.copyOf y enlaza la opinión con este contenido.
     */

    public boolean agregarOpinion(Opinion opinion) {
        if (opinion == null || existeOpinion(opinion)) {
            return false;
        }
        if (cantidadOpiniones == opiniones.length) {
            opiniones = Arrays.copyOf(opiniones, cantidadOpiniones + 1);
        }
        opinion.setContenido(this);
        opiniones[cantidadOpiniones] = opinion;
        cantidadOpiniones++;
        return true;
    }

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
     * Devuelve una copia exacta del arreglo con solo las opiniones registradas,
     * usando Arrays.copyOf para no mostrar espacios vacíos (null).
     */
    public Opinion[] listarOpiniones() {
        return Arrays.copyOf(opiniones, cantidadOpiniones);
    }

    /**
     * Busca una opinión comparando el texto del comentario (búsqueda por atributo del negocio, sin usar ID).
     */
    public Opinion buscarOpinion(String comentario) {
        int indice = buscarIndiceOpinion(comentario);
        return (indice != -1) ? opiniones[indice] : null;
    }

    /**
     * Devuelve la opinión ubicada en una posición exacta del arreglo (empezando en 0).
     * Si la posición no existe, devuelve null.
     */
    public Opinion buscarOpinionPorPosicion(int posicion) {
        if (posicion < 0 || posicion >= cantidadOpiniones) {
            return null;
        }
        return opiniones[posicion];
    }

    /**
     * Busca una opinión por su comentario actual y actualiza su texto y fecha de edición.
     */
    public boolean editarOpinion(String comentario, String nuevoComentario, String nuevaFechaEdicion) {
        int indice = buscarIndiceOpinion(comentario);
        if (indice == -1) {
            return false;
        }
        return editarOpinionPorPosicion(indice, nuevoComentario, nuevaFechaEdicion);
    }

    /**
     * Modifica el comentario y la fecha de la opinión que está en la posición indicada,
     * verificando antes que el nuevo texto no esté repetido en otra opinión.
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
     * Elimina una opinión buscándola por su comentario.
     * Corre los elementos restantes hacia la izquierda para no dejar huecos
     * y recorta el arreglo al nuevo tamaño real con Arrays.copyOf.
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


    // COMPOSICIÓN 2: GESTIÓN DE VALORACIONES (Valoracion[]), clave de negocio: autor

    public boolean existeValoracion(Valoracion valoracion) {
        if (valoracion == null || valoracion.getAutor() == null) {
            return false;
        }
        for (int i = 0; i < cantidadValoraciones; i++) {
            if (valoraciones[i].equals(valoracion)) {
                return true;
            }
            if (valoraciones[i].getAutor() != null
                    && valoraciones[i].getAutor().equals(valoracion.getAutor())) {
                return true;
            }
        }
        return false;
    }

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
     * Registra una nueva valoración en este contenido.
     * Verifica que tenga autor y que ese usuario no haya calificado ya este contenido;
     * si el arreglo está lleno, lo agranda con Arrays.copyOf.
     */
    public boolean agregarValoracion(Valoracion valoracion) {
        if (valoracion == null || valoracion.getAutor() == null || existeValoracion(valoracion)) {
            return false;
        }
        if (cantidadValoraciones == valoraciones.length) {
            valoraciones = Arrays.copyOf(valoraciones, cantidadValoraciones + 1);
        }
        valoracion.setContenido(this);
        valoraciones[cantidadValoraciones] = valoracion;
        cantidadValoraciones++;
        return true;
    }
    /**
     * Devuelve una copia del arreglo con solo las valoraciones guardadas (sin espacios nulos).
     */
    public Valoracion[] listarValoraciones() {
        return Arrays.copyOf(valoraciones, cantidadValoraciones);
    }

    /**
     * Busca una valoración por el nombre completo del usuario que la escribió.
     */
    public Valoracion buscarValoracion(String autor) {
        int indice = buscarIndiceValoracion(autor);
        return (indice != -1) ? valoraciones[indice] : null;
    }

    /**
     * Devuelve la valoración ubicada en la posición indicada del arreglo (o null si está fuera de rango).
     */
    public Valoracion buscarValoracionPorPosicion(int posicion) {
        if (posicion < 0 || posicion >= cantidadValoraciones) {
            return null;
        }
        return valoraciones[posicion];
    }

    /**
     * Cambia la calificación y la fecha de la valoración hecha por un autor específico.
     */
    public boolean editarValoracion(String autor, int nuevaCalificacion, String nuevaFecha) {
        int indice = buscarIndiceValoracion(autor);
        if (indice == -1) {
            return false;
        }
        return editarValoracionPorPosicion(indice, nuevaCalificacion, nuevaFecha);
    }

    /**
     * Modifica la calificación y la fecha de la valoración que está en la posición indicada.
     */
    public boolean editarValoracionPorPosicion(int posicion, int nuevaCalificacion, String nuevaFecha) {
        if (posicion < 0 || posicion >= cantidadValoraciones) {
            return false;
        }
        return valoraciones[posicion].actualizarValoracion(nuevaCalificacion, nuevaFecha);
    }

    /**
     * Elimina la valoración de un autor, desplaza los elementos siguientes a la izquierda
     * y ajusta el tamaño del arreglo con Arrays.copyOf.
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
        return Objects.equals(this.titulo, c.titulo) && Objects.equals(this.autor, c.autor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(titulo, autor);
    }

}