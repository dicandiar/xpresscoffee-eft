package cl.duoc.xpresscoffee.dao;

import cl.duoc.xpresscoffee.model.*;
import cl.duoc.xpresscoffee.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
public class ProductoJdbcDAO implements ProductoDAO {
    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.*,v.nombre AS proveedor_nombre,v.telefono,v.zona_origen FROM producto p JOIN proveedor v ON p.proveedor_rut=v.rut ORDER BY p.codigo";
        try (Connection conexion = ConexionBD.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql); ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Proveedor v = new Proveedor(resultado.getString("proveedor_rut"), resultado.getString("proveedor_nombre"), resultado.getString("telefono"), resultado.getString("zona_origen"));
                String cod = resultado.getString("codigo"), nom = resultado.getString("nombre");
                int precio = resultado.getInt("precio_base"), stock = resultado.getInt("stock");
                EstadoProducto estado = EstadoProducto.desdeStock(stock);
                if (resultado.getString("tipo").equals("Bebida"))lista.add(new Bebida(cod, nom, precio, stock, estado, v, Tamano.valueOf(resultado.getString("tamano")), Temperatura.valueOf(resultado.getString("temperatura")), resultado.getBoolean("tiene_leche")));
                else lista.add(new Comida(cod, nom, precio, stock, estado, v, TipoComida.valueOf(resultado.getString("tipo_comida")), resultado.getBoolean("es_vegano"), resultado.getInt("calorias")));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar productos", e);
        }
    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException {
        String sql = "INSERT INTO producto(nombre,tipo,precio_base,stock,estado,proveedor_rut,tamano,temperatura,tiene_leche,tipo_comida,es_vegano,calorias,codigo) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conexion = ConexionBD.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            try (PreparedStatement consulta = conexion.prepareStatement("SELECT codigo FROM producto WHERE codigo = ?")) {
                consulta.setString(1, producto.getCodigo());
                try (ResultSet resultado = consulta.executeQuery()) {
                    if (resultado.next()) {
                        throw new ValidacionNegocioException("Código ya registrado.");
                    }
                }
            }
            sentencia.setString(1, producto.getNombre());
            sentencia.setString(2, producto.getTipo());
            sentencia.setInt(3, producto.getPrecioBase());
            sentencia.setInt(4, producto.getStock());
            sentencia.setString(5, producto.getEstado().name());
            sentencia.setString(6, producto.getProveedor().getRut());
            sentencia.setNull(7, Types.VARCHAR);
            sentencia.setNull(8, Types.VARCHAR);
            sentencia.setNull(9, Types.BOOLEAN);
            sentencia.setNull(10, Types.VARCHAR);
            sentencia.setNull(11, Types.BOOLEAN);
            sentencia.setNull(12, Types.INTEGER);
            if (producto instanceof Bebida b) {
                sentencia.setString(7, b.getTamano().name());
                sentencia.setString(8, b.getTemperatura().name());
                sentencia.setBoolean(9, b.getTieneLeche());
            } else if (producto instanceof Comida a) {
                sentencia.setString(10, a.getTipoComida().name());
                sentencia.setBoolean(11, a.getEsVegano());
                sentencia.setInt(12, a.getCalorias());
            }
            sentencia.setString(13, producto.getCodigo());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el producto.", e);
        }
    }

    @Override
    public void actualizar(Producto producto) throws PersistenciaException {
        String sql = "UPDATE producto SET nombre=?,tipo=?,precio_base=?,stock=?,estado=?,proveedor_rut=?,tamano=?,temperatura=?,tiene_leche=?,tipo_comida=?,es_vegano=?,calorias=? WHERE codigo=?";
        try (Connection conexion = ConexionBD.getConnection(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, producto.getNombre());
            sentencia.setString(2, producto.getTipo());
            sentencia.setInt(3, producto.getPrecioBase());
            sentencia.setInt(4, producto.getStock());
            sentencia.setString(5, producto.getEstado().name());
            sentencia.setString(6, producto.getProveedor().getRut());
            sentencia.setNull(7, Types.VARCHAR);
            sentencia.setNull(8, Types.VARCHAR);
            sentencia.setNull(9, Types.BOOLEAN);
            sentencia.setNull(10, Types.VARCHAR);
            sentencia.setNull(11, Types.BOOLEAN);
            sentencia.setNull(12, Types.INTEGER);
            if (producto instanceof Bebida b) {
                sentencia.setString(7, b.getTamano().name());
                sentencia.setString(8, b.getTemperatura().name());
                sentencia.setBoolean(9, b.getTieneLeche());
            } else if (producto instanceof Comida a) {
                sentencia.setString(10, a.getTipoComida().name());
                sentencia.setBoolean(11, a.getEsVegano());
                sentencia.setInt(12, a.getCalorias());
            }
            sentencia.setString(13, producto.getCodigo());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el producto.", e);
        }
    }

    @Override
    public void eliminar(String codigo)throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection(); PreparedStatement sentencia = conexion.prepareStatement("DELETE FROM producto WHERE codigo=?")) {
            sentencia.setString(1, codigo);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar", e);
        }
    }
}
