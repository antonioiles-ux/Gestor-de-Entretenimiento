package ec.edu.uce.gestor.Interface;

import ec.edu.uce.gestor.dominio.Contenido;

public interface GestionableContenido {

    boolean existeContenido(Contenido contenido);

    boolean agregarContenido(Contenido contenido);

    Contenido consultarContenido(int indice);

    Contenido consultarContenido(Contenido contenido);

    boolean editarContenido(int indice, Contenido contenido);

    boolean editarContenido(Contenido actual, Contenido nuevoContenido);

    Contenido eliminarContenido(int indice);

    boolean eliminarContenido(Contenido contenido);
}
