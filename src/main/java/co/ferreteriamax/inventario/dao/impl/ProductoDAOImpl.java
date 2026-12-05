package co.ferreteriamax.inventario.dao.impl;

import co.ferreteriamax.inventario.config.ConexionBD;
import co.ferreteriamax.inventario.dao.ProductoDAO;
import co.ferreteriamax.inventario.modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC del acceso a datos de productos.
 * <p>
 * Todas las sentencias usan {@link PreparedStatement} con parametros
 * para evitar inyeccion SQL, y try-with-resources para cerrar
 * conexiones, sentencias y resultados automaticamente.
 *
 * @author Yesid Mauricio Rincon Joya
 */
public class ProductoDAOImpl implements ProductoDAO {

    private static final String SQL_SELECT_BASE =
            "SELECT p.id_producto, p.codigo, p.nombre, p.descripcion, "
            + "p.precio_compra, p.precio_venta, p.stock, p.stock_minimo, "
            + "p.id_categoria, c.nombre AS nombre_categoria, p.fecha_registro "
            + "FROM producto p INNER JOIN categoria c ON c.id_categoria = p.id_categoria ";

    private static final String SQL_INSERTAR =
            "INSERT INTO producto (codigo, nombre, descripcion, precio_compra, "
            + "precio_venta, stock, stock_minimo, id_categoria) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_LISTAR_TODOS =
            SQL_SELECT_BASE + "ORDER BY p.nombre";

    private static final String SQL_BUSCAR_POR_ID =
            SQL_SELECT_BASE + "WHERE p.id_producto = ?";

    private static final String SQL_BUSCAR_POR_CODIGO =
            SQL_SELECT_BASE + "WHERE UPPER(p.codigo) = UPPER(?)";

    private static final String SQL_BUSCAR_POR_NOMBRE =
            SQL_SELECT_BASE + "WHERE LOWER(p.nombre) LIKE LOWER(?) ORDER BY p.nombre";

    private static final String SQL_STOCK_BAJO =
            SQL_SELECT_BASE + "WHERE p.stock <= p.stock_minimo ORDER BY p.stock";

    private static final String SQL_ACTUALIZAR =
            "UPDATE producto SET codigo = ?, nombre = ?, descripcion = ?, "
            + "precio_compra = ?, precio_venta = ?, stock = ?, stock_minimo = ?, "
            + "id_categoria = ? WHERE id_producto = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM producto WHERE id_producto = ?";

    @Override
    public int insertar(Producto producto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(sentencia, producto);
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    int idGenerado = llaves.getInt(1);
                    producto.setIdProducto(idGenerado);
                    return idGenerado;
                }
            }
            throw new SQLException("No se obtuvo el id del producto insertado");
        }
    }

    @Override
    public List<Producto> listarTodos() throws SQLException {
        return consultarLista(SQL_LISTAR_TODOS, null);
    }

    @Override
    public Optional<Producto> buscarPorId(int idProducto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
            sentencia.setInt(1, idProducto);
            return consultarUno(sentencia);
        }
    }

    @Override
    public Optional<Producto> buscarPorCodigo(String codigo) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_CODIGO)) {
            sentencia.setString(1, codigo);
            return consultarUno(sentencia);
        }
    }

    @Override
    public List<Producto> buscarPorNombre(String texto) throws SQLException {
        return consultarLista(SQL_BUSCAR_POR_NOMBRE, "%" + texto + "%");
    }

    @Override
    public List<Producto> listarStockBajo() throws SQLException {
        return consultarLista(SQL_STOCK_BAJO, null);
    }

    @Override
    public boolean actualizar(Producto producto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            asignarParametros(sentencia, producto);
            sentencia.setInt(9, producto.getIdProducto());
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idProducto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setInt(1, idProducto);
            return sentencia.executeUpdate() > 0;
        }
    }

    // ---------------------------------------------------------------
    // Metodos auxiliares
    // ---------------------------------------------------------------

    /** Asigna los 8 parametros comunes de INSERT y UPDATE. */
    private void asignarParametros(PreparedStatement sentencia, Producto producto)
            throws SQLException {
        sentencia.setString(1, producto.getCodigo());
        sentencia.setString(2, producto.getNombre());
        sentencia.setString(3, producto.getDescripcion());
        sentencia.setBigDecimal(4, producto.getPrecioCompra());
        sentencia.setBigDecimal(5, producto.getPrecioVenta());
        sentencia.setInt(6, producto.getStock());
        sentencia.setInt(7, producto.getStockMinimo());
        sentencia.setInt(8, producto.getIdCategoria());
    }

    private List<Producto> consultarLista(String sql, String parametro) throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            if (parametro != null) {
                sentencia.setString(1, parametro);
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    productos.add(mapearProducto(resultado));
                }
            }
        }
        return productos;
    }

    private Optional<Producto> consultarUno(PreparedStatement sentencia) throws SQLException {
        try (ResultSet resultado = sentencia.executeQuery()) {
            return resultado.next()
                    ? Optional.of(mapearProducto(resultado))
                    : Optional.empty();
        }
    }

    /** Convierte la fila actual del ResultSet en un objeto Producto. */
    private Producto mapearProducto(ResultSet resultado) throws SQLException {
        Producto producto = new Producto();
        producto.setIdProducto(resultado.getInt("id_producto"));
        producto.setCodigo(resultado.getString("codigo"));
        producto.setNombre(resultado.getString("nombre"));
        producto.setDescripcion(resultado.getString("descripcion"));
        producto.setPrecioCompra(resultado.getBigDecimal("precio_compra"));
        producto.setPrecioVenta(resultado.getBigDecimal("precio_venta"));
        producto.setStock(resultado.getInt("stock"));
        producto.setStockMinimo(resultado.getInt("stock_minimo"));
        producto.setIdCategoria(resultado.getInt("id_categoria"));
        producto.setNombreCategoria(resultado.getString("nombre_categoria"));
        Timestamp fecha = resultado.getTimestamp("fecha_registro");
        if (fecha != null) {
            producto.setFechaRegistro(fecha.toLocalDateTime());
        }
        return producto;
    }
}
