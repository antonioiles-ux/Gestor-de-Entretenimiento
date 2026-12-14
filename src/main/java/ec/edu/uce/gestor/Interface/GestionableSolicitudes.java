package ec.edu.uce.gestor.Interface;

import ec.edu.uce.gestor.dominio.SolicitudConsumo;

public interface GestionableSolicitudes {

    boolean existeSolicitud(SolicitudConsumo solicitud);

    boolean agregarSolicitud(SolicitudConsumo solicitud);

    SolicitudConsumo consultarSolicitud(int indice);

    SolicitudConsumo consultarSolicitud(SolicitudConsumo solicitud);

    boolean editarSolicitud(int indice, SolicitudConsumo solicitud);

    boolean editarSolicitud(SolicitudConsumo actual, SolicitudConsumo nuevaSolicitud);

    SolicitudConsumo eliminarSolicitud(int indice);

    boolean eliminarSolicitud(SolicitudConsumo solicitud);
}
