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
        String comentarioTxt;
        boolean valido;

        // Validación del comentario.
        do {
            System.out.print("Ingrese su comentario sobre '" + contenidoSeleccionado.getTitulo() + "': ");
            comentarioTxt = sc.nextLine().trim();
            valido = Validaciones.validarLetras(comentarioTxt);

            if (!valido) {System.out.println("[ERROR]: El comentario solo puede contener letras y espacios.");
            }
        } while (!valido);

        // Se utiliza la sobrecarga del método agregarOpinion.
        if (contenidoSeleccionado.agregarOpinion(contadorIdOpinion, comentarioTxt, obtenerFechaActual(), Opinion.SIN_FECHA_EDICION, MenuPrincipal.usuarioActivo)) {
            contadorIdOpinion++;
            System.out.println("\n[OPINIÓN REGISTRADA]: Sobre -> " + contenidoSeleccionado.getTitulo());
            System.out.println(" -> Comentario: " + comentarioTxt);

        } else {

            System.out.println("\n[ERROR]: Ya existe una opinión de este usuario " + "o un comentario idéntico en este contenido.");
        }
    }
    private static Contenido solicitarContenido(Scanner sc) {
        Contenido contenidoSeleccionado;
        do {
            int id = MenuPrincipal.leerIdPositivo(sc, "Ingrese el ID del contenido: ");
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
            for (Opinion op : c.getOpiniones()) {
                String autor = (op.getUsuario() != null) ? op.getUsuario().getNombreCompleto() : "Anónimo";
                System.out.println(" ID Contenido: " + c.getIdContenido() + " | Contenido: " + c.getTitulo() + " | Usuario: " + autor + " | " + op);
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
    // Selecciona una opinión utilizando el CRUD de Contenido.
    private static Opinion seleccionarOpinion(Scanner sc) {

        // Verifica si existen opiniones registradas.
        if (!consultarOpinion()) {
            return null;
        }

        // Se selecciona el contenido mediante su ID.
        Contenido contenido = solicitarContenido(sc);
        // Se solicita el comentario que se desea consultar.
        String comentarioBuscar = pedirComentarioNoVacio(sc, "Ingrese el comentario exacto de la opinión: ");
        // Se crea un objeto temporal para utilizar equals().
        Opinion buscada = new Opinion();
        buscada.setComentario(comentarioBuscar);

        // Se utiliza el método consultarOpinion de Contenido.
        Opinion encontrada = contenido.consultarOpinion(buscada);

        if (encontrada == null) {
            System.out.println("[ERROR]: No existe esa opinión en el contenido seleccionado.");
        }
        return encontrada;
    }

    private static void editarOpinion(Scanner sc) {
        // Se consulta la opinión que se desea editar.
        Opinion op = seleccionarOpinion(sc);
        if (op == null) {
            return;
        }
        // Se verifica que la opinión pertenezca al usuario activo.
        if (op.getUsuario() == null || MenuPrincipal.usuarioActivo == null || op.getUsuario().getIdUsuario() != MenuPrincipal.usuarioActivo.getIdUsuario()) {
            System.out.println("[ACCESO DENEGADO]: Solo puedes editar tus propias opiniones.");
            return;
        }

        String nuevoComentario;
        boolean valido;

        do {
            System.out.print("Ingrese nuevo comentario: ");
            nuevoComentario = sc.nextLine().trim();
            valido = Validaciones.validarLetras(nuevoComentario);
            if (!valido) {
                System.out.println("[ERROR]: El comentario solo puede contener letras y espacios.");
            }

        } while (!valido);

        // Se obtiene el contenido asociado a la opinión.
        Contenido c = op.getContenido();

        // Se crea la opinión actualizada conservando sus atributos final.
        Opinion nuevaOpinion = new Opinion(op.getIdOpinion(), nuevoComentario, op.getFechaRegistroOp(), obtenerFechaActual(), op.getUsuario(), c);

        // Se utiliza el método CRUD editarOpinion.
        if (c.editarOpinion(op, nuevaOpinion)) {
            System.out.println("\n[EDICIÓN EXITOSA]: " + nuevaOpinion);

        } else {
            System.out.println("[ERROR]: No se pudo editar la opinión. " + "Verifique que el comentario no esté duplicado.");
        }
    }

    private static void eliminarOpinion(Scanner sc) {

        // Se consulta la opinión que se desea eliminar.
        Opinion op = seleccionarOpinion(sc);
        if (op == null) {
            return;
        }
        // El administrador puede moderar cualquier opinión.
        // El usuario únicamente puede eliminar sus propias opiniones.
        if (!MenuPrincipal.esAdmin && (op.getUsuario() == null || MenuPrincipal.usuarioActivo == null || op.getUsuario().getIdUsuario() != MenuPrincipal.usuarioActivo.getIdUsuario())) {
            System.out.println("[ACCESO DENEGADO]: No puedes eliminar opiniones de otro usuario.");
            return;
        }

        // Se obtiene el contenido propietario de la opinión.
        Contenido c = op.getContenido();
        // Se elimina mediante el CRUD de Contenido.
        if (c.eliminarOpinion(op)) {
            System.out.println("[SISTEMA]: Opinión eliminada correctamente.");
        } else {
            System.out.println("[ERROR]: No se pudo eliminar la opinión.");
        }
    }

    private static String obtenerFechaActual() {
        return new SimpleDateFormat("dd/MM/yyyy").format(new Date());
    }
}