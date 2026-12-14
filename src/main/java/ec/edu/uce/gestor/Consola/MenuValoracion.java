package ec.edu.uce.gestor.Consola;

import ec.edu.uce.gestor.Interface.Valorable;
import ec.edu.uce.gestor.Util.Validaciones;
import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.Valoracion;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

/**
 * Menú de consola para que el usuario califique contenidos del catálogo (1 a 5),
 * consulte valoraciones, las actualice o las elimine usando la interfaz Valorable.
 */
public class MenuValoracion {

    private static final SimpleDateFormat FORMATO_FECHA = new SimpleDateFormat("dd/MM/yyyy");
    private static int contadorIdValoracion = 1;

    public static void mostrarMenu() {
        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n===(H4). GESTIONAR VALORACIONES ===");
            System.out.println("1. Crear Valoración");
            System.out.println("2. Consultar Valoraciones");
            System.out.println("3. Eliminar Valoración");
            System.out.println("4. Actualizar Valoración");
            System.out.println("0. Regresar");

            opcion = MenuPrincipal.leerNumero(sc, "Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    crearValoracion(sc);
                    break;

                case 2:
                    consultarValoracion();
                    break;

                case 3:
                    eliminarValoracion(sc);
                    break;

                case 4:
                    actualizarValoracion(sc);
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

    private static void crearValoracion(Scanner sc) {
        if (!MenuContenido.hayContenidoRegistrado()) {
            System.out.println("\n[RESTRICCIÓN]: No existen contenidos registrados. Registre primero un contenido en el Módulo H2.");
            return;
        }

        MenuContenido.mostrarResumenContenidos();
        Contenido contenidoSeleccionado = solicitarContenidoCatalogo(sc, "valorar");
        if (!(contenidoSeleccionado instanceof Valorable valorable)) {
            System.out.println("[ERROR]: El elemento seleccionado no admite valoraciones.");
            return;
        }

        int calificacion = solicitarCalificacion(sc, "Ingrese calificación para '" + contenidoSeleccionado.getTitulo() + "' (1 al 5): ");

        // Usa la sobrecarga de Valorable que construye e inserta Valoracion con sus atributos final
        if (valorable.agregarValoracion(contadorIdValoracion, calificacion, obtenerFechaActual(), MenuPrincipal.usuarioActivo)) {
            Valoracion creada = valorable.consultarValoracion(contenidoSeleccionado.getCantidadValoraciones() - 1);
            contadorIdValoracion++;
            System.out.println("\n[VALORACIÓN CREADA]: Sobre -> " + contenidoSeleccionado.getTitulo());
            System.out.println(" -> " + creada);
            System.out.printf(" -> Promedio actual: %.1f/5.0%n", valorable.calcularPromedioValoraciones());
        } else {
            System.out.println("\n[ERROR]: Ya has valorado este contenido anteriormente (usa la opción 4 para actualizar).");
        }
    }

    private static void consultarValoracion() {
        boolean hayValoraciones = false;
        System.out.println("\n--- VALORACIONES REGISTRADAS ---");

        for (Contenido c : MenuPrincipal.gestorGlobal.listarContenidos()) {
            for (Valoracion v : c.getValoraciones()) {
                String usuario = (v.getUsuario() != null) ? v.getUsuario().getNombreCompleto() : "Anónimo";
                System.out.println(" Contenido: " + c.getTitulo() + " | Usuario: " + usuario + " | " + v);
                hayValoraciones = true;
            }
        }

        if (!hayValoraciones) {
            System.out.println("[RESTRICCIÓN]: No existen valoraciones registradas todavía.");
        }
    }

    private static void actualizarValoracion(Scanner sc) {
        Contenido contenido = seleccionarContenidoValoradoPorUsuario(sc, "modificar");
        if (!(contenido instanceof Valorable valorable)) {
            return;
        }

        Valoracion actual = buscarValoracionDeUsuario(contenido);
        if (actual == null) {
            System.out.println("[ERROR]: No se encontró tu valoración.");
            return;
        }

        int nuevaCalificacion = solicitarCalificacion(sc, "Ingrese nueva calificación (1 al 5): ");

        // Se crea una nueva instancia porque idValoracion y fechaValoracion son final
        Valoracion nueva = new Valoracion(
                actual.getIdValoracion(),
                nuevaCalificacion,
                obtenerFechaActual(),
                MenuPrincipal.usuarioActivo,
                contenido
        );

        if (valorable.editarValoracion(actual, nueva)) {
            System.out.println("\n[ACTUALIZACIÓN EXITOSA]: " + nueva);
            System.out.printf(" -> Nuevo promedio: %.1f/5.0%n", valorable.calcularPromedioValoraciones());
        } else {
            System.out.println("[ERROR]: No se pudo actualizar la valoración.");
        }
    }

    private static void eliminarValoracion(Scanner sc) {
        Contenido contenido = seleccionarContenidoValoradoPorUsuario(sc, "eliminar");
        if (!(contenido instanceof Valorable valorable)) {
            return;
        }

        Valoracion actual = buscarValoracionDeUsuario(contenido);
        if (actual != null && valorable.eliminarValoracion(actual)) {
            System.out.println("[SISTEMA]: Valoración eliminada correctamente.");
        } else {
            System.out.println("[ERROR]: No se pudo eliminar la valoración.");
        }
    }

    private static Valoracion buscarValoracionDeUsuario(Contenido contenido) {
        if (contenido == null || MenuPrincipal.usuarioActivo == null) {
            return null;
        }
        for (Valoracion v : contenido.getValoraciones()) {
            if (v != null && v.getUsuario() != null && v.getUsuario().equals(MenuPrincipal.usuarioActivo)) {
                return v;
            }
        }
        return null;
    }

    private static Contenido seleccionarContenidoValoradoPorUsuario(Scanner sc, String accion) {
        if (MenuPrincipal.usuarioActivo == null) {
            System.out.println("[ERROR]: No hay un usuario activo.");
            return null;
        }

        boolean tieneValoraciones = false;

        System.out.println("\n--- MIS VALORACIONES ---");
        for (Contenido c : MenuPrincipal.gestorGlobal.listarContenidos()) {
            Valoracion val = buscarValoracionDeUsuario(c);
            if (val != null) {
                System.out.println(" [ID Contenido: " + c.getIdContenido() + "] " + c.getTitulo() + " -> " + val);
                tieneValoraciones = true;
            }
        }

        if (!tieneValoraciones) {
            System.out.println("[RESTRICCIÓN]: Aún no has registrado ninguna valoración para " + accion + ".");
            return null;
        }

        Contenido seleccionado = null;
        boolean valido = false;

        do {
            System.out.print("Ingrese el ID del contenido cuya valoración desea " + accion + ": ");
            String idTxt = sc.nextLine();
            if (Validaciones.validarNumeros(idTxt) && Integer.parseInt(idTxt) > 0) {
                seleccionado = MenuContenido.obtenerContenidoPorId(Integer.parseInt(idTxt));
                if (seleccionado != null && buscarValoracionDeUsuario(seleccionado) != null) {
                    valido = true;
                } else {
                    System.out.println("[ERROR]: No tienes ninguna valoración registrada en ese contenido.");
                }
            } else {
                System.out.println("[ERROR]: ID inválido.");
            }
        } while (!valido);

        return seleccionado;
    }

    private static Contenido solicitarContenidoCatalogo(Scanner sc, String accion) {
        Contenido seleccionado = null;
        boolean valido = false;

        do {
            System.out.print("Ingrese el ID del contenido que desea " + accion + ": ");
            String idContTxt = sc.nextLine();

            if (Validaciones.validarNumeros(idContTxt) && Integer.parseInt(idContTxt) > 0) {
                seleccionado = MenuContenido.obtenerContenidoPorId(Integer.parseInt(idContTxt));
                if (seleccionado != null) {
                    valido = true;
                } else {
                    System.out.println("[ERROR]: No existe ningún contenido con ese ID en la lista.");
                }
            } else {
                System.out.println("[ERROR]: ID inválido.");
            }
        } while (!valido);

        return seleccionado;
    }

    private static int solicitarCalificacion(Scanner sc, String mensaje) {
        int calificacion = 0;
        boolean valido = false;

        do {
            System.out.print(mensaje);
            String calTxt = sc.nextLine();
            if (Validaciones.validarCalificacion(calTxt)) {
                calificacion = Integer.parseInt(calTxt);
                valido = true;
            } else {
                System.out.println("[ERROR]: Calificación inválida. Debe ser un dígito del 1 al 5.");
            }
        } while (!valido);

        return calificacion;
    }

    private static String obtenerFechaActual() {
        return FORMATO_FECHA.format(new Date());
    }
}