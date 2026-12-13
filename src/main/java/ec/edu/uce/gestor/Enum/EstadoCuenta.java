package ec.edu.uce.gestor.Enum;

public enum EstadoCuenta {
    ACTIVA("Activa"),
    SUSPENDIDA("Suspendida"),
    INACTIVA("Inactiva");

    private final String descripcion;

    private EstadoCuenta(String descripcion) {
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