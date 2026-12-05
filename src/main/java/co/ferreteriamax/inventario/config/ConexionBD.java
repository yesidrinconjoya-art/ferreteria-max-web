package co.ferreteriamax.inventario.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Administra la conexion JDBC con la base de datos PostgreSQL.
 * <p>
 * Lee los parametros desde el archivo {@code db.properties} ubicado en
 * el classpath. Cada llamada a {@link #obtenerConexion()} entrega una
 * conexion nueva que debe cerrarse con try-with-resources.
 *
 * @author Yesid Mauricio Rincon Joya
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIGURACION = "db.properties";

    private static final String url;
    private static final String usuario;
    private static final String clave;

    static {
        // En un servidor web (Tomcat) el driver se registra de forma explicita
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontro el driver JDBC de PostgreSQL", e);
        }

        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getClassLoader()
                .getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (entrada == null) {
                throw new IllegalStateException(
                        "No se encontro el archivo " + ARCHIVO_CONFIGURACION);
            }
            propiedades.load(entrada);
        } catch (IOException e) {
            throw new IllegalStateException("Error leyendo la configuracion de BD", e);
        }
        // Las variables de entorno tienen prioridad sobre el archivo
        url = valorConfigurado("DB_URL", propiedades.getProperty("db.url"));
        usuario = valorConfigurado("DB_USUARIO", propiedades.getProperty("db.usuario"));
        clave = valorConfigurado("DB_CLAVE", propiedades.getProperty("db.clave"));
    }

    private ConexionBD() {
        // Clase utilitaria: no se instancia
    }

    /**
     * Abre una nueva conexion con la base de datos.
     *
     * @return conexion JDBC activa
     * @throws SQLException si no es posible conectarse
     */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    private static String valorConfigurado(String variableEntorno, String valorPorDefecto) {
        String valor = System.getenv(variableEntorno);
        return (valor != null && !valor.isBlank()) ? valor : valorPorDefecto;
    }
}
