package ec.edu.uce.gestor.Enum;

public enum EstadoSolicitud {
    PENDIENTE("Pendiente"),
    APROBADA("Aprobada"),
    CONSUMIDA("Consumido"),
    RECHAZADA("Rechazada");

    private final String descripcion;

    // Constructor privado (en los enum siempre es private)
    private EstadoSolicitud(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
