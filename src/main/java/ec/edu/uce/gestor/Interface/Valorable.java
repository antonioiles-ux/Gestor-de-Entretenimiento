package ec.edu.uce.gestor.Interface;

import ec.edu.uce.gestor.dominio.Usuario;
import ec.edu.uce.gestor.dominio.Valoracion;

/**
 * Contrato para los elementos que pueden ser valorados (calificados) por los usuarios.
 * Define el CRUD de valoraciones y el cálculo del promedio.
 */
public interface Valorable {

    /** Verifica si ya existe una valoración igual o del mismo usuario. */
    boolean existeValoracion(Valoracion valoracion);

    /** Agrega una valoración. Devuelve false si es null, no tiene usuario o ya existe. */
    boolean agregarValoracion(Valoracion valoracion);

    /** Crea una valoración a partir de sus datos y la agrega. */
    boolean agregarValoracion(int idValoracion, int calificacion, String fechaValoracion, Usuario usuario);

    /** Devuelve la valoración de la posición indicada o null si está fuera de rango. */
    Valoracion consultarValoracion(int indice);

    /** Devuelve la valoración almacenada igual a la buscada o null si no existe. */
    Valoracion consultarValoracion(Valoracion buscada);

    /** Reemplaza la valoración de la posición indicada por una nueva. */
    boolean editarValoracion(int indice, Valoracion nuevaValoracion);

    /** Busca la valoración actual y la reemplaza por la nueva. */
    boolean editarValoracion(Valoracion actual, Valoracion nuevaValoracion);

    /** Elimina la valoración de la posición indicada y la devuelve (null si el índice es inválido). */
    Valoracion eliminarValoracion(int indice);

    /** Elimina la valoración indicada. Devuelve true si se eliminó. */
    boolean eliminarValoracion(Valoracion valoracion);

    /** Calcula el promedio de las calificaciones; devuelve 0.0 si no hay valoraciones. */
    double calcularPromedioValoraciones();
}
