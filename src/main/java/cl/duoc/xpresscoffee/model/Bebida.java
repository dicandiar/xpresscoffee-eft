package cl.duoc.xpresscoffee.model;

public class Bebida extends Producto implements Vendible {
    private final Tamano tamano;
    private final Temperatura temperatura;
    private final boolean tieneLeche;
    public Bebida(String codigo, String nombre, int precioBase, int stock, EstadoProducto estado, Proveedor proveedor, Tamano tamano, Temperatura temperatura, boolean tieneLeche) {
        super(codigo, nombre, precioBase, stock, estado, proveedor);
        if (tamano==null||temperatura==null)throw new ValidacionNegocioException("Seleccione tamaño y temperatura.");
        this.tamano = tamano;
        this.temperatura = temperatura;
        this.tieneLeche = tieneLeche;
    }

    public Tamano getTamano() {
        return tamano;
    }

    public Temperatura getTemperatura() {
        return temperatura;
    }

    public boolean getTieneLeche() {
        return tieneLeche;
    }

    public String getTipo() {
        return "Bebida";
    }

    @Override
    public int calcularPrecioFinal() {
        return getPrecioBase()+(tamano==Tamano.GRANDE?800:0)+(temperatura==Temperatura.CALIENTE&&tieneLeche?400:0)+(temperatura==Temperatura.FRIO?200:0);
    }
}
