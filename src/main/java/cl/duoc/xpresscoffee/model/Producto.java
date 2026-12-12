package cl.duoc.xpresscoffee.model;

public abstract class Producto implements Vendible {
    private final String codigo;
    private String nombre;
    private int precioBase, stock;
    private EstadoProducto estado;
    private Proveedor proveedor;
    protected Producto(String codigo, String nombre, int precioBase, int stock, EstadoProducto estado, Proveedor proveedor) {
        if (codigo==null||!codigo.matches("PRD-[0-9]{3}")) throw new ValidacionNegocioException("Código inválido: use PRD-XXX.");
        this.codigo = codigo;
        setNombre(nombre);
        setPrecioBase(precioBase);
        setStock(stock);
        setProveedor(proveedor);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public int getStock() {
        return stock;
    }

    public EstadoProducto getEstado() {
        return estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setNombre(String v) {
        if (v==null||v.isBlank())throw new ValidacionNegocioException("Nombre obligatorio.");
        nombre = v.trim();
    }

    public void setPrecioBase(int v) {
        if (v<500||v>12000)throw new ValidacionNegocioException("El precio base debe estar entre $500 y $12.000");
        precioBase = v;
    }

    public void setStock(int v) {
        if (v<0)throw new ValidacionNegocioException("Stock no puede ser negativo.");
        stock = v;
        estado = EstadoProducto.desdeStock(stock);
    }

    public void setEstado(EstadoProducto v) {
        // El estado siempre depende del stock, no de una selección manual.
        estado = EstadoProducto.desdeStock(stock);
    }

    public void setProveedor(Proveedor v) {
        if (v==null)throw new ValidacionNegocioException("Seleccione proveedor.");
        proveedor = v;
    }

    public abstract String getTipo();
    public abstract int calcularPrecioFinal();
    public String generarEtiqueta() {
        return codigo+" | "+nombre+" | $"+calcularPrecioFinal();
    }
}
