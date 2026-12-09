package cl.duoc.ecoprint.model;

public class Afiche extends OrdenImpresion {
    public static final String TAMANO_A3 = "A3";
    public static final String TAMANO_A2 = "A2";
    public static final String ACABADO_MATE = "Mate";
    public static final String ACABADO_BRILLANTE = "Brillante";

    private static final int TARIFA_A3 = 2000;
    private static final int TARIFA_A2 = 3500;
    private static final int RECARGO_MATE = 0;
    private static final int RECARGO_BRILLANTE = 500;

    private String tamano;
    private String acabado;

    public Afiche(String codigo, String descripcion, int cantidadCopias, EstadoOrden estado,
                  Cliente cliente, String tamano, String acabado) {
        super(codigo, descripcion, cantidadCopias, estado, cliente);
        this.tamano = tamano;
        this.acabado = acabado;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) {
        this.acabado = acabado;
    }

    @Override
    public int calcularValor() {
        int tarifaTamano = TAMANO_A2.equalsIgnoreCase(tamano) ? TARIFA_A2 : TARIFA_A3;
        int recargo = ACABADO_BRILLANTE.equalsIgnoreCase(acabado) ? RECARGO_BRILLANTE : RECARGO_MATE;
        return getCantidadCopias() * (tarifaTamano + recargo);
    }

    @Override
    public String getTipo() {
        return "Afiche";
    }

    @Override
    public String obtenerResumen() {
        return String.format(
                "Orden %s [Afiche] | Cliente: %s | %d copias (%s, %s) | Estado: %s | Total: $%,d",
                getCodigo(), getCliente().getNombre(), getCantidadCopias(),
                tamano, acabado, getEstado().getEtiqueta(), calcularValor()
        );
    }
}
