package cl.duoc.xpresscoffee.dao;

import cl.duoc.xpresscoffee.model.*;
import cl.duoc.xpresscoffee.conexion.*;
import java.sql.*;
import java.util.*;
public class ProveedorDAO {
    public List<Proveedor> listar() throws PersistenciaException {
        List<Proveedor> lista = new ArrayList<>();
        try (Connection c = ConexionBD.getConnection(); PreparedStatement s = c.prepareStatement("SELECT * FROM proveedor ORDER BY nombre"); ResultSet r = s.executeQuery()) {
            while (r.next())lista.add(new Proveedor(r.getString("rut"), r.getString("nombre"), r.getString("telefono"), r.getString("zona_origen")));
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar proveedores", e);
        }
    }

    public void insertar(Proveedor p)throws PersistenciaException {
        try (Connection c = ConexionBD.getConnection(); PreparedStatement s = c.prepareStatement("INSERT INTO proveedor VALUES (?,?,?,?)")) {
            s.setString(1, p.getRut());
            s.setString(2, p.getNombre());
            s.setString(3, p.getTelefono());
            s.setString(4, p.getZonaOrigen());
            s.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar proveedor (revise RUT único).", e);
        }
    }
}
