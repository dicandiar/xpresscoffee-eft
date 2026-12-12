package cl.duoc.xpresscoffee.dao;

import java.util.List;
import cl.duoc.xpresscoffee.model.*;
public interface ProductoDAO {
    List<Producto> obtenerTodos() throws PersistenciaException;
    void insertar(Producto p) throws PersistenciaException;
    void actualizar(Producto p) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
