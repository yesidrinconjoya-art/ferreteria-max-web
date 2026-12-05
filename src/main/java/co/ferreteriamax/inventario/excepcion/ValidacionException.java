package co.ferreteriamax.inventario.excepcion;

/**
 * Excepcion lanzada cuando los datos de un producto no cumplen
 * las reglas de negocio del modulo de inventario.
 *
 * @author Yesid Mauricio Rincon Joya
 */
public class ValidacionException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
