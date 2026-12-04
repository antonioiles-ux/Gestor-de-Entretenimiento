package ec.edu.uce.gestor;

import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.GestorContenido;
import ec.edu.uce.gestor.dominio.Libro;
import ec.edu.uce.gestor.dominio.Opinion;
import ec.edu.uce.gestor.dominio.Pelicula;
import ec.edu.uce.gestor.dominio.Serie;
import ec.edu.uce.gestor.dominio.SolicitudConsumo;
import ec.edu.uce.gestor.dominio.Usuario;
import java.util.Date;

/**
 * Prueba rápida en consola para demostrar herencia, polimorfismo, relaciones
 * (composición, asociación y agregación) y el CRUD con redimensionamiento Arrays.copyOf.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Herencia, Polimorfismo, Sobreescritura, Sobrecarga y equals/hashCode
        Contenido c1 = new Libro(1, "Cien anios de soledad", "Gabriel Garcia Marquez", "Novela", new Date(), 300, "Clasico");
        Contenido c2 = new Serie(2, "Breaking Bad", "Vince Gilligan", "Drama", new Date(), 5, 62);
        Contenido c3 = new Pelicula(3, "Interestelar", "Christopher Nolan", "Ciencia Ficcion", new Date(), 169, "PG-13");
        Contenido copiaC1 = new Libro(1, "Cien anios de soledad", "Gabriel Garcia Marquez", "Novela", new Date(), 300, "Clasico");

        System.out.println("=== 1. POLIMORFISMO Y SOBREESCRITURA ===");
        System.out.println(c1 + " -> " + c1.calcularTiempoConsumo() + " min");
        System.out.println(c2 + " -> " + c2.calcularTiempoConsumo() + " min");
        System.out.println("Misma referencia (==): " + (c1 == copiaC1) + " | equals: " + c1.equals(copiaC1));
        System.out.println("Sobrecarga ficha: " + c1.obtenerFicha(true));

        // 2. Relaciones (Composición 1:1 y 1:*, Asociación 1:1, Agregación 1:*) + CRUD
        GestorContenido gestor = new GestorContenido(1);
        Usuario usuario = new Usuario("Ana Perez", 1); // Composición 1:1 con Cuenta
        gestor.agregarUsuario(usuario);

        gestor.agregarContenido(c1);
        gestor.agregarContenido(c2);
        gestor.agregarContenido(c3);

        // Composición 1:* (Contenido -> Opinion[])
        c1.agregarOpinion(new Opinion(1, "Excelente novela", "03/12/2026", "03/12/2026", usuario, c1));

        // Asociación 1:1 y Agregación 1:* (Usuario -> SolicitudConsumo -> Contenido[])
        SolicitudConsumo solicitud = new SolicitudConsumo(1, "Pendiente", new Date(), "Libro", usuario);
        solicitud.agregarContenido(c1);
        usuario.agregarSolicitud(solicitud);

        System.out.println("\n=== 2. CRUD EN GESTOR (BUSCAR POR NOMBRE Y POSICIÓN) ===");
        System.out.println("Buscar por título: " + gestor.buscarContenido("Breaking Bad"));
        System.out.println("Buscar por posición (0): " + gestor.buscarContenidoPorPosicion(0));
        gestor.editarContenidoPorPosicion(0, "Cien Anios Edicion Especial");
        System.out.println("Después de editar posición 0: " + gestor.buscarContenidoPorPosicion(0).getTitulo());
        gestor.eliminarContenido("Interestelar");
        System.out.println("Cantidad en catálogo tras eliminar con Arrays.copyOf: " + gestor.getCantidadContenidos());
    }
}