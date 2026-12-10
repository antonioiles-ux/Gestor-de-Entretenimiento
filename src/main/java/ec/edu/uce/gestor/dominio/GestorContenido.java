package ec.edu.uce.gestor.dominio;

import java.util.Arrays;
import java.util.Objects;

/**
 * Clase central que administra el catálogo de contenidos y la lista de usuarios del sistema.
 * Maneja dos arreglos (relación uno a muchos) que se redimensionan con Arrays.copyOf:
 * - catalogo (Agregación): guarda cualquier subtipo de Contenido (Libro, Pelicula, Serie, Videojuego).
 * - usuarios (Asociación): guarda los usuarios registrados en la plataforma.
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

    // =========================================================================
    // MÉTODOS AUXILIARES PARA VALIDAR DUPLICADOS
    // =========================================================================

    private boolean esDuplicadoEnCatalogo(Contenido contenido) {
        for (int i = 0; i < cantidadContenidos; i++) {
            Contenido actual = catalogo[i];
            if (actual.getIdContenido() == contenido.getIdContenido()) {
                return true;
            }
            if (actual.getTitulo() != null && contenido.getTitulo() != null && actual.getAutor() != null && contenido.getAutor() != null) {
                boolean mismoTitulo = actual.getTitulo().trim().equalsIgnoreCase(contenido.getTitulo().trim());
                boolean mismoAutor = actual.getAutor().trim().equalsIgnoreCase(contenido.getAutor().trim());
                if (mismoTitulo && mismoAutor) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean esUsuarioDuplicado(Usuario usuario) {
        if (buscarUsuario(usuario.getIdUsuario()) != null) {
            return true;
        }
        if (usuario.getCuenta() != null) {
            String correo = usuario.getCuenta().getCorreoElectronico();
            if (correo != null && !correo.equalsIgnoreCase("sin correo") && buscarUsuarioPorCorreo(correo) != null) {
                return true;
            }
        }
        return false;
    }

    // =========================================================================
    // AGREGACIÓN: GESTIÓN DE CONTENIDOS (Contenido[]) - CRUD CON Arrays.copyOf
    // =========================================================================

    /**
     * Añade un contenido al catálogo si no es nulo ni está repetido (por ID o por título + autor).
     * Si el arreglo ya no tiene espacio, lo agranda con Arrays.copyOf antes de guardarlo.
     */
    public boolean agregarContenido(Contenido contenido) {
        if (contenido == null || esDuplicadoEnCatalogo(contenido)) {
            return false;
        }
        if (cantidadContenidos == catalogo.length) {
            catalogo = Arrays.copyOf(catalogo, cantidadContenidos + 1);
        }
        catalogo[cantidadContenidos] = contenido;
        cantidadContenidos++;
        return true;
    }

    /**
     * Busca un contenido recorriendo el catálogo y comparando su ID.
     */
    public Contenido buscarContenido(int idContenido) {
        for (int i = 0; i < cantidadContenidos; i++) {
            if (catalogo[i].getIdContenido() == idContenido) {
                return catalogo[i];
            }
        }
        return null;
    }

    /**
     * Sobrecarga: busca un contenido por su título sin importar mayúsculas o espacios extras.
     * Aplica el enfoque del modelo de negocio (buscar por nombre en lugar de ID).
     */
    public Contenido buscarContenido(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            return null;
        }
        for (int i = 0; i < cantidadContenidos; i++) {
            if (catalogo[i].getTitulo() != null
                    && catalogo[i].getTitulo().trim().equalsIgnoreCase(titulo.trim())) {
                return catalogo[i];
            }
        }
        return null;
    }

    /**
     * Devuelve el contenido guardado en una posición específica del arreglo (base 0).
     */
    public Contenido buscarContenidoPorPosicion(int posicion) {
        if (posicion < 0 || posicion >= cantidadContenidos) {
            return null;
        }
        return catalogo[posicion];
    }

    /**
     * Busca el contenido por ID y cambia su título si el nuevo texto es válido.
     */
    public boolean editarContenido(int idContenido, String nuevoTitulo) {
        Contenido c = buscarContenido(idContenido);
        return c != null && c.setTitulo(nuevoTitulo);
    }

    /**
     * Sobrecarga: busca el contenido por su título actual y lo reemplaza por el nuevo título.
     */
    public boolean editarContenido(String tituloActual, String nuevoTitulo) {
        Contenido c = buscarContenido(tituloActual);
        return c != null && c.setTitulo(nuevoTitulo);
    }

    /**
     * Cambia el título del contenido ubicado en la posición indicada del arreglo.
     */
    public boolean editarContenidoPorPosicion(int posicion, String nuevoTitulo) {
        Contenido c = buscarContenidoPorPosicion(posicion);
        return c != null && c.setTitulo(nuevoTitulo);
    }

    /**
     * Quita un contenido del catálogo por ID, mueve los demás a la izquierda
     * y recorta el arreglo al tamaño exacto con Arrays.copyOf.
     */
    public boolean eliminarContenido(int idContenido) {
        for (int i = 0; i < cantidadContenidos; i++) {
            if (catalogo[i].getIdContenido() == idContenido) {
                for (int j = i; j < cantidadContenidos - 1; j++) {
                    catalogo[j] = catalogo[j + 1];
                }
                cantidadContenidos--;
                catalogo = Arrays.copyOf(catalogo, cantidadContenidos);
                return true;
            }
        }
        return false;
    }

    /**
     * Sobrecarga: busca el contenido por su título y lo elimina del catálogo.
     */
    public boolean eliminarContenido(String titulo) {
        Contenido c = buscarContenido(titulo);
        return c != null && eliminarContenido(c.getIdContenido());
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

    // =========================================================================
    // ASOCIACIÓN: GESTIÓN DE USUARIOS (Usuario[]) - CRUD CON Arrays.copyOf
    // =========================================================================

    /**
     * Registra un usuario nuevo si no tiene ID ni correo repetido.
     * Cuando el arreglo está lleno, lo amplía con Arrays.copyOf antes de guardarlo.
     */
    public boolean agregarUsuario(Usuario usuario) {
        if (usuario == null || esUsuarioDuplicado(usuario)) {
            return false;
        }
        if (cantidadUsuarios == usuarios.length) {
            usuarios = Arrays.copyOf(usuarios, usuarios.length + 1);
        }
        usuarios[cantidadUsuarios++] = usuario;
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