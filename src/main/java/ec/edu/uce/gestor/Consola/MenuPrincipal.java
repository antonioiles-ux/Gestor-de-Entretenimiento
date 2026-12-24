package ec.edu.uce.gestor.Consola;

import ec.edu.uce.gestor.Util.Validaciones;
import ec.edu.uce.gestor.dominio.GestorContenido;
import ec.edu.uce.gestor.dominio.Usuario;
import java.util.Scanner;

/**
 * Menú principal del sistema (nivel 0).
 * Controla el inicio y cierre de sesión y abre cada submódulo según el rol activo
 * (visitante, usuario o administrador).
 */

public class MenuPrincipal {

    public static boolean sesionIniciada = false;
    public static boolean esAdmin = false;

    /** Gestor único en memoria que guarda el catálogo de contenidos y los usuarios. */
    public static GestorContenido gestorGlobal = new GestorContenido(1);
    /** Usuario que inició sesión actualmente (es null si es visitante o administrador). */
    public static Usuario usuarioActivo = null;

    private Scanner sn = new Scanner(System.in);

    /**
     * Pide un número entero en consola y repite hasta que el usuario ingrese solo dígitos.
     */
    public static int leerNumero(Scanner sc, String mensaje) {
        String entrada;
        boolean valido = false;

        do {
            System.out.print(mensaje);
            entrada = sc.nextLine();
            if (Validaciones.validarNumeros(entrada)) {
                valido = true;
            } else {
                System.out.println("[ERROR]: Ingrese solo números.");
            }
        } while (!valido);

        return Integer.parseInt(entrada);
    }

    /**
     * Pide un ID numérico mayor a cero en consola.
     */
    public static int leerIdPositivo(Scanner sc, String mensaje) {
        int id;
        do {
            id = leerNumero(sc, mensaje);
            if (id <= 0) {
                System.out.println("[ERROR]: ID inválido. Ingrese un número mayor a 0.");
            }
        } while (id <= 0);
        return id;
    }

    /**
     * Limpia las variables de sesión cuando el usuario cierra su cuenta.
     */
    public static void cerrarSesion() {
        sesionIniciada = false;
        esAdmin = false;
        usuarioActivo = null;
    }

    /**
     * Muestra el menú principal en ciclo hasta que el usuario elija la opción 0 (Salir).
     */
    public void mostrarMenuPrincipal() {
        int opcion;

        do {
            String rolActual;
            if (!sesionIniciada) {
                rolActual = "[VISITANTE]";
            } else if (esAdmin) {
                rolActual = "[ADMINISTRADOR]";
            } else {
                rolActual = "[USUARIO: " + usuarioActivo.getNombreCompleto() + "]";
            }

            System.out.println("\n================================================");
            System.out.println("      GESTOR DE LECTURA Y ENTRETENIMIENTO        ");
            System.out.println("             MENÚ PRINCIPAL - NIVEL 0           ");
            System.out.println(" Rol / Estado: " + rolActual);
            System.out.println("================================================");
            System.out.println("1. [Módulo H1] Gestionar Cuenta");
            System.out.println("2. [Módulo H2] Gestionar Contenido");
            System.out.println("3. [Módulo H3] Gestionar Solicitudes");
            System.out.println("4. [Módulo H4] Gestionar Valoraciones");
            System.out.println("5. [Módulo H5] Gestionar Opiniones");

            if (sesionIniciada) {
                System.out.println("6. Cerrar Sesión");
            }

            System.out.println("0. Salir del Programa");
            opcion = leerNumero(sn, "Seleccione una opción de nivel 0: ");

            switch (opcion) {
                case 1:
                    MenuCuenta.mostrarMenu();
                    break;

                case 2:
                    MenuContenido.mostrarMenu();
                    break;

                case 3:
                    if (!sesionIniciada) {
                        System.out.println("\n[ACCESO RESTRINGIDO]: Debe iniciar sesión para acceder a este módulo.");
                    } else if (esAdmin) {
                        System.out.println("\n[AVISO DE ROL]: El Administrador no gestiona solicitudes personales de consumo (H3).");
                    } else {
                        MenuSolicitud.mostrarMenu();
                    }
                    break;

                case 4:
                    if (!sesionIniciada) {
                        System.out.println("\n[ACCESO RESTRINGIDO]: Debe iniciar sesión para acceder a este módulo.");
                    } else if (esAdmin) {
                        System.out.println("\n[AVISO DE ROL]: El Administrador no califica contenidos (H4).");
                    } else {
                        MenuValoracion.mostrarMenu();
                    }
                    break;

                case 5:
                    if (!sesionIniciada) {
                        System.out.println("\n[ACCESO RESTRINGIDO]: Debe iniciar sesión para acceder a este módulo.");
                    } else {
                        MenuOpinion.mostrarMenu();
                    }
                    break;

                case 6:
                    if (sesionIniciada) {
                        cerrarSesion();
                        System.out.println("\n[SISTEMA]: Sesión cerrada. Volviendo a modo Visitante.");
                    } else {
                        System.out.println("\n[ERROR]: Opción no válida.");
                    }
                    break;

                case 0:
                    System.out.println("\n[SISTEMA]: Aplicación cerrada limpiamente.");
                    break;

                default:
                    System.out.println("\n[ERROR]: Opción no válida.");
                    break;
            }
        } while (opcion != 0);
    }

    public static void main(String[] args) {
        MenuPrincipal menu = new MenuPrincipal();
        menu.mostrarMenuPrincipal();
    }
}