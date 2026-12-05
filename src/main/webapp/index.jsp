<%-- Pagina de inicio del modulo de inventario --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.time.LocalTime" %>

<%!
    /* Declaracion JSP: saludo segun la hora del servidor */
    private String saludo() {
        int hora = LocalTime.now().getHour();
        if (hora < 12) {
            return "Buenos días";
        }
        return hora < 18 ? "Buenas tardes" : "Buenas noches";
    }
%>

<jsp:include page="/WEB-INF/vistas/plantilla/encabezado.jsp">
    <jsp:param name="titulo" value="Inicio"/>
</jsp:include>

<section class="portada">
    <h1><%= saludo() %>, bienvenido al inventario</h1>
    <p>Módulo web del ERP <strong>Ferretería Max</strong> para registrar, consultar,
        actualizar y eliminar los productos de la tienda.</p>

    <%-- Formulario GET: envia la busqueda al servlet como parametro en la URL --%>
    <form class="buscador buscador-grande" action="${pageContext.request.contextPath}/productos" method="get">
        <input type="hidden" name="accion" value="buscar">
        <input type="search" name="q" placeholder="¿Qué producto busca? Ej: martillo" required>
        <button type="submit" class="boton boton-acento">Buscar</button>
    </form>

    <div class="accesos">
        <a class="acceso" href="${pageContext.request.contextPath}/productos">
            <strong>Ver inventario</strong><span>Lista completa de productos</span>
        </a>
        <a class="acceso" href="${pageContext.request.contextPath}/productos?accion=nuevo">
            <strong>Registrar producto</strong><span>Formulario de ingreso</span>
        </a>
        <a class="acceso" href="${pageContext.request.contextPath}/productos?accion=stockBajo">
            <strong>Stock bajo</strong><span>Productos por reabastecer</span>
        </a>
    </div>
</section>

<jsp:include page="/WEB-INF/vistas/plantilla/pie.jsp"/>
