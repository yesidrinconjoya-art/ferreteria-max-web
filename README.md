# Ferretería Max — Módulo web de Inventario (Servlets + JSP)

Evidencia SENA **GA7-220501096-AA2-EV02 – Módulos de software codificados y probados**
Aprendiz: **Yesid Mauricio Rincón Joya** — Ficha ADSO 3336199

Versión web del módulo de inventario de Ferretería Max. Usa **formularios HTML** que envían datos a un **Servlet** por los métodos **GET** y **POST**, y muestra la información con páginas **JSP**. Los datos se guardan en **PostgreSQL** mediante **JDBC**, con las capas de modelo, DAO y servicio construidas en la evidencia AA2-EV01.

![Lista de productos](docs/capturas/02-lista-productos.png)

## Tecnologías

- Java 17 o superior
- Jakarta Servlet 6.0 y Jakarta Server Pages 3.1
- Apache Tomcat 10.1
- PostgreSQL 14+ con el driver JDBC 42.7.4
- Maven (empaquetado WAR)
- Git y GitHub

## Formularios HTML, Servlets y métodos GET / POST

Todas las peticiones llegan al servlet `ProductoServlet`, mapeado en `/productos`.

| Método | URL / acción | Formulario o enlace | Operación |
|--------|--------------|---------------------|-----------|
| GET  | `/productos` | Menú "Productos" | Consulta: lista todos los productos |
| GET  | `/productos?accion=buscar&q=...` | Formulario de búsqueda (`method="get"`) en inicio y en la lista | Consulta por nombre |
| GET  | `/productos?accion=stockBajo` | Menú "Stock bajo" | Consulta de productos por reabastecer |
| GET  | `/productos?accion=nuevo` | Botón "+ Nuevo producto" | Muestra el formulario vacío |
| GET  | `/productos?accion=editar&id=...` | Botón "Editar" | Muestra el formulario con los datos |
| POST | `accion=guardar` (sin id) | Formulario de producto (`method="post"`) | Inserción |
| POST | `accion=guardar` (con id) | Formulario de producto (`method="post"`) | Actualización |
| POST | `accion=eliminar` | Botón "Eliminar" (`method="post"`) | Eliminación |

**Criterio usado:** GET para lo que solo consulta o muestra pantallas, porque los parámetros viajan en la URL y la búsqueda se puede guardar o compartir. POST para lo que modifica la base de datos, porque los datos viajan en el cuerpo de la petición y no quedan en la URL ni en el historial.

Después de guardar o eliminar, el servlet aplica el patrón **Post/Redirect/Get**: redirige a la lista y muestra el mensaje de éxito una sola vez, guardado en la sesión. Así, al recargar la página no se repite el envío del formulario.

## Elementos de JSP utilizados

| Elemento | Sintaxis | Dónde se usa |
|----------|----------|--------------|
| Directiva `page` | `<%@ page contentType=... import=... %>` | Todas las JSP |
| Directiva `page` con `isErrorPage` | `<%@ page isErrorPage="true" %>` | `error.jsp` (objeto implícito `exception`) |
| Directiva `include` (estática) | `<%@ include file="mensajes.jspf" %>` | `lista.jsp`, `formulario.jsp` |
| Acción `jsp:include` (dinámica) | `<jsp:include page="encabezado.jsp">` | Encabezado y pie de todas las páginas |
| Acción `jsp:param` | `<jsp:param name="titulo" value="..."/>` | Envía el título al encabezado |
| Declaración | `<%! private String saludo() {...} %>` | `index.jsp`, `lista.jsp`, `formulario.jsp` |
| Scriptlet | `<% for (Producto producto : productos) { %>` | Recorrido de la tabla y de las categorías |
| Expresión | `<%= producto.getStock() %>` | Impresión de datos |
| Expression Language (EL) | `${pageContext.request.contextPath}`, `${tituloLista}` | Rutas de formularios y enlaces, títulos |
| Comentario JSP | `<%-- ... --%>` | Documentación de cada vista |
| Objetos implícitos | `request`, `session`, `exception` | Atributos del servlet, mensajes, errores |

## Arquitectura (MVC)

```
src/main/java/co/ferreteriamax/inventario/
├── controlador/ProductoServlet.java   Controlador: recibe GET y POST
├── filtro/CodificacionFilter.java     Fuerza UTF-8 (tildes y ñ)
├── servicio/ProductoServicio.java     Reglas de negocio y validaciones
├── dao/ + dao/impl/                   Acceso a datos con JDBC (PreparedStatement)
├── modelo/Producto.java, Categoria.java
├── config/ConexionBD.java             Conexión JDBC
├── excepcion/ValidacionException.java
└── util/HtmlUtil.java                 Escapado HTML (anti-XSS) y formato de pesos

src/main/webapp/
├── index.jsp                          Página de inicio
├── css/estilos.css
└── WEB-INF/
    ├── web.xml                        Página de bienvenida y páginas de error
    └── vistas/
        ├── plantilla/encabezado.jsp, pie.jsp, mensajes.jspf
        ├── productos/lista.jsp        Vista de consulta
        ├── productos/formulario.jsp   Vista de inserción y actualización
        └── error.jsp
```

Flujo: **Formulario HTML → ProductoServlet → ProductoServicio → ProductoDAO (JDBC) → PostgreSQL → JSP**

Las JSP están dentro de `WEB-INF`, así que el navegador no puede abrirlas directamente: siempre pasan por el servlet.

## Estándares de codificación

Se sigue **Oracle Code Conventions for Java**, con el formato de **Google Java Style**:

- Paquetes en minúscula: `co.ferreteriamax.inventario.controlador`
- Clases en PascalCase: `ProductoServlet`, `CodificacionFilter`, `HtmlUtil`
- Métodos y variables en camelCase: `guardarProducto()`, `redirigirConMensaje()`, `textoBusqueda`
- Constantes en mayúscula: `VISTA_FORMULARIO`, `ATRIBUTO_MENSAJE`
- Nombres de campos del formulario iguales a los atributos del modelo: `precioVenta`, `stockMinimo`
- Tablas y columnas SQL en snake_case: `precio_venta`

## Pruebas realizadas

Se desplegó en Apache Tomcat 10.1 con PostgreSQL 16 y se verificó:

| # | Prueba | Método | Resultado |
|---|--------|--------|-----------|
| 1 | Abrir inicio y lista de productos | GET | Muestra los 6 productos de ejemplo |
| 2 | Buscar "taladro" | GET | 1 resultado |
| 3 | Registrar producto con tildes | POST | Se guarda y redirige con mensaje de éxito |
| 4 | Recargar la lista después de registrar | GET | El mensaje no se repite |
| 5 | Editar producto (formulario con datos y categoría seleccionada) | GET | Correcto |
| 6 | Guardar con precio de venta menor al de compra | POST | Muestra error y conserva lo digitado |
| 7 | Guardar con un precio no numérico | POST | Muestra error de validación |
| 8 | Registrar un código repetido | POST | Muestra "Ya existe un producto con el código..." |
| 9 | Actualizar nombre, precio y stock | POST | Cambios guardados en la base de datos |
| 10 | Eliminar producto | POST | Se elimina y el total vuelve a 6 |
| 11 | Escribir `<b>` en el nombre | POST | Se muestra como texto, no como HTML (protección XSS) |
| 12 | Abrir una URL inexistente | GET | Página de error 404 personalizada |

Capturas en `docs/capturas/`.

## Cómo ejecutarlo

1. Crear la base de datos y cargar el script:
   ```bash
   psql -U postgres -c "CREATE DATABASE ferreteria_max;"
   psql -U postgres -d ferreteria_max -f database/ferreteria_max_inventario.sql
   ```
2. Revisar usuario y clave en `src/main/resources/db.properties`.
3. Compilar el WAR:
   ```bash
   mvn clean package
   ```
4. Copiar `target/ferreteria-max-web.war` a la carpeta `webapps` de Tomcat 10.1 e iniciar Tomcat.
5. Abrir `http://localhost:8080/ferreteria-max-web/`

En NetBeans o IntelliJ IDEA: abrir la carpeta como proyecto Maven, configurar Tomcat 10.1 como servidor y ejecutar.

> El proyecto usa `jakarta.servlet` (Tomcat 10 o superior). Para Tomcat 9 habría que cambiar los `import jakarta.servlet...` por `javax.servlet...`.
