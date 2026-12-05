package co.ferreteriamax.inventario.dao.impl;

import co.ferreteriamax.inventario.config.ConexionBD;
import co.ferreteriamax.inventario.dao.CategoriaDAO;
import co.ferreteriamax.inventario.modelo.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC del acceso a datos de categorias.
 *
 * @author Yesid Mauricio Rincon Joya
 */
public class CategoriaDAOImpl implements CategoriaDAO {

    private static final String SQL_LISTAR_TODAS =
            "SELECT id_categoria, nombre, descripcion FROM categoria ORDER BY id_categoria";

    private static final String SQL_EXISTE =
            "SELECT 1 FROM categoria WHERE id_categoria = ?";

    @Override
    public List<Categoria> listarTodas() throws SQLException {
        List<Categoria> categorias = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_TODAS);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                categorias.add(new Categoria(
                        resultado.getInt("id_categoria"),
                        resultado.getString("nombre"),
                        resultado.getString("descripcion")));
            }
        }
        return categorias;
    }

    @Override
    public boolean existe(int idCategoria) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_EXISTE)) {
            sentencia.setInt(1, idCategoria);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }
}
