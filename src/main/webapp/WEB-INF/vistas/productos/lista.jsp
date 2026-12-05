<%--
    Vista: lista de productos (CONSULTA).
    Elementos JSP usados: directivas page e include, declaracion, scriptlets,
    expresiones, Expression Language (EL), accion jsp:include con jsp:param
    y objetos implicitos request y session.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="co.ferreteriamax.inventario.modelo.Producto" %>
<%@ page import="co.ferreteriamax.inventario.util.HtmlUtil" %>

<%!
    /* Declaracion JSP: metodo disponible en toda la pagina */
    private String claseStock(Producto producto) {
        return producto.requiereReabastecimiento() ? "etiqueta etiqueta-alerta" : "etiqueta etiqueta-ok";
    }
%>

<%
    @SuppressWarnings("unchecked")
    List<Producto> productos = (List<Producto>) request.getAttribute("productos");
    String textoBusqueda = (String) request.getAttribute("textoBusqueda");
%>

<jsp:include page="/WEB-INF/vistas/plantilla/encabezado.jsp">
    <jsp:param name="titulo" value="Inventario"/>
</jsp:include>

<%@ include file="/WEB-INF/vistas/plantilla/mensajes.jspf" %>

<section class="tarjeta">
    <div class="encabezado-seccion">
        <h1>${tituloLista}</h1>

        <%-- Formulario con metodo GET: la busqueda solo consulta, no modifica datos --%>
        <form class="buscador" action="${pageContext.request.contextPath}/productos" method="get">
            <input type="hidden" name="accion" value="buscar">
            <input type="search" name="q" placeholder="Buscar por nombre..."
                   value="<%= HtmlUtil.escapar(textoBusqueda) %>">
            <button type="submit" class="boton">Buscar</button>
        </form>
    </div>

    <% if (productos == null || productos.isEmpty()) { %>
        <p class="vacio">No se encontraron productos.</p>
    <% } else { %>
        <table class="tabla">
            <thead>
            <tr>
                <th>Código</th>
                <th>Nombre</th>
                <th>Categoría</th>
                <th class="num">Precio venta</th>
                <th class="num">Stock</th>
                <th>Acciones</th>
            </tr>
            </thead>
            <tbody>
            <% for (Producto producto : productos) { %>
                <tr>
                    <td><%= HtmlUtil.escapar(producto.getCodigo()) %></td>
                    <td>
                        <strong><%= HtmlUtil.escapar(producto.getNombre()) %></strong>
                        <div class="detalle"><%= HtmlUtil.escapar(producto.getDescripcion()) %></div>
                    </td>
                    <td><%= HtmlUtil.escapar(producto.getNombreCategoria()) %></td>
                    <td class="num"><%= HtmlUtil.formatearPesos(producto.getPrecioVenta()) %></td>
                    <td class="num">
                        <span class="<%= claseStock(producto) %>"><%= producto.getStock() %></span>
                    </td>
                    <td>
                        <div class="acciones">
                        <%-- Enlace GET: abre el formulario de edicion --%>
                        <a class="boton boton-secundario"
                           href="${pageContext.request.contextPath}/productos?accion=editar&id=<%= producto.getIdProducto() %>">Editar</a>

                        <%-- Formulario POST: la eliminacion modifica datos --%>
                        <form action="${pageContext.request.contextPath}/productos" method="post"
                              onsubmit="return confirm('¿Eliminar el producto <%= HtmlUtil.escapar(producto.getCodigo()) %>?');">
                            <input type="hidden" name="accion" value="eliminar">
                            <input type="hidden" name="id" value="<%= producto.getIdProducto() %>">
                            <button type="submit" class="boton boton-peligro">Eliminar</button>
                        </form>
                        </div>
                    </td>
                </tr>
            <% } %>
            </tbody>
        </table>
        <p class="total">Total: <strong><%= productos.size() %></strong> producto(s)</p>
    <% } %>
</section>

<jsp:include page="/WEB-INF/vistas/plantilla/pie.jsp"/>
