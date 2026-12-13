package ec.edu.uce.gestor.Enum;

public enum TipoContenido {
    LIBRO("Libro"),
    PELICULA("Película"),
    SERIE("Serie"),
    VIDEOJUEGO("Videojuego"),
    SIN_ASIGNAR("Sin asignar");

    private final String etiqueta;

    private TipoContenido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}

