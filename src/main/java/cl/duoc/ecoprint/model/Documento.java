package cl.duoc.ecoprint.model;

public class Documento extends OrdenImpresion {
    public static final String MODALIDAD_BN = "Blanco y negro";
    public static final String MODALIDAD_COLOR = "Color";
    private static final int TARIFA_BN = 50;
    private static final int TARIFA_COLOR = 150;

    private int numeroPaginas;
    private String modalidad;

    public Documento(String codigo, String descripcion, int cantidadCopias, EstadoOrden estado,
                     Cliente cliente, int numeroPaginas, String modalidad) {
        super(codigo, descripcion, cantidadCopias, estado, cliente);
        this.numeroPaginas = numeroPaginas;
        this.modalidad = modalidad;
    }

    public int getNumeroPaginas() {
        return numeroPaginas;
    }

    public void setNumeroPaginas(int numeroPaginas) {
        this.numeroPaginas = numeroPaginas;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        this.modalidad = modalidad;
    }

    @Override
    public int calcularValor() {
        int tarifa = MODALIDAD_COLOR.equalsIgnoreCase(modalidad) ? TARIFA_COLOR : TARIFA_BN;
        return getCantidadCopias() * numeroPaginas * tarifa;
    }

    @Override
    public String getTipo() {
        return "Documento";
    }

    @Override
    public String obtenerResumen() {
        return String.format(
                "Orden %s [Documento] | Cliente: %s | %d copias x %d págs (%s) | Estado: %s | Total: $%,d",
                getCodigo(), getCliente().getNombre(), getCantidadCopias(),
                numeroPaginas, modalidad, getEstado().getEtiqueta(), calcularValor()
        );
    }
}
