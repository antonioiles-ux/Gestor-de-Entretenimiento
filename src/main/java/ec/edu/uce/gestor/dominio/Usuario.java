package ec.edu.uce.gestor.dominio;

import ec.edu.uce.gestor.Enum.EstadoSolicitud;
import ec.edu.uce.gestor.Enum.TipoContenido;
import ec.edu.uce.gestor.Interface.IAdminCrud;
import ec.edu.uce.gestor.Util.Validaciones;

import java.util.Arrays;
import java.util.Date;
import java.util.Objects;
//
/**
 * Representa a un usuario del sistema.
 * - Tiene una relación de Composición 1 a 1 con Cuenta: cada usuario crea su propia cuenta interna.
 * - Tiene una relación de Asociación 1 a muchos con SolicitudConsumo
 * - COMPOSICIÓN 1 a 1, cada usuario crea y posee su propia cuenta
 *   si el usuario desaparece, su cuenta también.
 */

public class Usuario implements IAdminCrud {

    // CONSTANTE
    public static final String NOMBRE_POR_DEFECTO = "Sin nombre";
    public static final int TAMANIO_INICIAL_ARREGLO = 50;

    // ATRIBUTOS
    private String nombreCompleto;
    private final int idUsuario;

    // COMPOSICIÓN (1 a 1), cada usuario crea y posee su propia Cuenta
    private Cuenta cuenta;

    // COMPOSICIÓN (1 a muchos)
    private SolicitudConsumo[] solicitudes;
    private int cantidadSolicitudes;

    // CONSTRUCTORES

    /**
     * Constructor por defecto
     */
    public Usuario() {
        this(NOMBRE_POR_DEFECTO, 0);
    }

    /**
     * Crea un usuario con nombre e id; su cuenta y su arreglo de solicitudes se inicializan aquí.
     */
    public Usuario(String nombreCompleto, int idUsuario) {
        super();
        this.nombreCompleto = nombreCompleto;
        this.idUsuario = idUsuario;
        this.cuenta = new Cuenta();
        this.solicitudes = new SolicitudConsumo[TAMANIO_INICIAL_ARREGLO];
        this.cantidadSolicitudes = 0;
    }

    /**
     * Crea un usuario con nombre, id y una cuenta ya construida.
     */
    public Usuario(String nombreCompleto, int idUsuario, Cuenta cuenta) {
        this(nombreCompleto, idUsuario);
        if (cuenta != null) {
            this.cuenta = cuenta;
        }
    }

    // GETTERS Y SETTERS

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    /**
     * Asigna el nombre solo si contiene únicamente letras.
     */
    public boolean setNombreCompleto(String nombreCompleto) {
        if (!Validaciones.validarLetras(nombreCompleto)) {
            return false;
        }
        this.nombreCompleto = nombreCompleto.trim();
        return true;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public Cuenta getCuenta() {
        return cuenta;
    }

    /**
     * Reemplaza la cuenta solo si la nueva no es null.
     */
    public boolean setCuenta(Cuenta cuenta) {
        if (cuenta == null) {
            return false;
        }
        this.cuenta = cuenta;
        return true;
    }

    /**
     * Devuelve una copia del arreglo de solicitudes.
     */
    public SolicitudConsumo[] getSolicitudes() {
        return Arrays.copyOf(solicitudes, cantidadSolicitudes);
    }

    /**
     * Reemplaza las solicitudes por una copia del arreglo recibido (si no es null).
     */
    public void setSolicitudes(SolicitudConsumo[] solicitudes) {
        if (solicitudes != null) {
            this.solicitudes = Arrays.copyOf(solicitudes, solicitudes.length);
            this.cantidadSolicitudes = solicitudes.length;
        }
    }

    public int getCantidadSolicitudes() {
        return cantidadSolicitudes;
    }

    // CRUD DE SOLICITUDES DE CONSUMO (IAdminCrud)

    /**
     * Verifica si ya existe una solicitud igual (según equals() de SolicitudConsumo) en este usuario.
     */
    @Override
    public boolean existe(Object o) {
        if (!(o instanceof SolicitudConsumo solicitud)) {
            return false;
        }
        for (int i = 0; i < cantidadSolicitudes; i++) {
            SolicitudConsumo actual = solicitudes[i];
            if (actual != null && actual.equals(solicitud)) {
                return true;
            }
            if (actual != null
                    && actual.getEstado() == EstadoSolicitud.PENDIENTE
                    && solicitud.getEstado() == EstadoSolicitud.PENDIENTE
                    && actual.getTipoContenido() != TipoContenido.SIN_ASIGNAR
                    && actual.getTipoContenido() == solicitud.getTipoContenido()
                    && actual.getTituloSolicitado().equalsIgnoreCase(solicitud.getTituloSolicitado())) {
                return true;
            }
        }
        return false;
    }


    /**
     * Agrega una solicitud a este usuario.
     * Falla si es null o si ya existe una igual. Al agregarla, marca a este usuario como solicitante.
     * Si el arreglo se llena, amplía su capacidad usando un arreglo auxiliar.
     *
     * @return true si se agregó, false en caso contrario
     */
    @Override
    public boolean agregar(Object o) {
        if (!(o instanceof SolicitudConsumo solicitud) || existe(solicitud)) {
            return false;
        }
        if (cantidadSolicitudes == solicitudes.length) {
            SolicitudConsumo[] aux = new SolicitudConsumo[solicitudes.length + TAMANIO_INICIAL_ARREGLO];
            for (int i = 0; i < cantidadSolicitudes; i++) {
                aux[i] = solicitudes[i];
            }
            solicitudes = aux;
        }
        solicitud.setSolicitante(this);
        solicitudes[cantidadSolicitudes] = solicitud;
        cantidadSolicitudes++;
        return true;
    }

    /**
     * Crea una solicitud a partir de sus datos y la agrega a este usuario.
     * La fecha se asigna automáticamente con la fecha actual.
     * Delega en agregar(Object), que verifica que no exista una igual.
     *
     * @return true si se agregó, false si estaba duplicada
     */
    public boolean agregar(int idSolicitud, EstadoSolicitud estado, TipoContenido tipoContenido) {
        SolicitudConsumo nueva = new SolicitudConsumo(idSolicitud, estado, new Date(), tipoContenido);
        return agregar(nueva);
    }

    // Consultar

    /**
     * Devuelve la solicitud en la posición indicada (desde 0) o null si está fuera de rango.
     */
    @Override
    public SolicitudConsumo consultar(int indice) {
        if (indice >= 0 && indice < cantidadSolicitudes) {
            return solicitudes[indice];
        }
        return null;
    }

    /**
     * Devuelve la solicitud almacenada que sea igual a la buscada, o null si no existe.
     */
    @Override
    public SolicitudConsumo consultar(Object o) {
        if (!(o instanceof SolicitudConsumo buscada)) {
            return null;
        }
        for (int i = 0; i < cantidadSolicitudes; i++) {
            if (solicitudes[i] != null && solicitudes[i].equals(buscada)) {
                return solicitudes[i];
            }
        }
        return null;
    }

    /**
     * Reemplaza la solicitud de la posición indicada por una nueva.
     * Falla si el índice es inválido, si la nueva es null o si ya existe otra igual.
     */
    @Override
    public boolean editar(int indice, Object nuevo) {
        if (indice < 0 || indice >= cantidadSolicitudes || !(nuevo instanceof SolicitudConsumo nuevaSolicitud)) {
            return false;
        }
        if (!solicitudes[indice].equals(nuevaSolicitud) && existe(nuevaSolicitud)) {
            return false;
        }
        nuevaSolicitud.setSolicitante(this);
        solicitudes[indice] = nuevaSolicitud;
        return true;
    }

    /**
     * Busca la solicitud actual y la reemplaza por la nueva (delegando en la versión por índice).
     */
    @Override
    public boolean editar(Object actual, Object nuevo) {
        if (!(actual instanceof SolicitudConsumo objetoActual) || !(nuevo instanceof SolicitudConsumo nuevaSolicitud)) {
            return false;
        }
        for (int i = 0; i < cantidadSolicitudes; i++) {
            if (solicitudes[i] != null && solicitudes[i].equals(objetoActual)) {
                return editar(i, nuevaSolicitud);
            }
        }
        return false;
    }

    /**
     * Cambia el estado de la solicitud en la posición indicada y actualiza su fecha a hoy.
     *
     * @return true si el estado fue válido y se aplicó
     */
    public boolean actualizarEstadoSolicitud(int indice, EstadoSolicitud nuevoEstado) {
        SolicitudConsumo encontrada = consultar(indice);
        if (encontrada == null || nuevoEstado == null) {
            return false;
        }
        if (encontrada.setEstado(nuevoEstado)) {
            encontrada.setFechaSolicitud(new Date());
            return true;
        }
        return false;
    }

    /**
     * Cambia el estado de la solicitud indicada.
     */
    public boolean actualizarEstadoSolicitud(SolicitudConsumo solicitud, EstadoSolicitud nuevoEstado) {
        if (solicitud == null || nuevoEstado == null) {
            return false;
        }
        for (int i = 0; i < cantidadSolicitudes; i++) {
            if (solicitudes[i] != null && solicitudes[i].equals(solicitud)) {
                return actualizarEstadoSolicitud(i, nuevoEstado);
            }
        }
        return false;
    }

    // Eliminar

    /**
     * Elimina la solicitud de la posición indicada y la devuelve.
     * Construye un arreglo nuevo sin dejar huecos.
     *
     * @return la solicitud eliminada o null si el índice es inválido
     */
    @Override
    public SolicitudConsumo eliminar(int indice) {
        if (indice < 0 || indice >= cantidadSolicitudes) {
            return null;
        }
        SolicitudConsumo eliminada = solicitudes[indice];
        SolicitudConsumo[] aux = new SolicitudConsumo[solicitudes.length];
        for (int i = 0, j = 0; i < cantidadSolicitudes; i++) {
            if (i != indice) {
                aux[j++] = solicitudes[i];
            }
        }
        solicitudes = aux;
        cantidadSolicitudes--;
        return eliminada;
    }

    /**
     * Elimina la solicitud indicada (buscándola con equals). Devuelve true si se eliminó.
     */
    @Override
    public boolean eliminar(Object o) {
        if (!(o instanceof SolicitudConsumo solicitud)) {
            return false;
        }
        for (int i = 0; i < cantidadSolicitudes; i++) {
            if (solicitudes[i] != null && solicitudes[i].equals(solicitud)) {
                eliminar(i);
                return true;
            }
        }
        return false;
    }

    // MÉTODOS SOBRESCRITOS

    /**
     * Dos usuarios son iguales si tienen el mismo nombre completo y la misma cuenta.
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Usuario u)) {
            return false;
        }
        return Objects.equals(this.nombreCompleto, u.nombreCompleto)
                && Objects.equals(this.cuenta, u.cuenta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombreCompleto, cuenta);
    }

    @Override
    public String toString() {
        return "Id: " + this.getIdUsuario() + ", Nombre: " + this.getNombreCompleto();
    }
}
