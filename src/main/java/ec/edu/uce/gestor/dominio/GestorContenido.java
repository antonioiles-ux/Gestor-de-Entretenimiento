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

    //CONSTANTE
    public static final int TAMANIO_INICIAL_ARREGLO = 50;

    //ATRIBUTO
    private int idGestor;

    // RELACIÓN: AGREGACIÓN (Catálogo polimórfico de contenidos)
    private Contenido[] catalogo;
    private int cantidadContenidos;

    // RELACIÓN: ASOCIACIÓN (Usuarios registrados en el sistema)
    private Usuario[] usuarios;
    private int cantidadUsuarios;

    public GestorContenido() {
        this(0);
    }

    public GestorContenido(int idGestor) {

        this.idGestor = idGestor;
        this.catalogo = new Contenido[TAMANIO_INICIAL_ARREGLO];
        this.cantidadContenidos = 0;
        this.usuarios = new Usuario[TAMANIO_INICIAL_ARREGLO];
        this.cantidadUsuarios = 0;
    }

    public int getIdGestor() {
        return idGestor;
    }

    public boolean setIdGestor(int idGestor) {
        if (idGestor <= 0) {
            return false;
        }
        this.idGestor = idGestor;
        return true;
    }

    // Métodos del Diagrama de Clases
    public boolean suspenderCuenta() {
        return this.idGestor > 0;
    }

    public boolean reactivarCuenta() {
        return this.idGestor > 0;
    }

    public boolean eliminarCuenta() {
        return this.idGestor > 0;
    }

    public boolean eliminarOpinion() {
        return this.idGestor > 0;
    }

    // VALIDAR DUPLICADOS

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
     * Devuelve el contenido guardado en una posición específica del arreglo (base 0).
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
     * Sobrecarga: elimina el usuario indicado (buscándolo con equals). Devuelve true si se eliminó.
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

    public int getCantidadUsuarios() {
        return cantidadUsuarios;
    }

    // MÉTODOS DE NEGOCIO
    public boolean suspenderCuenta(int indiceUsuario) {
        Usuario u = consultarUsuario(indiceUsuario);
        if (this.idGestor <= 0 || u == null || u.getCuenta() == null) {
            return false;
        }
        u.getCuenta().setEstado(EstadoCuenta.SUSPENDIDA);
        return true;
    }

    public boolean reactivarCuenta(int indiceUsuario) {
        Usuario u = consultarUsuario(indiceUsuario);
        if (this.idGestor <= 0 || u == null || u.getCuenta() == null) {
            return false;
        }
        u.getCuenta().setEstado(EstadoCuenta.ACTIVA);
        return true;
    }


    @Override
    public String toString() {
        return "Gestor Contenido"+ ", Id gestor: " +idGestor;
    }

    // --- EQUALS Y HASHCODE ---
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

    @Override
    public int hashCode() {
        return Objects.hash(idGestor);
    }
}