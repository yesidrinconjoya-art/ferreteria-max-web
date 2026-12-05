package co.ferreteriamax.inventario.dao;

import co.ferreteriamax.inventario.modelo.Categoria;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato de acceso a datos para la entidad Categoria.
 *
 * @author Yesid Mauricio Rincon Joya
 */
public interface CategoriaDAO {

    /** Consulta todas las categorias disponibles. */
    List<Categoria> listarTodas() throws SQLException;

    /** Verifica si existe una categoria con el id indicado. */
    boolean existe(int idCategoria) throws SQLException;
}
