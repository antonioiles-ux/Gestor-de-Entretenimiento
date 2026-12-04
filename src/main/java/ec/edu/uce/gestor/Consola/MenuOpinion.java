package ec.edu.uce.gestor.Consola;

import ec.edu.uce.gestor.Util.Validaciones;
import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.Opinion;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

/**
 * Menú de consola para consultar, escribir, editar y eliminar opiniones.
 * Muestra la asociación 1 a 1 de la opinión con su autor y la composición 1 a muchos dentro de Contenido.
 */
public class MenuOpinion {

    private static int contadorIdOpinion = 1;

    /**
     * Muestra el menú de opiniones usando switch clásico y respetando las reglas del administrador.
     */
    public static void mostrarMenu() {
        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n=== GESTIONAR OPINIONES ===");
            System.out.println("1. Consultar Opiniones");
            System.out.println("2. Escribir Opinión");
            System.out.println("3. Editar Opinión");
            System.out.println("4. Eliminar Opinión");
            System.out.println("0. Regresar");

            opcion = MenuPrincipal.leerNumero(sc, "Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    consultarOpinion();
                    break;

                case 2:
                    if (MenuPrincipal.esAdmin) {
                        System.out.println("\n[AVISO DE ROL]: El Administrador solo consulta o elimina opiniones (moderación).");
                    } else {
                        escribirOpinion(sc);
                    }
                    break;

                case 3:
                    if (MenuPrincipal.esAdmin) {
                        System.out.println("\n[AVISO DE ROL]: El Administrador no edita reseñas de usuarios; solo puede eliminarlas si son inapropiadas.");
                    } else {
                        editarOpinion(sc);
                    }
                    break;

                case 4:
                    eliminarOpinion(sc);
                    break;

                case 0:
                    System.out.println("Regresando al menú principal...");
                    break;

                default:
                    System.out.println("[ERROR]: Opción inválida.");
                    break;
            }
        } while (opcion != 0);
    }

    /**
     * Elige un contenido, valida el comentario del usuario activo y lo agrega al arreglo interno del contenido.
     */
    private static void escribirOpinion(Scanner sc) {
        if (!MenuContenido.hayContenidoRegistrado()) {
            System.out.println("\n[RESTRICCIÓN]: No existen contenidos registrados. Registre primero un contenido.");
            return;
        }

        MenuContenido.mostrarResumenContenidos();
        Contenido contenidoSeleccionado = solicitarContenido(sc);
        Opinion nueva = new Opinion();
        boolean valido;

        do {
            System.out.print("Ingrese su comentario sobre '" + contenidoSeleccionado.getTitulo() + "': ");
            String comentarioTxt = sc.nextLine();
            valido = Validaciones.validarLetras(comentarioTxt) && nueva.setComentario(comentarioTxt);
            if (!valido) {
                System.out.println("[ERROR]: El comentario solo puede contener letras y espacios.");
            }
        } while (!valido);

        nueva.setIdOpinion(contadorIdOpinion);
        nueva.setFechaRegistro(obtenerFechaActual());
        nueva.setAutor(MenuPrincipal.usuarioActivo);

        if (contenidoSeleccionado.agregarOpinion(nueva)) {
            contadorIdOpinion++;
            System.out.println("\n[OPINIÓN REGISTRADA]: Sobre -> " + contenidoSeleccionado.getTitulo());
            System.out.println(" -> " + nueva);
        } else {
            System.out.println("\n[ERROR]: Ya publicaste exactamente ese mismo comentario en este contenido.");
        }
    }

    private static Contenido solicitarContenido(Scanner sc) {
        Contenido contenidoSeleccionado;
        do {
            int id = MenuPrincipal.leerIdPositivo(sc, "Ingrese el ID del contenido sobre el que desea opinar: ");
            contenidoSeleccionado = MenuContenido.obtenerContenidoPorId(id);
            if (contenidoSeleccionado == null) {
                System.out.println("[ERROR]: No existe ningún contenido con ese ID en la lista.");
            }
        } while (contenidoSeleccionado == null);
        return contenidoSeleccionado;
    }

    private static boolean consultarOpinion() {
        boolean hayOpiniones = false;
        System.out.println("\n--- OPINIONES REGISTRADAS ---");
        for (Contenido c : MenuPrincipal.gestorGlobal.listarContenidos()) {
            for (Opinion op : c.listarOpiniones()) {
                String autor = (op.getAutor() != null) ? op.getAutor().getNombreCompleto() : "Anónimo";
                System.out.println(" Contenido: " + c.getTitulo() + " | Usuario: " + autor + " | " + op);
                hayOpiniones = true;
            }
        }
        if (!hayOpiniones) {
            System.out.println("[RESTRICCIÓN]: No existen opiniones registradas todavía.");
        }
        return hayOpiniones;
    }

    private static String pedirComentarioNoVacio(Scanner sc, String prompt) {
        String comentario;
        do {
            System.out.print(prompt);
            comentario = sc.nextLine().trim();
            if (comentario.isEmpty()) {
                System.out.println("[ERROR]: Debe ingresar un comentario.");
            }
        } while (comentario.isEmpty());
        return comentario;
    }

    private static void editarOpinion(Scanner sc) {
        if (!consultarOpinion()) {
            return;
        }
        String comentarioBuscar = pedirComentarioNoVacio(sc, "Ingrese el comentario de la opinión a editar: ");

        for (Contenido c : MenuPrincipal.gestorGlobal.listarContenidos()) {
            Opinion op = c.buscarOpinion(comentarioBuscar);
            if (op != null) {
                if (op.getAutor() != null && !op.getAutor().equals(MenuPrincipal.usuarioActivo)) {
                    System.out.println("[ACCESO DENEGADO]: Solo el usuario puede editar esta opinión.");
                    return;
                }

                boolean valido;
                do {
                    System.out.print("Ingrese nuevo comentario: ");
                    String nuevoComentario = sc.nextLine();
                    valido = Validaciones.validarLetras(nuevoComentario)
                            && c.editarOpinion(comentarioBuscar, nuevoComentario, obtenerFechaActual());
                    if (!valido) {
                        System.out.println("[ERROR]: El comentario solo puede contener letras y espacios.");
                    }
                } while (!valido);

                System.out.println("\n[EDICIÓN EXITOSA]: " + op);
                return;
            }
        }
        System.out.println("[ERROR]: No existe una opinión con ese comentario.");
    }

    private static void eliminarOpinion(Scanner sc) {
        if (!consultarOpinion()) {
            return;
        }
        String comentarioBuscar = pedirComentarioNoVacio(sc, "Ingrese el comentario de la opinión a eliminar: ");

        for (Contenido c : MenuPrincipal.gestorGlobal.listarContenidos()) {
            Opinion op = c.buscarOpinion(comentarioBuscar);
            if (op != null) {
                if (!MenuPrincipal.esAdmin && op.getAutor() != null
                        && !op.getAutor().equals(MenuPrincipal.usuarioActivo)) {
                    System.out.println("[ACCESO DENEGADO]: No puedes eliminar opiniones de otro usuario.");
                    return;
                }
                if (MenuPrincipal.esAdmin) {
                    MenuPrincipal.gestorGlobal.eliminarOpinion();
                }
                c.eliminarOpinion(comentarioBuscar);
                System.out.println("[SISTEMA]: Opinión eliminada correctamente.");
                return;
            }
        }
        System.out.println("[ERROR]: No existe una opinión con ese comentario.");
    }

    private static String obtenerFechaActual() {
        return new SimpleDateFormat("dd/MM/yyyy").format(new Date());
    }
}