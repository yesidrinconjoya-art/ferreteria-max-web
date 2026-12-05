package co.ferreteriamax.inventario.controlador;

import co.ferreteriamax.inventario.dao.impl.CategoriaDAOImpl;
import co.ferreteriamax.inventario.dao.impl.ProductoDAOImpl;
import co.ferreteriamax.inventario.excepcion.ValidacionException;
import co.ferreteriamax.inventario.modelo.Producto;
import co.ferreteriamax.inventario.servicio.ProductoServicio;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Controlador web del modulo de inventario de Ferreteria Max.
 * <p>
 * Metodo GET (consultas y formularios, no modifican datos):
 * <ul>
 *   <li>/productos                      lista todos los productos</li>
 *   <li>/productos?accion=buscar&amp;q=  busca por nombre</li>
 *   <li>/productos?accion=stockBajo     productos por reabastecer</li>
 *   <li>/productos?accion=nuevo         formulario de registro</li>
 *   <li>/productos?accion=editar&amp;id= formulario de edicion</li>
 * </ul>
 * Metodo POST (modifican datos):
 * <ul>
 *   <li>accion=guardar   inserta (sin id) o actualiza (con id)</li>
 *   <li>accion=eliminar  elimina el producto indicado</li>
 * </ul>
 *
 * @author Yesid Mauricio Rincon Joya
 */
@WebServlet(name = "ProductoServlet", urlPatterns = "/productos")
public class ProductoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VISTA_LISTA = "/WEB-INF/vistas/productos/lista.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/vistas/productos/formulario.jsp";
    private static final String ATRIBUTO_MENSAJE = "mensaje";

    private transient ProductoServicio productoServicio;

    @Override
    public void init() {
        productoServicio = new ProductoServicio(new ProductoDAOImpl(), new CategoriaDAOImpl());
    }

    // ---------------------------------------------------------------
    // GET: consultas y formularios
    // ---------------------------------------------------------------

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = valorOVacio(peticion.getParameter("accion"));
        try {
            switch (accion) {
                case "buscar" -> buscarProductos(peticion, respuesta);
                case "stockBajo" -> listarStockBajo(peticion, respuesta);
                case "nuevo" -> mostrarFormulario(peticion, respuesta, new Producto());
                case "editar" -> mostrarFormularioEdicion(peticion, respuesta);
                default -> listarProductos(peticion, respuesta);
            }
        } catch (SQLException e) {
            throw new ServletException("Error consultando la base de datos", e);
        }
    }

    // ---------------------------------------------------------------
    // POST: insercion, actualizacion y eliminacion
    // ---------------------------------------------------------------

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = valorOVacio(peticion.getParameter("accion"));
        try {
            switch (accion) {
                case "guardar" -> guardarProducto(peticion, respuesta);
                case "eliminar" -> eliminarProducto(peticion, respuesta);
                default -> respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Accion no valida: " + accion);
            }
        } catch (SQLException e) {
            throw new ServletException("Error guardando en la base de datos", e);
        }
    }

    // ---------------------------------------------------------------
    // Acciones
    // ---------------------------------------------------------------

    private void listarProductos(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        mostrarLista(peticion, respuesta, productoServicio.consultarTodos(), "Todos los productos");
    }

    private void buscarProductos(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        String textoBusqueda = valorOVacio(peticion.getParameter("q")).trim();
        peticion.setAttribute("textoBusqueda", textoBusqueda);
        mostrarLista(peticion, respuesta, productoServicio.consultarPorNombre(textoBusqueda),
                "Resultados de la busqueda");
    }

    private void listarStockBajo(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        mostrarLista(peticion, respuesta, productoServicio.consultarStockBajo(),
                "Productos por reabastecer");
    }

    private void mostrarFormularioEdicion(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Optional<Producto> encontrado = productoServicio.consultarPorId(
                convertirEntero(peticion.getParameter("id")));
        if (encontrado.isEmpty()) {
            redirigirConMensaje(peticion, respuesta, "El producto solicitado no existe.");
            return;
        }
        mostrarFormulario(peticion, respuesta, encontrado.get());
    }

    private void guardarProducto(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, ServletException, IOException {
        Producto producto = new Producto();
        try {
            leerFormulario(peticion, producto);
            if (producto.getIdProducto() == 0) {
                productoServicio.registrarProducto(producto);
                redirigirConMensaje(peticion, respuesta,
                        "Producto \"" + producto.getNombre() + "\" registrado correctamente.");
            } else {
                productoServicio.actualizarProducto(producto);
                redirigirConMensaje(peticion, respuesta,
                        "Producto \"" + producto.getNombre() + "\" actualizado correctamente.");
            }
        } catch (ValidacionException e) {
            // Se vuelve a mostrar el formulario con los datos digitados y el error
            peticion.setAttribute("error", e.getMessage());
            mostrarFormulario(peticion, respuesta, producto);
        }
    }

    private void eliminarProducto(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws SQLException, IOException {
        int idProducto = convertirEntero(peticion.getParameter("id"));
        boolean eliminado = productoServicio.eliminarProducto(idProducto);
        redirigirConMensaje(peticion, respuesta, eliminado
                ? "Producto eliminado correctamente."
                : "No se encontro el producto a eliminar.");
    }

    // ---------------------------------------------------------------
    // Metodos auxiliares
    // ---------------------------------------------------------------

    private void mostrarLista(HttpServletRequest peticion, HttpServletResponse respuesta,
                              List<Producto> productos, String tituloLista)
            throws ServletException, IOException {
        peticion.setAttribute("productos", productos);
        peticion.setAttribute("tituloLista", tituloLista);
        peticion.getRequestDispatcher(VISTA_LISTA).forward(peticion, respuesta);
    }

    private void mostrarFormulario(HttpServletRequest peticion, HttpServletResponse respuesta,
                                   Producto producto)
            throws SQLException, ServletException, IOException {
        peticion.setAttribute("producto", producto);
        peticion.setAttribute("categorias", productoServicio.consultarCategorias());
        peticion.getRequestDispatcher(VISTA_FORMULARIO).forward(peticion, respuesta);
    }

    /**
     * Patron Post/Redirect/Get: despues de modificar datos se redirige a la
     * lista, y el mensaje viaja en la sesion para mostrarse una sola vez.
     */
    private void redirigirConMensaje(HttpServletRequest peticion, HttpServletResponse respuesta,
                                     String mensaje) throws IOException {
        peticion.getSession().setAttribute(ATRIBUTO_MENSAJE, mensaje);
        respuesta.sendRedirect(peticion.getContextPath() + "/productos");
    }

    /** Copia los campos del formulario HTML al objeto Producto. */
    private void leerFormulario(HttpServletRequest peticion, Producto producto)
            throws ValidacionException {
        String idTexto = valorOVacio(peticion.getParameter("idProducto"));
        producto.setIdProducto(idTexto.isBlank() ? 0 : convertirEntero(idTexto));
        producto.setCodigo(valorOVacio(peticion.getParameter("codigo")).trim().toUpperCase());
        producto.setNombre(valorOVacio(peticion.getParameter("nombre")).trim());
        producto.setDescripcion(valorOVacio(peticion.getParameter("descripcion")).trim());
        producto.setIdCategoria(convertirEntero(peticion.getParameter("idCategoria")));
        producto.setPrecioCompra(convertirDecimal(peticion.getParameter("precioCompra"),
                "precio de compra"));
        producto.setPrecioVenta(convertirDecimal(peticion.getParameter("precioVenta"),
                "precio de venta"));
        producto.setStock(convertirEnteroCampo(peticion.getParameter("stock"), "stock"));
        producto.setStockMinimo(convertirEnteroCampo(peticion.getParameter("stockMinimo"),
                "stock minimo"));
    }

    private BigDecimal convertirDecimal(String texto, String campo) throws ValidacionException {
        try {
            return new BigDecimal(valorOVacio(texto).trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ValidacionException("El " + campo + " debe ser un numero valido");
        }
    }

    private int convertirEnteroCampo(String texto, String campo) throws ValidacionException {
        try {
            return Integer.parseInt(valorOVacio(texto).trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El " + campo + " debe ser un numero entero");
        }
    }

    /** Convierte un id; si no es valido devuelve 0 (no existe ningun registro con id 0). */
    private int convertirEntero(String texto) {
        try {
            return Integer.parseInt(valorOVacio(texto).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String valorOVacio(String texto) {
        return texto == null ? "" : texto;
    }
}
