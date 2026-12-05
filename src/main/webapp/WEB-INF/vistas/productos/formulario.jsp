<%--
    Vista: formulario de producto (INSERCION y ACTUALIZACION).
    El formulario se envia con metodo POST al servlet /productos.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="co.ferreteriamax.inventario.modelo.Categoria" %>
<%@ page import="co.ferreteriamax.inventario.modelo.Producto" %>
<%@ page import="co.ferreteriamax.inventario.util.HtmlUtil" %>

<%!
    /* Declaracion JSP: muestra un precio en el campo o vacio si no tiene valor */
    private String valorPrecio(BigDecimal precio) {
        return precio == null ? "" : precio.toPlainString();
    }
%>

<%
    Producto producto = (Producto) request.getAttribute("producto");
    @SuppressWarnings("unchecked")
    List<Categoria> categorias = (List<Categoria>) request.getAttribute("categorias");
    boolean esNuevo = producto.getIdProducto() == 0;
    String titulo = esNuevo ? "Registrar producto" : "Editar producto";
%>

<jsp:include page="/WEB-INF/vistas/plantilla/encabezado.jsp">
    <jsp:param name="titulo" value="<%= titulo %>"/>
</jsp:include>

<%@ include file="/WEB-INF/vistas/plantilla/mensajes.jspf" %>

<section class="tarjeta formulario-tarjeta">
    <h1><%= titulo %></h1>
    <p class="detalle">Los campos marcados con * son obligatorios.</p>

    <%-- Formulario con metodo POST: envia datos que se guardan en la base de datos --%>
    <form class="formulario" action="${pageContext.request.contextPath}/productos" method="post">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="idProducto" value="<%= esNuevo ? "" : producto.getIdProducto() %>">

        <div class="campo">
            <label for="codigo">Código *</label>
            <input id="codigo" name="codigo" type="text" maxlength="20" required
                   placeholder="Ej: HM-003" value="<%= HtmlUtil.escapar(producto.getCodigo()) %>">
        </div>

        <div class="campo">
            <label for="idCategoria">Categoría *</label>
            <select id="idCategoria" name="idCategoria" required>
                <option value="">Seleccione...</option>
                <% for (Categoria categoria : categorias) { %>
                    <option value="<%= categoria.getIdCategoria() %>"
                        <%= categoria.getIdCategoria() == producto.getIdCategoria() ? "selected" : "" %>>
                        <%= HtmlUtil.escapar(categoria.getNombre()) %>
                    </option>
                <% } %>
            </select>
        </div>

        <div class="campo campo-ancho">
            <label for="nombre">Nombre *</label>
            <input id="nombre" name="nombre" type="text" maxlength="100" required
                   value="<%= HtmlUtil.escapar(producto.getNombre()) %>">
        </div>

        <div class="campo campo-ancho">
            <label for="descripcion">Descripción</label>
            <textarea id="descripcion" name="descripcion" maxlength="255" rows="2"><%= HtmlUtil.escapar(producto.getDescripcion()) %></textarea>
        </div>

        <div class="campo">
            <label for="precioCompra">Precio de compra *</label>
            <input id="precioCompra" name="precioCompra" type="number" min="0" step="0.01" required
                   value="<%= valorPrecio(producto.getPrecioCompra()) %>">
        </div>

        <div class="campo">
            <label for="precioVenta">Precio de venta *</label>
            <input id="precioVenta" name="precioVenta" type="number" min="0" step="0.01" required
                   value="<%= valorPrecio(producto.getPrecioVenta()) %>">
        </div>

        <div class="campo">
            <label for="stock">Stock *</label>
            <input id="stock" name="stock" type="number" min="0" step="1" required
                   value="<%= producto.getStock() %>">
        </div>

        <div class="campo">
            <label for="stockMinimo">Stock mínimo *</label>
            <input id="stockMinimo" name="stockMinimo" type="number" min="0" step="1" required
                   value="<%= producto.getStockMinimo() %>">
        </div>

        <div class="botones campo-ancho">
            <a class="boton boton-secundario" href="${pageContext.request.contextPath}/productos">Cancelar</a>
            <button type="submit" class="boton boton-acento"><%= esNuevo ? "Registrar" : "Guardar cambios" %></button>
        </div>
    </form>
</section>

<jsp:include page="/WEB-INF/vistas/plantilla/pie.jsp"/>
