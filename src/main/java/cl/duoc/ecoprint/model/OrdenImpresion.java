package cl.duoc.ecoprint.model;

public abstract class OrdenImpresion implements Resumible {
    private final String codigo;
    private String descripcion;
    private int cantidadCopias;
    private EstadoOrden estado;
    private Cliente cliente;

    protected OrdenImpresion(String codigo, String descripcion, int cantidadCopias, EstadoOrden estado, Cliente cliente) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadCopias = cantidadCopias;
        this.estado = estado;
        this.cliente = cliente;
    }

    public abstract int calcularValor();

    public abstract String getTipo();

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidadCopias() {
        return cantidadCopias;
    }

    public void setCantidadCopias(int cantidadCopias) {
        this.cantidadCopias = cantidadCopias;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}
