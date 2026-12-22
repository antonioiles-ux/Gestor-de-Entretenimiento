package ec.edu.uce.gestor.dominio;

import ec.edu.uce.gestor.Interface.Consumible;
import ec.edu.uce.gestor.Interface.IAdminCrud;
import ec.edu.uce.gestor.Interface.Opinable;
import ec.edu.uce.gestor.Interface.Valorable;
import ec.edu.uce.gestor.Util.Validaciones;

import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

/**
 * Clase padre contenido del catálogo (libro, película, serie o videojuego).
 * De aquí heredan las clases hijas y adaptan el cálculo del tiempo de consumo.
 * Si el contenido desaparece, sus opiniones y valoraciones también.
 */

public abstract class Contenido  implements Opinable, Valorable, Consumible {

    //CONSTANTES
    public static final String TITULO_POR_DEFECTO = "Sin titulo";
    public static final String AUTOR_POR_DEFECTO = "Sin autor";
    public static final String GENERO_POR_DEFECTO = "Sin genero";

    // ATRIBUTOS
    private final int idContenido;
    private String titulo;
    private String autor;
    private String genero;
    private Date fechaPublicacion;
    private Usuario creador;


    // RELACIÓN DE COMPOSICIÓN
    private Opinion[] opiniones;
    private int cantidadOpiniones;

    private Valoracion[] valoraciones;
    private int cantidadValoraciones;
    // CONSTRUCTORES

    /** Constructor por defecto */
    public Contenido() {
        this(0, TITULO_POR_DEFECTO, AUTOR_POR_DEFECTO, GENERO_POR_DEFECTO, null);
    }

    /** Crea un contenido con sus datos básicos; sus arreglos de opiniones y valoraciones se inicializan aquí. */
    public Contenido(int idContenido, String titulo, String autor, String genero, Date fechaPublicacion) {
        this.idContenido = idContenido;
        this.titulo = titulo;
        this.autor = autor;
        this.genero = genero;
        this.fechaPublicacion = fechaPublicacion;
        this.opiniones = new Opinion[0];
        this.valoraciones = new Valoracion[0];
        this.cantidadOpiniones = 0;
        this.cantidadValoraciones = 0;
    }

    // GETTERS Y SETTERS

    public Usuario getCreador() {
        return creador;
    }

    public boolean setCreador(Usuario creador) {
        if (creador == null) {
            return false;
        }
        this.creador = creador;
        return true;
    }

    public int getIdContenido() {
        return idContenido;
    }

    public String getTitulo() {
        return titulo;
    }

    /** Asigna el título solo si contiene únicamente letras. */
    public boolean setTitulo(String titulo) {
        if (!Validaciones.validarLetras(titulo)) {
            return false;
        }
        this.titulo = titulo.trim();
        return true;
    }

    public String getAutor() {
        return autor;
    }

    /** Asigna el autor solo si contiene únicamente letras. */
    public boolean setAutor(String autor) {
        if (!Validaciones.validarLetras(autor)) {
            return false;
        }
        this.autor = autor.trim();
        return true;
    }

    public String getGenero() {
        return genero;
    }

    /** Asigna el género solo si contiene únicamente letras. */
    public boolean setGenero(String genero) {
        if (!Validaciones.validarLetras(genero)) {
            return false;
        }
        this.genero = genero.trim();
        return true;
    }

    public Date getFechaPublicacion() {
        return fechaPublicacion;
    }

    /** Asigna la fecha solo si no es null. */
    public boolean setFechaPublicacion(Date fechaPublicacion) {
        if (fechaPublicacion == null) {
            return false;
        }
        this.fechaPublicacion = fechaPublicacion;
        return true;
    }

    /** Devuelve una copia del arreglo de opiniones. */
    public Opinion[] getOpiniones() {
        return Arrays.copyOf(opiniones, opiniones.length);
    }

    /** Reemplaza las opiniones por una copia del arreglo recibido (si no es null). */
    public void setOpiniones(Opinion[] opiniones) {
        if (opiniones != null) {
            this.opiniones = Arrays.copyOf(opiniones, opiniones.length);
            this.cantidadOpiniones = this.opiniones.length;
        }
    }

    public int getCantidadOpiniones() {
        return cantidadOpiniones;
    }

    /** Devuelve una copia del arreglo de valoraciones. */
    public Valoracion[] getValoraciones() {
        return Arrays.copyOf(valoraciones, valoraciones.length);
    }

    /** Reemplaza las valoraciones por una copia del arreglo recibido (si no es null). */
    public void setValoraciones(Valoracion[] valoraciones) {
        if (valoraciones != null) {
            this.valoraciones = Arrays.copyOf(valoraciones, valoraciones.length);
            this.cantidadValoraciones = this.valoraciones.length;
        }
    }

    public int getCantidadValoraciones() {
        return cantidadValoraciones;
    }


    public abstract int calcularTiempoConsumo();

    // CRUD DE OPINION
    /**
     * Verifica si ya existe una opinión igual en este contenido (mismo comentario o mismo usuario),
     * para que un usuario solo pueda opinar una vez sobre un contenido.
     */
    public boolean existeOpinion(Opinion opinion) {
        if (opinion == null) return false;
        for (Opinion o : opiniones) {
            if (o == null) continue;
            if (o.equals(opinion)) {
                return true;
            }
            if (o.getComentario().equalsIgnoreCase(opinion.getComentario().trim())) {
                return true;
            }
            if (o.getUsuario() != null && opinion.getUsuario() != null
                    && o.getUsuario().equals(opinion.getUsuario())) {
                return true;
            }
        }
        return false;
    }

    // Crear

    /**
     * Agrega una opinión a este contenido.
     * Falla si es null o si ya existe una igual. Al agregarla, enlaza la opinión con este contenido.
     * El arreglo crece de una en una posición con Arrays.copyOf.
     *
     * @return true si se agregó, false en caso contrario
     */

    public boolean agregarOpinion(Opinion opinion) {

        if (opinion == null || existeOpinion(opinion)) {
            return false;
        }

        opinion.setContenido(this);
        opiniones = Arrays.copyOf(opiniones, cantidadOpiniones + 1);
        opiniones[cantidadOpiniones] = opinion;
        cantidadOpiniones++;

        return true;
    }

    /**
     * Crea una opinión a partir de sus datos y la agrega a este contenido.
     * El contenido opinado es este mismo objeto.
     * Delega en agregarOpinion(Opinion), que verifica que no exista una igual.
     *
     * @return true si se agregó, false si estaba duplicada
     */
    public boolean agregarOpinion(int idOpinion, String comentario, String fechaRegistroOp, String fechaEdicion, Usuario usuario) {
        Opinion nueva = new Opinion(comentario, fechaRegistroOp, fechaEdicion, usuario, this);
        return agregarOpinion(nueva);
    }

    // Consultar

    /** Devuelve la opinión en la posición indicada (desde 0) o null si está fuera de rango. */

    public Opinion consultarOpinion(int indice) {
        if (indice >= 0 && indice < opiniones.length) {
            return opiniones[indice];
        }
        return null;
    }

    /** Devuelve la opinión almacenada que sea igual a la buscada, o null si no existe. */

    public Opinion consultarOpinion(Opinion buscada) {
        if (buscada == null) return null;
        for (Opinion o : opiniones) {
            if (o != null && o.equals(buscada)) {
                return o;
            }
        }
        return null;
    }

    // Editar

    /**
     * Reemplaza la opinión de la posición indicada por una nueva.
     * Falla si el índice es inválido, si la nueva es null o si otra opinión ya tiene
     * el mismo comentario o el mismo usuario.
     */

    public boolean editarOpinion(int indice, Opinion nuevaOpinion) {
        if (indice < 0 || indice >= opiniones.length || nuevaOpinion == null) {
            return false;
        }
        for (int i = 0; i < opiniones.length; i++) {
            if (i == indice || opiniones[i] == null) continue;
            if (opiniones[i].equals(nuevaOpinion)
                    || opiniones[i].getComentario().equalsIgnoreCase(nuevaOpinion.getComentario().trim())
                    || (opiniones[i].getUsuario() != null && nuevaOpinion.getUsuario() != null
                    && opiniones[i].getUsuario().equals(nuevaOpinion.getUsuario()))) {
                return false;
            }
        }
        nuevaOpinion.setContenido(this);
        opiniones[indice] = nuevaOpinion;
        return true;
    }

    /** Busca la opinión actual y la reemplaza por la nueva. */

    public boolean editarOpinion(Opinion actual, Opinion nuevaOpinion) {
        if (actual == null || nuevaOpinion == null) return false;
        for (int i = 0; i < opiniones.length; i++) {
            if (opiniones[i] != null && opiniones[i].equals(actual)) {
                return editarOpinion(i, nuevaOpinion);
            }
        }
        return false;
    }

    // Eliminar

    /**
     * Elimina la opinión de la posición indicada y la devuelve.
     * Construye un arreglo nuevo de tamaño exacto, sin dejar huecos.
     *
     * @return la opinión eliminada o null si el índice es inválido
     */

    public Opinion eliminarOpinion(int indice) {
        if (indice < 0 || indice >= opiniones.length) {
            return null;
        }
        Opinion eliminada = opiniones[indice];
        Opinion[] nuevo = new Opinion[opiniones.length - 1];
        for (int i = 0, j = 0; i < opiniones.length; i++) {
            if (i != indice) {
                nuevo[j++] = opiniones[i];
            }
        }
        opiniones = nuevo;
        cantidadOpiniones --;
        return eliminada;
    }

    /** Elimina la opinión indicada. Devuelve true si se eliminó. */

    public boolean eliminarOpinion(Opinion opinion) {
        if (opinion == null) return false;
        for (int i = 0; i < opiniones.length; i++) {
            if (opiniones[i] != null && opiniones[i].equals(opinion)) {
                eliminarOpinion(i);
                return true;
            }
        }
        return false;
    }

    // CRUD DE VALORACION

    /** Verifica si ya existe una valoración igual o del mismo usuario en este contenido. */

    public boolean existeValoracion(Valoracion valoracion) {
        if (valoracion == null || valoracion.getUsuario() == null) return false;
        for (Valoracion v : valoraciones) {
            if (v == null) continue;
            if (v.equals(valoracion)) {
                return true;
            }
            if (v.getUsuario() != null && v.getUsuario().equals(valoracion.getUsuario())) {
                return true;
            }
        }
        return false;
    }

//    @Override
//    public boolean agregar(Object o){
//
//    }

    // Crear

    /**
     * Agrega una valoración a este contenido.
     * Falla si es null, si no tiene usuario o si ese usuario ya calificó este contenido.
     * Al agregarla, enlaza la valoración con este contenido.
     * El arreglo crece de una en una posición con Arrays.copyOf.
     *
     * @return true si se agregó, false en caso contrario
     */
    public boolean agregarValoracion(Valoracion valoracion) {
        if (valoracion == null || valoracion.getUsuario() == null || existeValoracion(valoracion)) {
            return false;
        }

        valoracion.setContenido(this);
        valoraciones = Arrays.copyOf(valoraciones, cantidadValoraciones + 1);
        valoraciones[cantidadValoraciones] = valoracion;
        cantidadValoraciones++;

        return true;
    }

    /**
     * Crea una valoración a partir de sus datos y la agrega a este contenido.
     * El contenido valorado es este mismo objeto.
     * Delega en agregarValoracion(Valoracion), que verifica que tenga usuario y que no exista una igual.
     *
     * @return true si se agregó, false en caso contrario
     */
    public boolean agregarValoracion(int idValoracion, int calificacion, String fechaValoracion, Usuario usuario) {
        Valoracion nueva = new Valoracion(idValoracion, calificacion, fechaValoracion, usuario, this);
        return agregarValoracion(nueva);
    }

    // Consultar

    /** Devuelve la valoración en la posición indicada (desde 0) o null si está fuera de rango. */
    public Valoracion consultarValoracion(int indice) {
        if (indice >= 0 && indice < valoraciones.length) {
            return valoraciones[indice];
        }
        return null;
    }

    /** Devuelve la valoración almacenada que sea igual a la buscada, o null si no existe. */
    public Valoracion consultarValoracion(Valoracion buscada) {
        if (buscada == null) return null;
        for (Valoracion v : valoraciones) {
            if (v != null && v.equals(buscada)) {
                return v;
            }
        }
        return null;
    }

    // Editar

    /**
     * Reemplaza la valoración de la posición indicada por una nueva.
     * Falla si el índice es inválido, si la nueva es null, si no tiene usuario
     * o si otra valoración ya pertenece a ese usuario.
     */
    public boolean editarValoracion(int indice, Valoracion nuevaValoracion) {
        if (indice < 0 || indice >= valoraciones.length
                || nuevaValoracion == null || nuevaValoracion.getUsuario() == null) {
            return false;
        }
        for (int i = 0; i < valoraciones.length; i++) {
            if (i == indice || valoraciones[i] == null) continue;
            if (valoraciones[i].equals(nuevaValoracion)
                    || (valoraciones[i].getUsuario() != null
                    && valoraciones[i].getUsuario().equals(nuevaValoracion.getUsuario()))) {
                return false;
            }
        }
        nuevaValoracion.setContenido(this);
        valoraciones[indice] = nuevaValoracion;
        return true;
    }

    /** Busca la valoración actual y la reemplaza por la nueva. */
    public boolean editarValoracion(Valoracion actual, Valoracion nuevaValoracion) {
        if (actual == null || nuevaValoracion == null) return false;
        for (int i = 0; i < valoraciones.length; i++) {
            if (valoraciones[i] != null && valoraciones[i].equals(actual)) {
                return editarValoracion(i, nuevaValoracion);
            }
        }
        return false;
    }

    // Eliminar

    /**
     * Elimina la valoración de la posición indicada y la devuelve.
     * Construye un arreglo nuevo de tamaño exacto, sin dejar huecos.
     *
     * @return la valoración eliminada o null si el índice es inválido
     */
    public Valoracion eliminarValoracion(int indice) {
        if (indice < 0 || indice >= valoraciones.length) {
            return null;
        }
        Valoracion eliminada = valoraciones[indice];
        Valoracion[] nuevo = new Valoracion[valoraciones.length - 1];
        for (int i = 0, j = 0; i < valoraciones.length; i++) {
            if (i != indice) {
                nuevo[j++] = valoraciones[i];
            }
        }
        valoraciones = nuevo;
        cantidadValoraciones --;
        return eliminada;
    }

    /** Elimina la valoración indicada. Devuelve true si se eliminó. */
    public boolean eliminarValoracion(Valoracion valoracion) {
        if (valoracion == null) return false;
        for (int i = 0; i < valoraciones.length; i++) {
            if (valoraciones[i] != null && valoraciones[i].equals(valoracion)) {
                eliminarValoracion(i);
                return true;
            }
        }
        return false;
    }

    /** Calcula el promedio de las calificaciones; devuelve 0.0 si no hay valoraciones. */
    public double calcularPromedioValoraciones() {
        if (cantidadValoraciones == 0) {
            return 0.0;
        }
        int suma = 0;
        for (int i = 0; i < cantidadValoraciones; i++) {
            if (valoraciones[i] != null) {
                suma += valoraciones[i].getCalificacion();
            }
        }
        return (double) suma / cantidadValoraciones;
    }

    // MÉTODOS SOBRESCRITOS

    /** Dos contenidos son iguales si tienen el mismo título y el mismo autor. */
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

    /** Genera el hash con los mismos atributos que usa equals(). */
    @Override
    public int hashCode() {
        return Objects.hash(titulo, autor);
    }

    /** Devuelve los datos principales del contenido en formato de texto. */
    @Override
    public String toString() {
        return "Id contenido:" + this.getIdContenido() +
                "  Titulo:" + this.getTitulo() + "  Autor:" + this.getAutor() +
                "  Genero:" + this.getGenero() + "  Fecha Publicacion:" +
                this.getFechaPublicacion();
    }
}