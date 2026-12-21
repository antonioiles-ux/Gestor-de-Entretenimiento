package ec.edu.uce.gestor.Consola;

import ec.edu.uce.gestor.Enum.ClasificacionEdad;
import ec.edu.uce.gestor.Util.Validaciones;

import ec.edu.uce.gestor.dominio.Contenido;
import ec.edu.uce.gestor.dominio.Libro;
import ec.edu.uce.gestor.dominio.Pelicula;
import ec.edu.uce.gestor.dominio.Serie;
import ec.edu.uce.gestor.dominio.Videojuego;

import java.text.ParseException;
import java.text.SimpleDateFormat;

import java.util.Date;
import java.util.Scanner;

public class MenuContenido {

    private static int contadorIdContenido = 1;

    // Obtiene una copia defensiva del arreglo polimórfico del gestor
    private static Contenido[] obtenerContenidosActuales() {
        return MenuPrincipal.gestorGlobal.listarContenidos();
    }

    private static String obtenerEtiquetaTipo(Contenido c) {
        if (c instanceof Libro) {
            return "Libro";
        }
        if (c instanceof Pelicula) {
            return "Película";
        }
        if (c instanceof Serie) {
            return "Serie";
        }
        if (c instanceof Videojuego) {
            return "Videojuego";
        }
        return "Contenido";
    }

    // Métodos puente para MenuOpinion, MenuValoracion y MenuSolicitud
    public static boolean hayContenidoRegistrado() {
        return MenuPrincipal.gestorGlobal.getCantidadContenidos() > 0;
    }

    public static void mostrarResumenContenidos() {
        System.out.println("\n--- CONTENIDOS DISPONIBLES EN CATÁLOGO ---");
        for (Contenido c : obtenerContenidosActuales()) {
            System.out.println(" [ID: " + c.getIdContenido() + "] " + obtenerEtiquetaTipo(c)
                    + ": " + c.getTitulo() + " (Autor: " + c.getAutor() + ")");
        }
    }

    public static boolean coincideTipo(Contenido contenido, String tipo) {
        if (contenido == null || tipo == null) {
            return false;
        }

        String tipoBuscado = tipo.trim();

        // Permite escribir Pelicula o Película.
        if (tipoBuscado.equalsIgnoreCase("Pelicula")) {
            tipoBuscado = "Película";
        }

        return obtenerEtiquetaTipo(contenido).equalsIgnoreCase(tipoBuscado);
    }

    public static boolean mostrarResumenContenidos(String tipo) {
        boolean hayCoincidencias = false;
        System.out.println("\n--- CONTENIDOS DISPONIBLES DE TIPO " + tipo + " ---");

        for (Contenido c : MenuPrincipal.gestorGlobal.listarContenidos()) {
            if (coincideTipo(c, tipo)) {
                System.out.println(" [ID: " + c.getIdContenido() + "] " + obtenerEtiquetaTipo(c)
                        + ": " + c.getTitulo() + " (Autor: " + c.getAutor() + ")");
                hayCoincidencias = true;
            }
        }

        if (!hayCoincidencias) {
            System.out.println("[AVISO]: No hay contenidos de ese tipo para adjuntar.");
        }

        return hayCoincidencias;
    }

    public static Contenido obtenerContenidoPorId(int id) {
        for (Contenido c : obtenerContenidosActuales()) {
            if (c != null && c.getIdContenido() == id) {
                return c;
            }
        }
        return null;
    }

    public static void mostrarMenu() {

        Scanner sc = new Scanner(System.in);
        int opcion = -1;

        do {
            System.out.println("\n===(H2). GESTIONAR CONTENIDO DE ENTRETENIMIENTO ===");
            System.out.println("1. Registrar Contenido");
            System.out.println("2. Editar Título de Contenido");
            System.out.println("3. Eliminar Contenido Erróneo");
            System.out.println("4. Consultar Catálogo");
            System.out.println("0. Regresar");
            System.out.print("Seleccione una opción: ");

            String entrada = sc.nextLine();
            if (!Validaciones.validarNumeros(entrada)) {
                System.out.println("[ERROR]: Ingrese solo números.");
                continue;
            }
            opcion = Integer.parseInt(entrada);

            switch (opcion) {
                case 1:
                    if (!MenuPrincipal.sesionIniciada) {
                        System.out.println("\n[ACCESO RESTRINGIDO]: Debe iniciar sesión para registrar contenido.");
                    } else {
                        menuRegistrarContenido(sc);
                    }
                    break;

                case 2:
                    if (!MenuPrincipal.sesionIniciada) {
                        System.out.println("\n[ACCESO RESTRINGIDO]: Debe iniciar sesión para editar contenido.");
                    } else {
                        editarContenido(sc);
                    }
                    break;

                case 3:
                    if (!MenuPrincipal.sesionIniciada) {
                        System.out.println("\n[ACCESO RESTRINGIDO]: Debe iniciar sesión para eliminar contenido.");
                    } else {
                        eliminarContenido(sc);
                    }
                    break;

                case 4:
                    menuCatalogo(sc);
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

    private static void menuRegistrarContenido(Scanner sc) {

        int opcion = -1;

        do {
            System.out.println("\n=== REGISTRAR CONTENIDO (H2.1) ===");
            System.out.println("1. Registrar Libro");
            System.out.println("2. Registrar Película");
            System.out.println("3. Registrar Serie");
            System.out.println("4. Registrar Videojuego");
            System.out.println("0. Regresar");
            System.out.print("Seleccione una opción: ");

            String entrada = sc.nextLine();
            if (!Validaciones.validarNumeros(entrada)) {
                System.out.println("[ERROR]: Ingrese solo números.");
                continue;
            }
            opcion = Integer.parseInt(entrada);

            switch (opcion) {
                case 1:
                    registrarLibro(sc);
                    break;
                case 2:
                    registrarPelicula(sc);
                    break;
                case 3:
                    registrarSerie(sc);
                    break;
                case 4:
                    registrarVideojuego(sc);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("[ERROR]: Opción inválida.");
                    break;
            }

        } while (opcion != 0);
    }

    private static void cargarDatosComunes(Scanner sc, Contenido contenido) {
        boolean valido = false;

        do {
            System.out.print("Ingrese título: ");
            valido = contenido.setTitulo(sc.nextLine());
            if (!valido) {
                System.out.println("[ERROR]: El título debe contener solo letras y espacios.");
            }
        } while (!valido);

        valido = false;
        do {
            System.out.print("Ingrese autor / director / desarrollador (solo letras): ");
            valido = contenido.setAutor(sc.nextLine());
            if (!valido) {
                System.out.println("[ERROR]: Autor inválido (use solo letras y espacios).");
            }
        } while (!valido);

        valido = false;
        do {
            System.out.print("Ingrese género (solo letras): ");
            valido = contenido.setGenero(sc.nextLine());
            if (!valido) {
                System.out.println("[ERROR]: Género inválido (use solo letras y espacios).");
            }
        } while (!valido);

        valido = false;
        do {
            System.out.print("Ingrese fecha de publicación (formato dd/MM/yyyy): ");
            String fechaTxt = sc.nextLine();
            valido = Validaciones.validarFecha(fechaTxt) && contenido.setFechaPublicacion(convertirFecha(fechaTxt));
            if (!valido) {
                System.out.println("[ERROR]: Fecha inválida. Use el formato dd/MM/yyyy.");
            }
        } while (!valido);
    }

    private static ClasificacionEdad solicitarClasificacionEdad(Scanner sc) {
        ClasificacionEdad[] valores = ClasificacionEdad.values();
        ClasificacionEdad seleccionada = ClasificacionEdad.SIN_CLASIFICACION;
        boolean valido = false;

        do {
            System.out.println("Seleccione clasificación de edad:");
            for (int i = 0; i < valores.length; i++) {
                System.out.println(" " + (i + 1) + ". " + valores[i]);
            }
            System.out.print("Opción: ");
            String opTxt = sc.nextLine();
            if (Validaciones.validarNumeros(opTxt)) {
                int op = Integer.parseInt(opTxt);
                if (op >= 1 && op <= valores.length) {
                    seleccionada = valores[op - 1];
                    valido = true;
                } else {
                    System.out.println("[ERROR]: Opción fuera de rango.");
                }
            } else {
                System.out.println("[ERROR]: Ingrese solo números.");
            }
        } while (!valido);

        return seleccionada;
    }

    private static void guardarEnCatalogo(Contenido nuevo) {
        // Si es un usuario normal (no admin), se guarda como dueño del contenido
        if (!MenuPrincipal.esAdmin && MenuPrincipal.usuarioActivo != null) {
            nuevo.setCreador(MenuPrincipal.usuarioActivo);
        }

        if (MenuPrincipal.gestorGlobal.agregarContenido(nuevo)) {
            contadorIdContenido++;
            System.out.println("\n[REGISTRO EXITOSO]: " + nuevo.toString());
        } else {
            System.out.println("\n[ERROR]: No se pudo registrar (posible contenido duplicado).");
        }
    }

    private static void registrarLibro(Scanner sc) {
        Libro libro = new Libro(contadorIdContenido, Contenido.TITULO_POR_DEFECTO,
                Contenido.AUTOR_POR_DEFECTO, Contenido.GENERO_POR_DEFECTO, null, 0, "Sin descripcion");
        System.out.println("\n--- NUEVO LIBRO (H2.1.2) ---");
        cargarDatosComunes(sc, libro);
        boolean valido = false;

        do {
            System.out.print("Ingrese número de páginas (números > 0): ");
            String pagTxt = sc.nextLine();
            valido = Validaciones.validarNumeros(pagTxt) && libro.setNumeroPaginas(Integer.parseInt(pagTxt));
            if (!valido) {
                System.out.println("[ERROR]: Número de páginas inválido.");
            }
        } while (!valido);

        valido = false;
        do {
            System.out.print("Ingrese descripción: ");
            valido = libro.setDescripcion(sc.nextLine());
            if (!valido) {
                System.out.println("[ERROR]: La descripción no puede estar vacía.");
            }
        } while (!valido);

        guardarEnCatalogo(libro);
    }

    private static void registrarPelicula(Scanner sc) {
        Pelicula pelicula = new Pelicula(contadorIdContenido, Contenido.TITULO_POR_DEFECTO,
                Contenido.AUTOR_POR_DEFECTO, Contenido.GENERO_POR_DEFECTO, null, 0, ClasificacionEdad.SIN_CLASIFICACION);
        System.out.println("\n--- NUEVA PELÍCULA (H2.1.1) ---");
        cargarDatosComunes(sc, pelicula);
        boolean valido = false;

        do {
            System.out.print("Ingrese duración en minutos (números > 0): ");
            String durTxt = sc.nextLine();
            valido = Validaciones.validarNumeros(durTxt) && pelicula.setDuracion(Integer.parseInt(durTxt));
            if (!valido) {
                System.out.println("[ERROR]: Duración inválida.");
            }
        } while (!valido);

        ClasificacionEdad clasificacion = solicitarClasificacionEdad(sc);
        pelicula.setClasificacion(clasificacion);

        guardarEnCatalogo(pelicula);
    }

    private static void registrarSerie(Scanner sc) {
        Serie serie = new Serie(contadorIdContenido, Contenido.TITULO_POR_DEFECTO,
                Contenido.AUTOR_POR_DEFECTO, Contenido.GENERO_POR_DEFECTO, null, 0, 0);
        System.out.println("\n--- NUEVA SERIE (H2.1.3) ---");
        cargarDatosComunes(sc, serie);
        boolean valido = false;

        do {
            System.out.print("Ingrese número de temporadas (números > 0): ");
            String tempTxt = sc.nextLine();
            valido = Validaciones.validarNumeros(tempTxt) && serie.setNumeroTemporadas(Integer.parseInt(tempTxt));
            if (!valido) {
                System.out.println("[ERROR]: Número de temporadas inválido.");
            }
        } while (!valido);

        valido = false;
        do {
            System.out.print("Ingrese número de episodios (números > 0): ");
            String epTxt = sc.nextLine();
            valido = Validaciones.validarNumeros(epTxt) && serie.setNumeroEpisodios(Integer.parseInt(epTxt));
            if (!valido) {
                System.out.println("[ERROR]: Número de episodios inválido.");
            }
        } while (!valido);

        guardarEnCatalogo(serie);
    }

    private static void registrarVideojuego(Scanner sc) {
        Videojuego videojuego = new Videojuego(contadorIdContenido, Contenido.TITULO_POR_DEFECTO,
                Contenido.AUTOR_POR_DEFECTO, Contenido.GENERO_POR_DEFECTO, null, "Sin plataforma", ClasificacionEdad.SIN_CLASIFICACION);
        System.out.println("\n--- NUEVO VIDEOJUEGO (H2.1.4) ---");
        cargarDatosComunes(sc, videojuego);
        boolean valido = false;

        do {
            System.out.print("Ingrese plataforma (ej. PC, PS5, Xbox): ");
            valido = videojuego.setPlataforma(sc.nextLine());
            if (!valido) {
                System.out.println("[ERROR]: La plataforma debe contener al menos una letra.");
            }
        } while (!valido);

        ClasificacionEdad clasificacion = solicitarClasificacionEdad(sc);
        videojuego.setClasificacionEdad(clasificacion);

        guardarEnCatalogo(videojuego);
    }

    private static void editarContenido(Scanner sc) {
        if (!hayContenidoRegistrado()) {
            System.out.println("\n[RESTRICCIÓN]: No existen contenidos registrados para editar.");
            return;
        }

        mostrarResumenContenidos();

        int idBuscar = 0;
        boolean valido = false;

        do {
            System.out.print("Ingrese el ID del contenido a editar: ");
            String idTxt = sc.nextLine();
            if (Validaciones.validarNumeros(idTxt) && Integer.parseInt(idTxt) > 0) {
                idBuscar = Integer.parseInt(idTxt);
                valido = true;
            } else {
                System.out.println("[ERROR]: ID inválido.");
            }
        } while (!valido);

        Contenido c = obtenerContenidoPorId(idBuscar);
        if (c == null) {
            System.out.println("[ERROR]: El ID ingresado no coincide con ningún contenido.");
            return;
        }

        if (!MenuPrincipal.esAdmin && (c.getCreador() == null || !c.getCreador().equals(MenuPrincipal.usuarioActivo))) {
            System.out.println("[ACCESO DENEGADO]: Solo puedes editar los contenidos que tú registraste.");
            return;
        }


        System.out.print("Ingrese nuevo título: ");
        String nuevoTitulo = sc.nextLine();
        if (c.setTitulo(nuevoTitulo) && MenuPrincipal.gestorGlobal.editarContenido(c, c)) {
            System.out.println("[EDICIÓN EXITOSA]: " + c.toString());
        } else {
            System.out.println("[ERROR]: Título inválido (use solo letras y espacios).");
        }
    }

    private static void eliminarContenido(Scanner sc) {
        if (!hayContenidoRegistrado()) {
            System.out.println("\n[RESTRICCIÓN]: No existen contenidos registrados para eliminar.");
            return;
        }

        mostrarResumenContenidos();

        int idBuscar = 0;
        boolean valido = false;

        do {
            System.out.print("Ingrese el ID del contenido a eliminar: ");
            String idTxt = sc.nextLine();
            if (Validaciones.validarNumeros(idTxt) && Integer.parseInt(idTxt) > 0) {
                idBuscar = Integer.parseInt(idTxt);
                valido = true;
            } else {
                System.out.println("[ERROR]: ID inválido. Ingrese solo números mayores a 0.");
            }
        } while (!valido);

        Contenido c = obtenerContenidoPorId(idBuscar);
        if (c == null) {
            System.out.println("[ERROR]: El ID ingresado no coincide con ninguno de los contenidos mostrados.");
            return;
        }

        // Validar que sea el dueño o el Administrador
        if (!MenuPrincipal.esAdmin && (c.getCreador() == null || !c.getCreador().equals(MenuPrincipal.usuarioActivo))) {
            System.out.println("[ACCESO DENEGADO]: Solo puedes eliminar los contenidos que tú registraste.");
            return;
        }

        if (MenuPrincipal.gestorGlobal.eliminarContenido(c)) {
            System.out.println("[SISTEMA]: Contenido eliminado correctamente del catálogo.");
        } else {
            System.out.println("[ERROR]: No se pudo eliminar el contenido.");
        }

    }

    private static void menuCatalogo(Scanner sc) {

        int opcion = -1;

        do {
            System.out.println("\n=== CONSULTAR CATÁLOGO (H2.3) ===");
            System.out.println("1. Visualizar Series");
            System.out.println("2. Visualizar Libros");
            System.out.println("3. Visualizar Películas");
            System.out.println("4. Visualizar Videojuegos");
            System.out.println("5. Buscar Contenido");
            System.out.println("0. Regresar");
            System.out.print("Seleccione una opción: ");

            String entrada = sc.nextLine();
            if (!Validaciones.validarNumeros(entrada)) {
                System.out.println("[ERROR]: Ingrese solo números.");
                continue;
            }
            opcion = Integer.parseInt(entrada);

            switch (opcion) {
                case 1:
                case 2:
                case 3:
                case 4:
                    boolean encontrado = false;
                    for (Contenido c : obtenerContenidosActuales()) {
                        if ((opcion == 1 && c instanceof Serie)
                                || (opcion == 2 && c instanceof Libro)
                                || (opcion == 3 && c instanceof Pelicula)
                                || (opcion == 4 && c instanceof Videojuego)) {
                            mostrarDetallePolimorfico(c);
                            System.out.println("------------------------------------------------");
                            encontrado = true;
                        }
                    }
                    if (!encontrado) {
                        System.out.println("[INFO]: No hay contenido registrado en esta categoría aún.");
                    }
                    break;

                case 5:
                    menuBuscarContenido(sc);
                    break;

                case 0:
                    break;

                default:
                    System.out.println("[ERROR]: Opción inválida.");
                    break;
            }

        } while (opcion != 0);
    }

    private static void menuBuscarContenido(Scanner sc) {

        if (!hayContenidoRegistrado()) {
            System.out.println("\n[RESTRICCIÓN]: No existen contenidos registrados para realizar búsquedas.");
            return;
        }

        int opcion = -1;

        do {
            System.out.println("\n=== BUSCAR CONTENIDO (H2.3.5) ===");
            System.out.println("1. Buscar por Título");
            System.out.println("2. Buscar por Género");
            System.out.println("3. Buscar por Autor");
            System.out.println("0. Regresar");
            System.out.print("Seleccione una opción: ");

            String entrada = sc.nextLine();
            if (!Validaciones.validarNumeros(entrada)) {
                System.out.println("[ERROR]: Ingrese solo números.");
                continue;
            }
            opcion = Integer.parseInt(entrada);

            if (opcion == 0) {
                System.out.println("Regresando...");
                break;
            }
            if (opcion < 1 || opcion > 3) {
                System.out.println("Opción inválida.");
                continue;
            }

            String etiquetaPrompt;
            if (opcion == 1) {
                etiquetaPrompt = "título";
            } else if (opcion == 2) {
                etiquetaPrompt = "género";
            } else {
                etiquetaPrompt = "autor";
            }

            System.out.print("Ingrese " + etiquetaPrompt + " a buscar: ");
            String criterio = sc.nextLine();

            System.out.println("\n=== RESULTADOS DE BÚSQUEDA ===");
            boolean encontrado = false;

            for (Contenido c : obtenerContenidosActuales()) {
                boolean coincide = (opcion == 1 && c.getTitulo().toLowerCase().contains(criterio.toLowerCase()))
                        || (opcion == 2 && c.getGenero().equalsIgnoreCase(criterio))
                        || (opcion == 3 && c.getAutor().equalsIgnoreCase(criterio));

                if (coincide) {
                    System.out.println("\n[" + obtenerEtiquetaTipo(c).toUpperCase() + " ENCONTRADO]");
                    mostrarDetallePolimorfico(c);
                    encontrado = true;
                }
            }

            if (!encontrado) {
                System.out.println("[INFO]: No se encontraron contenidos con ese " + etiquetaPrompt + ".");
            }

        } while (opcion != 0);
    }

    private static Date convertirFecha(String fechaTxt) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            return sdf.parse(fechaTxt);
        } catch (ParseException e) {
            return null;
        }
    }

    // --- POLIMORFISMO + INSTANCEOF CON CASTING CLÁSICO ---
    private static void mostrarDetallePolimorfico(Contenido contenido) {
        if (contenido == null) {
            return;
        }
        System.out.println(contenido.toString());
        System.out.println(" -> Tiempo estimado de consumo: " + contenido.calcularTiempoConsumo() + " minutos.");
        System.out.printf(" -> Valoración promedio: %.1f/5.0 (%d valoraciones, %d opiniones)%n",
                contenido.calcularPromedioValoraciones(),
                contenido.getCantidadValoraciones(),
                contenido.getCantidadOpiniones());

        if (contenido instanceof Libro) {
            Libro l = (Libro) contenido;
            System.out.println(" -> Detalle específico (Libro): " + l.getNumeroPaginas() + " páginas.");
        } else if (contenido instanceof Pelicula) {
            Pelicula p = (Pelicula) contenido;
            System.out.println(" -> Detalle específico (Película): Clasificación " + p.getClasificacion());
        } else if (contenido instanceof Serie) {
            Serie s = (Serie) contenido;
            System.out.println(" -> Detalle específico (Serie): " + s.getNumeroTemporadas() + " temporadas.");
        } else if (contenido instanceof Videojuego) {
            Videojuego v = (Videojuego) contenido;
            System.out.println(" -> Detalle específico (Videojuego): Plataforma " + v.getPlataforma());
        }
    }
}