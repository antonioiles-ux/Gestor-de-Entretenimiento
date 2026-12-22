package ec.edu.uce.gestor.dominio;

import ec.edu.uce.gestor.Enum.EstadoCuenta;
import ec.edu.uce.gestor.Interface.IAdminCrud;

import java.util.Arrays;
import java.util.Objects;

/**
 * Clase central que administra el catálogo de contenidos y la lista de usuarios del sistema.
 * Maneja dos arreglos (relación uno a muchos)
 * - catalogo: guarda cualquier subtipo de Contenido (Libro, Pelicula, Serie, Videojuego).
 * - usuarios: guarda los usuarios registrados en la plataforma.
 */
public class GestorContenido implements IAdminCrud {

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

    // CRUD DEL CATÁLOGO (IAdminCrud)
    // VALIDAR DUPLICADOS

    @Override
    public boolean existe(Object o) {
        if ((o != null && (o instanceof Contenido contenido))) {

            for (int i = 0; i < cantidadContenidos; i++) {
                if (catalogo[i].equals(contenido)) {
                    return true;
                }
//            if (catalogo[i].getTitulo() != null && contenido.getTitulo() != null
//                    && catalogo[i].getAutor() != null && contenido.getAutor() != null
//                    && catalogo[i].getTitulo().equalsIgnoreCase(contenido.getTitulo())
//                    && catalogo[i].getAutor().equalsIgnoreCase(contenido.getAutor())) {
//                return true;
            }
        }
        return false;
    }

    /**
     * Añade un contenido al catálogo si no es nulo ni está repetido (según equals o por título + autor).
     * Si el arreglo ya no tiene espacio, lo agranda con Arrays.copyOf antes de guardarlo.
     */
    @Override
    public boolean agregar(Object o) {
        if (!(o instanceof Contenido contenido) || existe(contenido)) {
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
     * Sobrecarga: busca un contenido por objeto.
     * Aplica el enfoque del modelo de negocio (buscar por nombre en lugar de ID).
     */
    @Override
    public Contenido consultar(Object o) {
        if (!(o instanceof Contenido buscado)) {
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
    @Override
    public Contenido consultar(int indice) {
        if (indice >= 0 && indice < cantidadContenidos) {
            return catalogo[indice];
        }
        return null;
    }

    //Editar
    /**
     * Sobrecarga: busca el contenido por la posicion o el objeto.
     */
    @Override
    public boolean editar(Object actual, Object nuevo) {
        if (!(actual instanceof Contenido objetoActual) || !(nuevo instanceof Contenido nuevoContenido)) {
            return false;
        }

        for (int i = 0; i < cantidadContenidos; i++) {
            if (catalogo[i] != null && catalogo[i].equals(objetoActual)) {
                return editar(i, nuevoContenido);
            }
        }

        return false;
    }

    /**
     * Cambia el contenido ubicado en la posición indicada del arreglo.
     */
    @Override
    public boolean editar(int indice, Object nuevo) {
        if (indice < 0 || indice >= cantidadContenidos || !(nuevo instanceof Contenido nuevoContenido)) {
            return false;
        }

        if (!catalogo[indice].equals(nuevoContenido)
                && existe(nuevoContenido)) {
            return false;
        }

        catalogo[indice] = nuevoContenido;
        return true;
    }

    //Eliminar
    /**
     * Quita un contenido del catálogo por la posicion o el objeto, mueve los demás a la izquierda
     * y construye un arreglo de tamaño exacto.
     */
    @Override
    public Contenido eliminar(int indice) {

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
    @Override
    public boolean eliminar(Object o) {
        if (!(o instanceof Contenido contenido)) {
            return false;
        }

        for (int i = 0; i < cantidadContenidos; i++) {
            if (catalogo[i] != null && catalogo[i].equals(contenido)) {
                eliminar(i);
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
     * Verifica si ya existe un usuario con el mismo objeto o correo registrado.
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
     * Agrega un usuario usando el contador cantidadUsuarios.
     * Si se llena la capacidad inicial, amplía el arreglo con un auxiliar.
     */
    public boolean agregarUsuario(Usuario usuario) {
        if (usuario == null || existeUsuario(usuario)) {
            return false;
        }
        if (cantidadUsuarios == usuarios.length) {
            Usuario[] aux = new Usuario[usuarios.length + TAMANIO_INICIAL_ARREGLO];
            for (int i = 0; i < cantidadUsuarios; i++) {
                aux[i] = usuarios[i];
            }
            usuarios = aux;
        }
        usuarios[cantidadUsuarios] = usuario;
        cantidadUsuarios++;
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
     * Devuelve el usuario en la posición indicada (desde 0) dentro del rango activo.
     */
    public Usuario consultarUsuario(int indice) {
        if (indice >= 0 && indice < cantidadUsuarios) {
            return usuarios[indice];
        }
        return null;
    }

    /**
     * Devuelve el usuario almacenado que sea igual al buscado, o null si no existe.
     */
    public Usuario consultarUsuario(Usuario buscado) {
        if (buscado == null) {
            return null;
        }
        for (int i = 0; i < cantidadUsuarios; i++) {
            if (usuarios[i] != null && usuarios[i].equals(buscado)) {
                return usuarios[i];
            }
        }
        return null;
    }

    /**
     * Reemplaza el usuario de la posición indicada por uno nuevo.
     */
    public boolean editarUsuario(int indice, Usuario nuevoUsuario) {
        if (indice < 0 || indice >= cantidadUsuarios || nuevoUsuario == null) {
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
        for (int i = 0; i < cantidadUsuarios; i++) {
            if (usuarios[i] != null && usuarios[i].equals(actual)) {
                return editarUsuario(i, nuevoUsuario);
            }
        }
        return false;
    }

    /**
     * Elimina el usuario de la posición indicada usando un arreglo auxiliar
     * para compactar sin dejar huecos y decrementa cantidadUsuarios.
     */
    public Usuario eliminarUsuario(int indice) {
        if (indice < 0 || indice >= cantidadUsuarios) {
            return null;
        }
        Usuario eliminado = usuarios[indice];
        Usuario[] aux = new Usuario[usuarios.length];
        for (int i = 0, j = 0; i < cantidadUsuarios; i++) {
            if (i != indice) {
                aux[j++] = usuarios[i];
            }
        }

        usuarios = aux;
        cantidadUsuarios--;
        return eliminado;
    }

    /**
     * Sobrecarga: elimina el usuario indicado (buscándolo con equals). Devuelve true si se eliminó.
     */
    public boolean eliminarUsuario(Usuario usuario) {
        if (usuario == null) {
            return false;
        }
        for (int i = 0; i < cantidadUsuarios; i++) {
            if (usuarios[i] != null && usuarios[i].equals(usuario)) {
                eliminarUsuario(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Devuelve una copia limpia del arreglo con solo los usuarios activos.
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