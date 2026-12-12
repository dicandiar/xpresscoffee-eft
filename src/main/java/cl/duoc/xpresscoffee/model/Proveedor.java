package cl.duoc.xpresscoffee.model;

public class Proveedor {
    private final String rut, nombre, telefono, zonaOrigen;
    public Proveedor(String rut, String nombre, String telefono, String zonaOrigen) {
        if (rut==null||rut.isBlank()||nombre==null||nombre.isBlank()||zonaOrigen==null||zonaOrigen.isBlank()||telefono==null||!telefono.matches("[0-9]{9}")) throw new ValidacionNegocioException("Complete el proveedor; teléfono de 9 dígitos.");
        this.rut = rut.trim().toUpperCase();
        this.nombre = nombre.trim();
        this.telefono = telefono;
        this.zonaOrigen = zonaOrigen.trim();
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getZonaOrigen() {
        return zonaOrigen;
    }

    public String toString() {
        return nombre+" ("+rut+")";
    }
}
