package ec.edu.uce.gestor.Enum;

public enum ClasificacionEdad {
    TODO_PUBLICO("E / Todo Público"),
    MAYORES_10("E10+ / +10"),
    ADOLESCENTES("T / PG-13"),
    MAYORES_17("M / +17"),
    ADULTOS("AO / +18"),
    SIN_CLASIFICACION("Sin clasificación");

    private final String etiqueta;

    private ClasificacionEdad(String etiqueta) {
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