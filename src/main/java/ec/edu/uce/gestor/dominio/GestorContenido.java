package ec.edu.uce.gestor.dominio;

import ec.edu.uce.gestor.Enum.EstadoCuenta;

import java.util.Arrays;
import java.util.Objects;

/**
 * Clase central que administra el catálogo de contenidos y la lista de usuarios del sistema.
 * Maneja dos arreglos (relación uno a muchos)
 * - catalogo: guarda cualquier subtipo de Contenido (Libro, Pelicula, Serie, Videojuego).
 * - usuarios: guarda los usuarios registrados en la plataforma.
 */
public class GestorContenido {
    private final int idGestor;

    private Contenido[] catalogo;
    private int cantidadContenidos;
    private Usuario[] usuarios;
    private int cantidadUsuarios;

    // CONSTRUCTORES

    /** Constructor por defecto: crea un gestor con id 0. */
    public GestorContenido() {
        this(0);
    }

    /** Crea un gestor con el id indicado; su catálogo y su lista de usuarios se inicializan vacíos con capacidad para 50. */
    public GestorContenido(int idGestor) {

        this.idGestor = idGestor;
        this.catalogo = new Contenido[50];
        this.cantidadContenidos = 0;
        this.usuarios = new Usuario[50];
        this.cantidadUsuarios = 0;
    }

    // GETTERS Y SETTERS

    /** Devuelve el id del gestor. */
    public int getIdGestor() {
        return idGestor;
    }


    // OTROS MÉTODOS

    /** Suspende una cuenta. Por ahora solo verifica que el gestor tenga un id válido. */
    public boolean suspenderCuenta() {
        return this.idGestor > 0;
    }

    /** Reactiva una cuenta. Por ahora solo verifica que el gestor tenga un id válido. */
    public boolean reactivarCuenta() {
        return this.idGestor > 0;
    }

    /** Elimina una cuenta. */
    public boolean eliminarCuenta() {
        return this.idGestor > 0;
    }

    /** Elimina una opinión. */
    public boolean eliminarOpinion() {
        return this.idGestor > 0;
    }



    // VALIDAR DUPLICADOS

    /**
     * Verifica si ya existe un contenido igual en el catálogo.
     * Se considera repetido si es igual según equals() o si coinciden el título y el autor,
     * sin distinguir mayúsculas de minúsculas.
     *
     * @return true si ya existe, false si no existe o si el contenido es null
     */
    public boolean existeContenido(Contenido contenido) {
        if (contenido == null) {
            return false;
        }
        for (int i = 0; i < cantidadContenidos; i++) {
            if (catalogo[i].equals(contenido)) {
                return true;
            }
            if (catalogo[i].getTitulo() != null && contenido.getTitulo() != null
                    && catalogo[i].getAutor() != null && contenido.getAutor() != null
                    && catalogo[i].getTitulo().equalsIgnoreCase(contenido.getTitulo())
                    && catalogo[i].getAutor().equalsIgnoreCase(contenido.getAutor())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Añade un contenido al catálogo si no es nulo ni está repetido (por ID o por título + autor).
     * Si el arreglo ya no tiene espacio, lo agranda con Arrays.copyOf antes de guardarlo.
     */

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


    //Consultar
    /**
     * Sobrecarga: busca un contenido ya sea por la posicion o el obejto
     * Aplica el enfoque del modelo de negocio (buscar por nombre en lugar de ID).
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
     * Devuelve el contenido guardado en una posición específica del arreglo.
     */

    public Contenido consultarContenido(int indice) {
        if (indice >= 0 && indice < cantidadContenidos) {
            return catalogo[indice];
        }
        return null;
    }

    //Editar
    /**
     * Sobrecarga: busca el contenido por la posicion o el objeto.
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
     * Cambia el contenido ubicado en la posición indicada del arreglo.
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

    //Eliminar
    /**
     * Quita un contenido del catálogo por la posicion o el objeto, mueve los demás a la izquierda
     * y recorta el arreglo al tamaño exacto con Arrays.copyOf.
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

    /**
     * Sobrecarga: busca el contenido por su posicion u objeto y lo elimina del catálogo.
     */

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

    /**
     * Devuelve una copia exacta de los contenidos registrados (sin espacios null) usando Arrays.copyOf.
     */
    public Contenido[] listarContenidos() {
        return Arrays.copyOf(catalogo, cantidadContenidos);
    }

    public int getCantidadContenidos() {
        return cantidadContenidos;
    }


    // GESTIÓN DE USUARIOS (Usuario[])

    /**
     * Registra un usuario nuevo si no tiene correo repetido.
     */

    public boolean existeUsuario(Usuario usuario) {
        if (usuario == null) {
            return false;
        }
        for (int i = 0; i < cantidadUsuarios; i++) {
            if (usuarios[i].equals(usuario)) {
                return true;
            }
            if (usuarios[i].getCuenta() != null && usuario.getCuenta() != null
                    && usuarios[i].getCuenta().getCorreoElectronico()
                    .equalsIgnoreCase(usuario.getCuenta().getCorreoElectronico())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Agrega un usuario al sistema si no es null ni está duplicado.
     * El arreglo crece de una en una posición con Arrays.copyOf.
     */
    public boolean agregarUsuario(Usuario usuario) {
        if (usuario == null || existeUsuario(usuario)) {
            return false;
        }
        usuarios = Arrays.copyOf(usuarios, usuarios.length + 1);
        usuarios[usuarios.length - 1] = usuario;
        return true;
    }

    /**
     * Sobrecarga: crea un usuario a partir de sus datos y lo agrega al sistema.
     */

    public boolean agregarUsuario(String nombreCompleto, int idUsuario) {
        Usuario nuevo = new Usuario(nombreCompleto, idUsuario);
        return agregarUsuario(nuevo);
    }

    /**
     * Devuelve el usuario en la posición indicada (desde 0) o null si está fuera de rango.
     */
    public Usuario consultarUsuario(int indice) {
        if (indice >= 0 && indice < usuarios.length) {
            return usuarios[indice];
        }
        return null;
    }

    /**
     * Sobrecarga: devuelve el usuario almacenado que sea igual al buscado, o null si no existe.
     */
    public Usuario consultarUsuario(Usuario buscado) {
        if (buscado == null) {
            return null;
        }
        for (Usuario u : usuarios) {
            if (u != null && u.equals(buscado)) {
                return u;
            }
        }
        return null;
    }

    // Editar

    /**
     * Reemplaza el usuario de la posición indicada por uno nuevo.
     */
    public boolean editarUsuario(int indice, Usuario nuevoUsuario) {
        if (indice < 0 || indice >= usuarios.length || nuevoUsuario == null) {
            return false;
        }
        if (!usuarios[indice].equals(nuevoUsuario) && existeUsuario(nuevoUsuario)) {
            return false;
        }
        usuarios[indice] = nuevoUsuario;
        return true;
    }

    /**
     * Sobrecarga: busca el usuario actual y lo reemplaza por el nuevo.
     */
    public boolean editarUsuario(Usuario actual, Usuario nuevoUsuario) {
        if (actual == null || nuevoUsuario == null) {
            return false;
        }
        for (int i = 0; i < usuarios.length; i++) {
            if (usuarios[i] != null && usuarios[i].equals(actual)) {
                return editarUsuario(i, nuevoUsuario);
            }
        }
        return false;
    }

    /**
     * Elimina el usuario de la posición indicada y lo devuelve.
     * Construye un arreglo nuevo de tamaño exacto, sin dejar huecos.
     */
    public Usuario eliminarUsuario(int indice) {
        if (indice < 0 || indice >= usuarios.length) {
            return null;
        }
        Usuario eliminado = usuarios[indice];
        Usuario[] nuevo = new Usuario[usuarios.length - 1];
        for (int i = 0, j = 0; i < usuarios.length; i++) {
            if (i != indice) {
                nuevo[j++] = usuarios[i];
            }
        }
        usuarios = nuevo;
        return eliminado;
    }

    /**
     * Sobrecarga: elimina el usuario indicado. Devuelve true si se eliminó.
     */
    public boolean eliminarUsuario(Usuario usuario) {
        if (usuario == null) {
            return false;
        }
        for (int i = 0; i < usuarios.length; i++) {
            if (usuarios[i] != null && usuarios[i].equals(usuario)) {
                eliminarUsuario(i);
                return true;
            }
        }
        return false;
    }
    /**
     * Devuelve una copia limpia del arreglo con solo los usuarios activos usando Arrays.copyOf.
     */
    public Usuario[] listarUsuarios() {
        return Arrays.copyOf(usuarios, cantidadUsuarios);
    }

    /** Devuelve la cantidad de usuarios registrados en el gestor. */
    public int getCantidadUsuarios() {
        return cantidadUsuarios;
    }

    // MÉTODOS

    /**
     * Suspende la cuenta del usuario ubicado en la posición indicada.
     * Falla si el gestor no tiene un id válido (mayor que 0), si el índice no corresponde a un usuario
     * o si el usuario no tiene cuenta.
     *
     * @return true si la cuenta quedó suspendida, false en caso contrario
     */
    public boolean suspenderCuenta(int indiceUsuario) {
        Usuario u = consultarUsuario(indiceUsuario);
        if (this.idGestor <= 0 || u == null || u.getCuenta() == null) {
            return false;
        }
        u.getCuenta().setEstado(EstadoCuenta.SUSPENDIDA);
        return true;
    }

    /**
     * Reactiva la cuenta del usuario ubicado en la posición indicada.
     * Falla si el gestor no tiene un id válido, si el índice no corresponde a un usuario
     * o si el usuario no tiene cuenta.
     *
     * @return true si la cuenta quedó activa, false en caso contrario
     */
    public boolean reactivarCuenta(int indiceUsuario) {
        Usuario u = consultarUsuario(indiceUsuario);
        if (this.idGestor <= 0 || u == null || u.getCuenta() == null) {
            return false;
        }
        u.getCuenta().setEstado(EstadoCuenta.ACTIVA);
        return true;
    }


    // MÉTODOS SOBRESCRITOS

    /** Devuelve el id del gestor en formato de texto. */
    @Override
    public String toString() {
        return "Gestor Contenido"+ ", Id gestor: " +idGestor;
    }

    // --- EQUALS Y HASHCODE ---

    /** Dos gestores son iguales si tienen el mismo id. */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof GestorContenido g)) {
            return false;
        }
        return this.idGestor == g.idGestor;
    }

    /** Genera el hash con el mismo atributo que usa equals(). */
    @Override
    public int hashCode() {
        return Objects.hash(idGestor);
    }
}