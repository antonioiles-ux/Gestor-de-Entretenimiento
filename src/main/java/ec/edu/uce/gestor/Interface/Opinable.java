package ec.edu.uce.gestor.Interface;

import ec.edu.uce.gestor.dominio.Opinion;
import ec.edu.uce.gestor.dominio.Usuario;

/**
 * Contrato para los elementos que pueden recibir opiniones de los usuarios.
 * Define el CRUD de opiniones: crear, consultar, editar y eliminar.
 */
public interface Opinable {

    /** Verifica si ya existe una opinión igual (mismo comentario o mismo usuario). */
    boolean existeOpinion(Opinion opinion);

    /** Agrega una opinión. Devuelve false si es null o ya existe una igual. */
    boolean agregarOpinion(Opinion opinion);

    /** Crea una opinión a partir de sus datos y la agrega. */
    boolean agregarOpinion(int idOpinion, String comentario, String fechaRegistroOp,
                           String fechaEdicion, Usuario usuario);

    /** Devuelve la opinión de la posición indicada o null si está fuera de rango. */
    Opinion consultarOpinion(int indice);

    /** Devuelve la opinión almacenada igual a la buscada o null si no existe. */
    Opinion consultarOpinion(Opinion buscada);

    /** Reemplaza la opinión de la posición indicada por una nueva. */
    boolean editarOpinion(int indice, Opinion nuevaOpinion);

    /** Busca la opinión actual y la reemplaza por la nueva. */
    boolean editarOpinion(Opinion actual, Opinion nuevaOpinion);

    /** Elimina la opinión de la posición indicada y la devuelve (null si el índice es inválido). */
    Opinion eliminarOpinion(int indice);

    /** Elimina la opinión indicada. Devuelve true si se eliminó. */
    boolean eliminarOpinion(Opinion opinion);
}
