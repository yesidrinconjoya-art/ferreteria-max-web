package co.ferreteriamax.inventario.servicio;

import co.ferreteriamax.inventario.dao.CategoriaDAO;
import co.ferreteriamax.inventario.dao.ProductoDAO;
import co.ferreteriamax.inventario.excepcion.ValidacionException;
import co.ferreteriamax.inventario.modelo.Categoria;
import co.ferreteriamax.inventario.modelo.Producto;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Capa de logica de negocio del modulo de inventario.
 * Valida los datos antes de enviarlos a la capa DAO.
 *
 * @author Yesid Mauricio Rincon Joya
 */
public class ProductoServicio {

    private final ProductoDAO productoDAO;
    private final CategoriaDAO categoriaDAO;

    public ProductoServicio(ProductoDAO productoDAO, CategoriaDAO categoriaDAO) {
        this.productoDAO = productoDAO;
        this.categoriaDAO = categoriaDAO;
    }

    /** Registra un producto nuevo despues de validarlo. */
    public int registrarProducto(Producto producto) throws ValidacionException, SQLException {
        validarProducto(producto);
        if (productoDAO.buscarPorCodigo(producto.getCodigo()).isPresent()) {
            throw new ValidacionException(
                    "Ya existe un producto con el codigo " + producto.getCodigo());
        }
        return productoDAO.insertar(producto);
    }

    public List<Producto> consultarTodos() throws SQLException {
        return productoDAO.listarTodos();
    }

    public Optional<Producto> consultarPorId(int idProducto) throws SQLException {
        return productoDAO.buscarPorId(idProducto);
    }

    public List<Producto> consultarPorNombre(String texto) throws SQLException {
        return productoDAO.buscarPorNombre(texto.trim());
    }

    public List<Producto> consultarStockBajo() throws SQLException {
        return productoDAO.listarStockBajo();
    }

    public List<Categoria> consultarCategorias() throws SQLException {
        return categoriaDAO.listarTodas();
    }

    /** Actualiza un producto existente despues de validarlo. */
    public boolean actualizarProducto(Producto producto) throws ValidacionException, SQLException {
        validarProducto(producto);
        Optional<Producto> mismoCodigo = productoDAO.buscarPorCodigo(producto.getCodigo());
        if (mismoCodigo.isPresent()
                && mismoCodigo.get().getIdProducto() != producto.getIdProducto()) {
            throw new ValidacionException(
                    "El codigo " + producto.getCodigo() + " ya pertenece a otro producto");
        }
        return productoDAO.actualizar(producto);
    }

    public boolean eliminarProducto(int idProducto) throws SQLException {
        return productoDAO.eliminar(idProducto);
    }

    /** Reglas de negocio basicas del producto. */
    private void validarProducto(Producto producto) throws ValidacionException, SQLException {
        if (esVacio(producto.getCodigo())) {
            throw new ValidacionException("El codigo es obligatorio");
        }
        if (producto.getCodigo().length() > 20) {
            throw new ValidacionException("El codigo no puede superar 20 caracteres");
        }
        if (esVacio(producto.getNombre())) {
            throw new ValidacionException("El nombre es obligatorio");
        }
        if (producto.getPrecioCompra() == null
                || producto.getPrecioCompra().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidacionException("El precio de compra debe ser mayor o igual a cero");
        }
        if (producto.getPrecioVenta() == null
                || producto.getPrecioVenta().compareTo(producto.getPrecioCompra()) < 0) {
            throw new ValidacionException(
                    "El precio de venta no puede ser menor al precio de compra");
        }
        if (producto.getStock() < 0 || producto.getStockMinimo() < 0) {
            throw new ValidacionException("El stock y el stock minimo no pueden ser negativos");
        }
        if (!categoriaDAO.existe(producto.getIdCategoria())) {
            throw new ValidacionException(
                    "La categoria " + producto.getIdCategoria() + " no existe");
        }
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
