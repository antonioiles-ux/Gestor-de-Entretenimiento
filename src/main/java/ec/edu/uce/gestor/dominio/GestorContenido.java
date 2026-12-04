package ec.edu.uce.gestor.dominio;

import java.util.Arrays;
import java.util.Objects;

/**
 * Gestor central del sistema.
 * <p>Representa relaciones uno a muchos mediante arreglos con redimensionamiento dinámico ({@code Arrays.copyOf}):
 * <b>Agregación</b> con {@link Contenido} ({@code catalogo}) y <b>Asociación</b> con {@link Usuario} ({@code usuarios}).</p>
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
            if (actual.getTitulo() != null && contenido.getTitulo() != null
                    && actual.getAutor() != null && contenido.getAutor() != null) {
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
     * Agrega un contenido al catálogo, redimensionando el arreglo con {@code Arrays.copyOf} si está lleno.
     *
     * @param contenido contenido polimórfico a registrar
     * @return {@code true} si se agregó; {@code false} si es nulo o duplicado
     */
    public boolean agregarContenido(Contenido contenido) {
        if (contenido == null || esDuplicadoEnCatalogo(contenido)) {
            return false;
        }
        if (cantidadContenidos == catalogo.length) {
            catalogo = Arrays.copyOf(catalogo, catalogo.length + 1);
        }
        catalogo[cantidadContenidos++] = contenido;
        return true;
    }

    /**
     * Busca un contenido por su ID.
     *
     * @param idContenido identificador del contenido
     * @return el contenido o {@code null} si no existe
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
     * Sobrecarga: busca un contenido por su título (atributo natural de negocio).
     *
     * @param titulo título del contenido
     * @return el contenido encontrado o {@code null} si no existe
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
     * Devuelve un contenido por su posición en el arreglo.
     *
     * @param posicion índice en base 0
     * @return contenido en esa posición o {@code null} si el índice es inválido
     */
    public Contenido buscarContenidoPorPosicion(int posicion) {
        if (posicion < 0 || posicion >= cantidadContenidos) {
            return null;
        }
        return catalogo[posicion];
    }

    /**
     * Edita el título de un contenido buscándolo por su ID.
     *
     * @param idContenido identificador del contenido
     * @param nuevoTitulo nuevo título
     * @return {@code true} si se actualizó
     */
    public boolean editarContenido(int idContenido, String nuevoTitulo) {
        Contenido c = buscarContenido(idContenido);
        return c != null && c.setTitulo(nuevoTitulo);
    }

    /**
     * Sobrecarga: edita el título de un contenido buscándolo por su título actual.
     *
     * @param tituloActual título actual del contenido
     * @param nuevoTitulo nuevo título
     * @return {@code true} si se actualizó
     */
    public boolean editarContenido(String tituloActual, String nuevoTitulo) {
        Contenido c = buscarContenido(tituloActual);
        return c != null && c.setTitulo(nuevoTitulo);
    }

    /**
     * Edita el título de un contenido por su posición en el arreglo.
     *
     * @param posicion índice en base 0
     * @param nuevoTitulo nuevo título
     * @return {@code true} si se actualizó
     */
    public boolean editarContenidoPorPosicion(int posicion, String nuevoTitulo) {
        Contenido c = buscarContenidoPorPosicion(posicion);
        return c != null && c.setTitulo(nuevoTitulo);
    }

    /**
     * Elimina un contenido por ID desplazando elementos y redimensionando con {@code Arrays.copyOf}.
     *
     * @param idContenido identificador del contenido
     * @return {@code true} si se eliminó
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
     * Sobrecarga: elimina un contenido por su título (atributo natural de negocio).
     *
     * @param titulo título del contenido
     * @return {@code true} si se eliminó
     */
    public boolean eliminarContenido(String titulo) {
        Contenido c = buscarContenido(titulo);
        return c != null && eliminarContenido(c.getIdContenido());
    }

    /**
     * Lista los contenidos activos usando {@code Arrays.copyOf}.
     *
     * @return copia exacta del catálogo activo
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
     * Registra un usuario en el arreglo, redimensionándolo con {@code Arrays.copyOf} si está lleno.
     *
     * @param usuario usuario a registrar
     * @return {@code true} si se registró; {@code false} si es nulo o duplicado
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
     * Busca un usuario por su ID.
     *
     * @param idUsuario identificador del usuario
     * @return usuario encontrado o {@code null} si no existe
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
     * Sobrecarga: busca un usuario por su nombre completo (atributo natural de negocio).
     *
     * @param nombreCompleto nombre completo del usuario
     * @return usuario encontrado o {@code null} si no existe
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
     * Devuelve un usuario por su posición en el arreglo.
     *
     * @param posicion índice en base 0
     * @return usuario en esa posición o {@code null} si el índice es inválido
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
     * Edita el nombre completo de un usuario por su posición en el arreglo.
     *
     * @param posicion índice en base 0
     * @param nuevoNombre nuevo nombre completo
     * @return {@code true} si se actualizó
     */
    public boolean editarUsuarioPorPosicion(int posicion, String nuevoNombre) {
        Usuario u = buscarUsuarioPorPosicion(posicion);
        return u != null && u.setNombreCompleto(nuevoNombre);
    }

    /**
     * Elimina un usuario por ID desplazando elementos y redimensionando con {@code Arrays.copyOf}.
     *
     * @param idUsuario identificador del usuario
     * @return {@code true} si se eliminó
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
     * Sobrecarga: elimina un usuario por su nombre completo.
     *
     * @param nombreCompleto nombre completo del usuario
     * @return {@code true} si se eliminó
     */
    public boolean eliminarUsuario(String nombreCompleto) {
        Usuario u = buscarUsuario(nombreCompleto);
        return u != null && eliminarUsuario(u.getIdUsuario());
    }

    /**
     * Lista los usuarios registrados usando {@code Arrays.copyOf}.
     *
     * @return copia del arreglo de usuarios activos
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