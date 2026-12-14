package ec.edu.uce.gestor.Consola;

import ec.edu.uce.gestor.dominio.Cuenta;
import ec.edu.uce.gestor.dominio.Usuario;
import ec.edu.uce.gestor.Enum.EstadoCuenta;
import java.util.Date;
import java.util.Scanner;

/**
 * Menú de consola para registrar usuarios, iniciar sesión y administrar cuentas.
 * Muestra la relación de Composición 1 a 1 entre Usuario y Cuenta al registrarse y autenticarse.
 */
public class MenuCuenta {

    private static int contadorIdUsuario = 1;
    private static int contadorIdCuenta = 1;
    private static Cuenta cuentaAdmin = new Cuenta(99, "adminJose@uce.edu.ec", "admin123", new Date());

    /**
     * Muestra las opciones de cuenta en pantalla y procesa cada caso con un switch clásico.
     */
    public static void mostrarMenu() {
        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n===(H1). GESTIONAR CUENTA ===");
            System.out.println("1. Iniciar Sesión (Usuario)");
            System.out.println("2. Registrar Usuario");
            System.out.println("3. Iniciar Sesión como Administrador");
            System.out.println("4. Consultar Cuentas Registradas");

            if (MenuPrincipal.esAdmin) {
                System.out.println("5. [ADMIN] Administrar Usuarios (Suspender / Reactivar / Editar / Eliminar)");
            }

            if (MenuPrincipal.sesionIniciada) {
                System.out.println("6. Cerrar Sesión");
            }

            System.out.println("0. Regresar");
            opcion = MenuPrincipal.leerNumero(sc, "Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    iniciarSesionUsuario(sc);
                    break;

                case 2:
                    registrarUsuario(sc);
                    break;

                case 3:
                    iniciarSesionAdmin(sc);
                    break;

                case 4:
                    consultarCuentas();
                    break;

                case 5:
                    if (MenuPrincipal.esAdmin) {
                        panelAdministrador(sc);
                    } else {
                        System.out.println("[ERROR]: Opción no válida.");
                    }
                    break;

                case 6:
                    if (MenuPrincipal.sesionIniciada) {
                        MenuPrincipal.cerrarSesion();
                        System.out.println("\n[SISTEMA]: Sesión cerrada correctamente.");
                    } else {
                        System.out.println("[ERROR]: Opción no válida.");
                    }
                    break;

                case 0:
                    System.out.println("Regresando al menú principal...");
                    break;

                default:
                    System.out.println("[ERROR]: Opción no válida.");
                    break;
            }
        } while (opcion != 0);
    }

    /**
     * Crea un usuario (que internamente crea su propia Cuenta por composición),
     * valida cada campo con bucles do-while y lo guarda en el gestor global.
     */
    private static void registrarUsuario(Scanner sc) {
        // Se crea la cuenta con su identificador y fecha de registro.
        Cuenta cuenta = new Cuenta(contadorIdCuenta, Cuenta.CORREO_POR_DEFECTO, Cuenta.CONTRASENA_POR_DEFECTO, new Date());
        // Se crea el usuario asociando su cuenta.
        Usuario nuevoUsuario = new Usuario(Usuario.NOMBRE_POR_DEFECTO, contadorIdUsuario, cuenta);
        boolean valido;

        System.out.println("\n--- REGISTRO DE USUARIO ---");

        do {
            System.out.print("Ingrese nombre completo (solo letras): ");
            valido = nuevoUsuario.setNombreCompleto(sc.nextLine());
            if (!valido) {
                System.out.println("[ERROR]: Nombre inválido. Use únicamente letras y espacios.");
            }
        } while (!valido);

        do {
            System.out.print("Ingrese correo electrónico (ej. Joseiles@uce.edu.ec): ");
            valido = nuevoUsuario.getCuenta().setCorreoElectronico(sc.nextLine());
            if (!valido) {
                System.out.println("[ERROR]: Correo inválido. Debe contener '@' y un dominio válido.");
            }
        } while (!valido);

        do {
            System.out.print("Ingrese contraseña (mínimo 6 caracteres sin espacios): ");
            valido = nuevoUsuario.getCuenta().setContrasena(sc.nextLine());
            if (!valido) {
                System.out.println("[ERROR]: Contraseña inválida. Mínimo 6 caracteres y sin espacios.");
            }
        } while (!valido);

        if (MenuPrincipal.gestorGlobal.agregarUsuario(nuevoUsuario)) {
            contadorIdUsuario++;
            contadorIdCuenta++;
            System.out.println("\n[REGISTRO EXITOSO]: Usuario y cuenta compuesta almacenados:");
            System.out.println(" -> " + nuevoUsuario);
            System.out.println(" -> " + nuevoUsuario.getCuenta());
        } else {
            System.out.println("\n[ERROR]: No se pudo registrar (correo duplicado).");
        }
    }

    /**
     * Pide correo y contraseña al usuario, lo busca en el arreglo y verifica si su cuenta está activa.
     */
    private static void iniciarSesionUsuario(Scanner sc) {
        if (MenuPrincipal.gestorGlobal.getCantidadUsuarios() == 0) {
            System.out.println("\n[AVISO]: No existen usuarios registrados todavía. Primero regístrese en la opción 2.");
            return;
        }

        System.out.println("\n--- INICIAR SESIÓN USUARIO ---");
        Cuenta cuentaTemp = leerCredenciales(sc, "Correo electrónico: ", "Contraseña: ");
        // Se busca al usuario mediante su correo electrónico.
        Usuario encontrado = null;
        for (Usuario u : MenuPrincipal.gestorGlobal.listarUsuarios()) {
            if (u.getCuenta().getCorreoElectronico().equalsIgnoreCase(cuentaTemp.getCorreoElectronico())) {
                encontrado = u;
                break;
            }
        }
        if (encontrado != null && encontrado.getCuenta().validarCredenciales(cuentaTemp)) {
            // Se verifica el estado de la cuenta mediante el enum.
            if (encontrado.getCuenta().getEstado() != EstadoCuenta.ACTIVA) {
                System.out.println("\n[ACCESO DENEGADO]: Estado de la cuenta: " + encontrado.getCuenta().getEstado());
                return;
            }
            MenuPrincipal.sesionIniciada = true;
            MenuPrincipal.esAdmin = false;
            MenuPrincipal.usuarioActivo = encontrado;
            System.out.println("\nIngreso exitoso. Bienvenido/a, " + encontrado.getNombreCompleto() + ".");
        } else {
            System.out.println("\n[ERROR]: Correo o contraseña incorrectos.");
        }
    }

    /**
     * Valida las credenciales del administrador para habilitar las opciones de moderación.
     */
    private static void iniciarSesionAdmin(Scanner sc) {
        System.out.println("\n--- INICIAR SESIÓN ADMINISTRADOR ---");
        System.out.println("(Credenciales demo: adminJose@uce.edu.ec / admin123)");
        Cuenta cuentaTemp = leerCredenciales(sc, "Correo Administrador: ", "Contraseña Administrador: ");

        if (cuentaAdmin.validarCredenciales(cuentaTemp)) {
            MenuPrincipal.sesionIniciada = true;
            MenuPrincipal.esAdmin = true;
            MenuPrincipal.usuarioActivo = null;
            System.out.println("\nIngreso exitoso como Administrador (" + MenuPrincipal.gestorGlobal + ").");
        } else {
            System.out.println("\n[ERROR]: Credenciales de administrador incorrectas.");
        }
    }

    private static Cuenta leerCredenciales(Scanner sc, String textoCorreo, String textoClave) {
        Cuenta cuentaTemp = new Cuenta();
        boolean valido;

        do {
            System.out.print(textoCorreo);
            valido = cuentaTemp.setCorreoElectronico(sc.nextLine());
            if (!valido) {
                System.out.println("[ERROR]: Formato de correo inválido.");
            }
        } while (!valido);

        do {
            System.out.print(textoClave);
            valido = cuentaTemp.setContrasena(sc.nextLine());
            if (!valido) {
                System.out.println("[ERROR]: Formato de contraseña inválido.");
            }
        } while (!valido);

        return cuentaTemp;
    }

    private static void consultarCuentas() {
        Usuario[] lista = MenuPrincipal.gestorGlobal.listarUsuarios();
        if (lista.length == 0) {
            System.out.println("\n[INFO]: Aún no se ha registrado ningún usuario en esta ejecución.");
            return;
        }

        System.out.println("\n--- USUARIOS Y CUENTAS REGISTRADAS (" + lista.length + ") ---");
        for (Usuario u : lista) {
            Cuenta c = u.getCuenta();
            System.out.println(" -> " + u + " | ID Cuenta: " + c.getIdCuenta() + " | Correo: " + c.getCorreoElectronico() + " | Estado: " + c.getEstado() + " | Fecha de registro: " + c.getFechaRegistro());
        }
    }

    /**
     * Permite al administrador suspender, reactivar, renombrar o eliminar un usuario del sistema.
     */
    private static void panelAdministrador(Scanner sc) {
        if (MenuPrincipal.gestorGlobal.getCantidadUsuarios() == 0) {
            System.out.println("\n[RESTRICCIÓN]: No existe ninguna cuenta de usuario registrada para administrar.");
            return;
        }

        consultarCuentas();
        int idBuscar = MenuPrincipal.leerIdPositivo(sc, "Ingrese el ID del Usuario a gestionar: ");
        int posicion = -1;

// Buscar la posición del usuario mediante su ID.
        for (int i = 0; i < MenuPrincipal.gestorGlobal.getCantidadUsuarios(); i++) {
            if (MenuPrincipal.gestorGlobal.consultarUsuario(i).getIdUsuario() == idBuscar) {
                posicion = i;
                break;
            }
        }
        Usuario objetivo = MenuPrincipal.gestorGlobal.consultarUsuario(posicion);
        if (objetivo == null) {
            System.out.println("[ERROR]: Usuario no encontrado.");
            return;
        }

        System.out.println("1. Suspender Cuenta");
        System.out.println("2. Reactivar Cuenta");
        System.out.println("3. Editar Nombre de Usuario");
        System.out.println("4. Eliminar Usuario y Cuenta");
        System.out.print("Seleccione acción administrativa: ");
        String accion = sc.nextLine();

        switch (accion) {
            case "1":
                if (MenuPrincipal.gestorGlobal.suspenderCuenta(posicion)) {
                    System.out.println("[SISTEMA]: La cuenta de " + objetivo.getNombreCompleto() + " ahora está SUSPENDIDA.");
                }
                break;

            case "2":
                if (MenuPrincipal.gestorGlobal.reactivarCuenta(posicion)) {
                    System.out.println("[SISTEMA]: La cuenta de " + objetivo.getNombreCompleto() + " ahora está ACTIVA.");
                }
                break;

            case "3":
                System.out.print("Ingrese nuevo nombre completo: ");
                if (objetivo.setNombreCompleto(sc.nextLine())) {
                    System.out.println("[SISTEMA]: Nombre actualizado a -> " + objetivo.getNombreCompleto());
                } else {
                    System.out.println("[ERROR]: Nombre inválido.");
                }
                break;

            case "4":
                if (MenuPrincipal.gestorGlobal.eliminarUsuario(posicion) != null) {
                    System.out.println("[SISTEMA]: Usuario y cuenta eliminados permanentemente.");
                }
                break;

            default:
                System.out.println("[ERROR]: Acción no válida.");
                break;
        }
    }
}