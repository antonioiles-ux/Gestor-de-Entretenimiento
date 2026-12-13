package ec.edu.uce.gestor.dominio;

import java.util.Arrays;
import java.util.Objects;

/**
 * Clase central que administra el catálogo de contenidos y la lista de usuarios del sistema.
 * Maneja dos arreglos (relación uno a muchos)
 * - catalogo: guarda cualquier subtipo de Contenido (Libro, Pelicula, Serie, Videojuego).
 * - usuarios: guarda los usuarios registrados en la plataforma.
 */
public class GestorContenido {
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
        this.catalogo = new Contenido[50];
        this.cantidadContenidos = 0;
        this.usuarios = new Usuario[50];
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

    //Crear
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
     * Registra un usuario nuevo si no tiene ID ni correo repetido.
     * Cuando el arreglo está lleno, lo amplía con Arrays.copyOf antes de guardarlo.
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

    public boolean agregarUsuario(Usuario usuario) {
        if (usuario == null || existeUsuario(usuario)) {
            return false;
        }
        if (cantidadUsuarios == usuarios.length) {
            usuarios = Arrays.copyOf(usuarios, usuarios.length + 1);
        }
        usuarios[cantidadUsuarios] = usuario;
        cantidadUsuarios++;
        return true;
    }

    /**
     * Busca un usuario por su ID numérico.
     */
    public Usuario buscarUsuario(int idUsuario) {
        for (int i = 0; i < cantidadUsuarios; i++) {
            if (usuarios[i].getIdUsuario() == idUsuario) {
                return usuarios[i];
            }
        }
        return null;
    }

    /**
     * Sobrecarga: busca un usuario por su nombre completo (búsqueda por atributo de negocio).
     */
    public Usuario buscarUsuario(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            return null;
        }
        for (int i = 0; i < cantidadUsuarios; i++) {
            if (usuarios[i].getNombreCompleto() != null
                    && usuarios[i].getNombreCompleto().trim().equalsIgnoreCase(nombreCompleto.trim())) {
                return usuarios[i];
            }
        }
        return null;
    }

    /**
     * Devuelve el usuario ubicado en la posición indicada del arreglo (base 0).
     */
    public Usuario buscarUsuarioPorPosicion(int posicion) {
        if (posicion < 0 || posicion >= cantidadUsuarios) {
            return null;
        }
        return usuarios[posicion];
    }

    public Usuario buscarUsuarioPorCorreo(String correo) {
        if (correo == null) {
            return null;
        }
        for (int i = 0; i < cantidadUsuarios; i++) {
            Cuenta c = usuarios[i].getCuenta();
            if (c != null && correo.trim().equalsIgnoreCase(c.getCorreoElectronico())) {
                return usuarios[i];
            }
        }
        return null;
    }

    public boolean actualizarNombreUsuario(int idUsuario, String nuevoNombre) {
        Usuario u = buscarUsuario(idUsuario);
        return u != null && u.setNombreCompleto(nuevoNombre);
    }

    /**
     * Modifica el nombre completo del usuario ubicado en la posición indicada.
     */
    public boolean editarUsuarioPorPosicion(int posicion, String nuevoNombre) {
        Usuario u = buscarUsuarioPorPosicion(posicion);
        return u != null && u.setNombreCompleto(nuevoNombre);
    }

    /**
     * Elimina un usuario por ID, corre los siguientes a la izquierda
     * y recorta el arreglo con Arrays.copyOf.
     */
    public boolean eliminarUsuario(int idUsuario) {
        for (int i = 0; i < cantidadUsuarios; i++) {
            if (usuarios[i].getIdUsuario() == idUsuario) {
                for (int j = i; j < cantidadUsuarios - 1; j++) {
                    usuarios[j] = usuarios[j + 1];
                }
                cantidadUsuarios--;
                usuarios = Arrays.copyOf(usuarios, cantidadUsuarios);
                return true;
            }
        }
        return false;
    }

    /**
     * Sobrecarga: busca un usuario por su nombre completo y lo elimina del arreglo.
     */
    public boolean eliminarUsuario(String nombreCompleto) {
        Usuario u = buscarUsuario(nombreCompleto);
        return u != null && eliminarUsuario(u.getIdUsuario());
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

    // Sobrecargas para suspender/reactivar usuarios específicos del arreglo
    public boolean suspenderCuenta(int idUsuario) {
        Usuario u = buscarUsuario(idUsuario);
        if (this.idGestor <= 0 || u == null || u.getCuenta() == null) {
            return false;
        }
        u.getCuenta().setActiva(false);
        return true;
    }

    public boolean reactivarCuenta(int idUsuario) {
        Usuario u = buscarUsuario(idUsuario);
        if (this.idGestor <= 0 || u == null || u.getCuenta() == null) {
            return false;
        }
        u.getCuenta().setActiva(true);
        return true;
    }

}