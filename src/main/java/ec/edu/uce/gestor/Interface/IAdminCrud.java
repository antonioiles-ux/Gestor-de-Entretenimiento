package ec.edu.uce.gestor.Interface;

public interface IAdminCrud {

    boolean existe(Object o);

    boolean agregar(Object o);

    Object consultar(int indice);

    Object consultar(Object o);

    boolean editar(int indice, Object nuevo);

    boolean editar(Object actual, Object nuevo);

    Object eliminar(int indice);

    boolean eliminar(Object o);
}