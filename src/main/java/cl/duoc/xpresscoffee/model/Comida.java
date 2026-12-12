package cl.duoc.xpresscoffee.model;

public class Comida extends Producto implements Vendible {
    private final TipoComida tipoComida;
    private final boolean esVegano;
    private final int calorias;
    public Comida(String codigo, String nombre, int precioBase, int stock, EstadoProducto estado, Proveedor proveedor, TipoComida tipoComida, boolean esVegano, int calorias) {
        super(codigo, nombre, precioBase, stock, estado, proveedor);
        if (tipoComida==null||calorias<50||calorias>900)throw new ValidacionNegocioException("Seleccione tipo y calorías entre 50 y 900.");
        this.tipoComida = tipoComida;
        this.esVegano = esVegano;
        this.calorias = calorias;
    }

    public TipoComida getTipoComida() {
        return tipoComida;
    }

    public boolean getEsVegano() {
        return esVegano;
    }

    public int getCalorias() {
        return calorias;
    }

    public String getTipo() {
        return "Comida";
    }

    @Override
    public int calcularPrecioFinal() {
        return getPrecioBase()+(tipoComida==TipoComida.HELADO?600:0)+(esVegano?500:0)+(calorias>500?300:0);
    }
}
