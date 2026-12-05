<%-- Encabezado comun. Se incluye con <jsp:include> y recibe el titulo con <jsp:param> --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="co.ferreteriamax.inventario.util.HtmlUtil" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%= HtmlUtil.escapar(request.getParameter("titulo")) %> | Ferretería Max</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<header class="barra">
    <a class="marca" href="${pageContext.request.contextPath}/">
        <span class="marca-icono">&#9881;</span>
        <span>FERRETERÍA <strong>MAX</strong></span>
    </a>
    <nav class="menu">
        <a href="${pageContext.request.contextPath}/productos">Productos</a>
        <a href="${pageContext.request.contextPath}/productos?accion=stockBajo">Stock bajo</a>
        <a class="boton boton-acento" href="${pageContext.request.contextPath}/productos?accion=nuevo">+ Nuevo producto</a>
    </nav>
</header>
<main class="contenido">
