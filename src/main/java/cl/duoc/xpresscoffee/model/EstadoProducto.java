package cl.duoc.xpresscoffee.model;

public enum EstadoProducto {
    DISPONIBLE("Disponible"), BAJO_STOCK("Bajo stock"), AGOTADO("Agotado");

    private static final int STOCK_MINIMO = 3;
    private final String etiqueta;

    EstadoProducto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public static EstadoProducto desdeStock(int stock) {
        if (stock < 0) throw new ValidacionNegocioException("Stock no puede ser negativo.");
        if (stock == 0) return AGOTADO;
        if (stock <= STOCK_MINIMO) return BAJO_STOCK;
        return DISPONIBLE;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
