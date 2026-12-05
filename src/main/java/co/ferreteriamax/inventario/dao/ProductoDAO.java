package co.ferreteriamax.inventario.dao;

import co.ferreteriamax.inventario.modelo.Producto;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad Producto.
 * Define las operaciones CRUD: insertar, consultar, actualizar y eliminar.
 *
 * @author Yesid Mauricio Rincon Joya
 */
public interface ProductoDAO {

    /** Inserta un producto y devuelve el id generado por la base de datos. */
    int insertar(Producto producto) throws SQLException;

    /** Consulta todos los productos ordenados por nombre. */
    List<Producto> listarTodos() throws SQLException;

    /** Consulta un producto por su identificador. */
    Optional<Producto> buscarPorId(int idProducto) throws SQLException;

    /** Consulta un producto por su codigo unico. */
    Optional<Producto> buscarPorCodigo(String codigo) throws SQLException;

    /** Consulta productos cuyo nombre contenga el texto indicado. */
    List<Producto> buscarPorNombre(String texto) throws SQLException;

    /** Consulta productos con stock igual o inferior al minimo. */
    List<Producto> listarStockBajo() throws SQLException;

    /** Actualiza todos los datos de un producto. Devuelve true si se modifico. */
    boolean actualizar(Producto producto) throws SQLException;

    /** Elimina un producto por su id. Devuelve true si se elimino. */
    boolean eliminar(int idProducto) throws SQLException;
}
