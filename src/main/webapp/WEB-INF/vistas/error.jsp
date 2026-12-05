<%-- Pagina de error. La directiva isErrorPage habilita el objeto implicito "exception". --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ page import="co.ferreteriamax.inventario.util.HtmlUtil" %>
<%
    Throwable causa = exception;
    while (causa != null && causa.getCause() != null) {
        causa = causa.getCause();
    }
    Object codigoEstado = request.getAttribute("jakarta.servlet.error.status_code");
%>
<jsp:include page="/WEB-INF/vistas/plantilla/encabezado.jsp">
    <jsp:param name="titulo" value="Error"/>
</jsp:include>

<section class="tarjeta">
    <h1>Ocurrió un problema</h1>
    <% if (causa != null) { %>
        <p>No fue posible completar la operación.</p>
        <div class="alerta alerta-error"><%= HtmlUtil.escapar(causa.getMessage()) %></div>
        <p class="detalle">Verifique que PostgreSQL esté encendido y que los datos de
            <code>db.properties</code> sean correctos.</p>
    <% } else { %>
        <p>La página solicitada no existe (código <%= HtmlUtil.escapar(codigoEstado) %>).</p>
    <% } %>
    <a class="boton" href="${pageContext.request.contextPath}/productos">Volver al inventario</a>
</section>

<jsp:include page="/WEB-INF/vistas/plantilla/pie.jsp"/>
