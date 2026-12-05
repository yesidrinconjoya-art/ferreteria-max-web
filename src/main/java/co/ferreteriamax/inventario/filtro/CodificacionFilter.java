package co.ferreteriamax.inventario.filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;

import java.io.IOException;

/**
 * Filtro que fuerza la codificacion UTF-8 en todas las peticiones y
 * respuestas, para que tildes y la letra n con virgulilla se guarden bien.
 *
 * @author Yesid Mauricio Rincon Joya
 */
@WebFilter("/*")
public class CodificacionFilter implements Filter {

    private static final String CODIFICACION = "UTF-8";

    @Override
    public void doFilter(ServletRequest peticion, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        peticion.setCharacterEncoding(CODIFICACION);
        respuesta.setCharacterEncoding(CODIFICACION);
        cadena.doFilter(peticion, respuesta);
    }
}
