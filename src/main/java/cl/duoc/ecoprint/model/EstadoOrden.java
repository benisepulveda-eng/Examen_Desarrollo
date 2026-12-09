package cl.duoc.ecoprint.model;

public enum EstadoOrden {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean puedeAvanzarA(EstadoOrden destino) {
        if (this == destino) {
            return true;
        }
        return (this == PENDIENTE && destino == EN_PROCESO)
                || (this == EN_PROCESO && destino == FINALIZADA);
    }

    public static EstadoOrden fromEtiqueta(String texto) {
        for (EstadoOrden estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase(texto) || estado.name().equalsIgnoreCase(texto)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado de orden no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
