package ec.edu.uce.gestor;

import ec.edu.uce.gestor.Enum.ClasificacionEdad;
import ec.edu.uce.gestor.Enum.EstadoSolicitud;
import ec.edu.uce.gestor.Enum.TipoContenido;
import ec.edu.uce.gestor.Interface.Consumible;
import ec.edu.uce.gestor.Interface.GestionableContenido;
import ec.edu.uce.gestor.Interface.GestionableSolicitudes;
import ec.edu.uce.gestor.Interface.Opinable;
import ec.edu.uce.gestor.Interface.Valorable;
import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.GestorContenido;
import ec.edu.uce.gestor.dominio.Libro;
import ec.edu.uce.gestor.dominio.Opinion;
import ec.edu.uce.gestor.dominio.Pelicula;
import ec.edu.uce.gestor.dominio.Serie;
import ec.edu.uce.gestor.dominio.SolicitudConsumo;
import ec.edu.uce.gestor.dominio.Usuario;
import ec.edu.uce.gestor.dominio.Videojuego;
import java.util.Date;

/**
 * Prueba rápida en consola para demostrar herencia, polimorfismo, interfaces, enums,
 * relaciones (composición, asociación y agregación) y CRUD con arreglos dinámicos.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Herencia, Polimorfismo, Enums, Sobreescritura, Sobrecarga y equals/hashCode
        Contenido c1 = new Libro(1, "Cien anios de soledad", "Gabriel Garcia Marquez", "Novela", new Date(), 300, "Clasico");
        Contenido c2 = new Serie(2, "Breaking Bad", "Vince Gilligan", "Drama", new Date(), 5, 62);
        Contenido c3 = new Pelicula(3, "Interestelar", "Christopher Nolan", "Ciencia Ficcion", new Date(), 169, ClasificacionEdad.ADOLESCENTES);
        Contenido c4 = new Videojuego(4, "The Legend of Zelda", "Nintendo", "Aventura", new Date(), "Nintendo Switch", ClasificacionEdad.MAYORES_10);
        Contenido copiaC1 = new Libro(1, "Cien anios de soledad", "Gabriel Garcia Marquez", "Novela", new Date(), 300, "Clasico");

        System.out.println("=== 1. POLIMORFISMO, INTERFACES Y SOBREESCRITURA ===");
        Consumible[] consumibles = {c1, c2, c3, c4};
        for (Consumible item : consumibles) {
            System.out.println(item + " -> Tiempo estimado: " + item.calcularTiempoConsumo() + " min");
        }
        System.out.println("Misma referencia (==): " + (c1 == copiaC1) + " | equals: " + c1.equals(copiaC1));
        System.out.println("Sobrecarga tiempo en Libro (3 min/pag): " + ((Libro) c1).calcularTiempoConsumo(3) + " min");

        // 2. Relaciones (Composición 1:1 y 1:*, Asociación 1:1, Agregación 1:*) + Interfaces CRUD
        GestorContenido gestor = new GestorContenido(1);
        GestionableContenido catalogo = gestor;

        Usuario usuario = new Usuario("Ana Perez", 1); // Composición 1:1 con Cuenta
        gestor.agregarUsuario(usuario);

        catalogo.agregarContenido(c1);
        catalogo.agregarContenido(c2);
        catalogo.agregarContenido(c3);
        catalogo.agregarContenido(c4);

        // Composición 1:* usando interfaces Opinable y Valorable
        Opinable opinable = c1;
        opinable.agregarOpinion(new Opinion(1, "Excelente novela", "03/12/2026", Opinion.SIN_FECHA_EDICION, usuario, c1));

        Valorable valorable = c1;
        valorable.agregarValoracion(1, 5, "03/12/2026", usuario);
        System.out.println("Promedio valoraciones en '" + c1.getTitulo() + "': " + valorable.calcularPromedioValoraciones());

        // Asociación 1:1 y Agregación 1:* (Usuario -> SolicitudConsumo -> Contenido[])
        GestionableSolicitudes gestorSolicitudes = usuario;

        SolicitudConsumo solicitud = new SolicitudConsumo(
                1, EstadoSolicitud.PENDIENTE,
                new Date(), TipoContenido.LIBRO, usuario
        );

        solicitud.setContenido(c1);
        solicitud.setTituloSolicitado(c1.getTitulo());

        gestorSolicitudes.agregarSolicitud(solicitud);

        System.out.println("\n=== 2. CRUD EN GESTOR (POR OBJETO Y POR ÍNDICE) ===");
        Contenido filtroBreakingBad = new Serie(0, "Breaking Bad", "Vince Gilligan", "Drama", null, 0, 0);
        System.out.println("Consultar por objeto: " + catalogo.consultarContenido(filtroBreakingBad));
        System.out.println("Consultar por posición (0): " + catalogo.consultarContenido(0));

        Contenido c1Editado = new Libro(1, "Cien Anios Edicion Especial", "Gabriel Garcia Marquez", "Novela", new Date(), 320, "Edicion de lujo");
        catalogo.editarContenido(0, c1Editado);
        System.out.println("Después de editar posición 0: " + catalogo.consultarContenido(0).getTitulo());

        catalogo.eliminarContenido(c3); // Elimina Interestelar
        System.out.println("Cantidad en catálogo tras eliminar: " + gestor.getCantidadContenidos());
    }
}