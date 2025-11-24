package repository;

import model.Adotante;
import util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdotanteRepository {

    // CREATE
    public void salvar(Adotante adotante) throws SQLException {
        String sql = "INSERT INTO adotante (nome, telefone, email, qtd_animais_adotados) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, adotante.getNome());
            ps.setString(2, adotante.getTelefone());
            ps.setString(3, adotante.getEmail());
            ps.setInt(4, adotante.getQtdAnimaisAdotados());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    adotante.setId(rs.getInt(1));
                }
            }
        }
    }

    // UPDATE
    public void atualizar(Adotante adotante) throws SQLException {
        String sql = "UPDATE adotante SET nome = ?, telefone = ?, email = ?, "
                   + "qtd_animais_adotados = ? WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, adotante.getNome());
            ps.setString(2, adotante.getTelefone());
            ps.setString(3, adotante.getEmail());
            ps.setInt(4, adotante.getQtdAnimaisAdotados());
            ps.setInt(5, adotante.getId());

            ps.executeUpdate();
        }
    }

    // DELETE
    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM adotante WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // READ - listar todos
    public List<Adotante> listarTodos() throws SQLException {
        List<Adotante> lista = new ArrayList<>();
        String sql = "SELECT * FROM adotante";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearAdotante(rs));
            }
        }

        return lista;
    }

    // READ - buscar por ID (sobrecarga 1)
    public Adotante buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM adotante WHERE id = ?";
        Adotante adotante = null;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    adotante = mapearAdotante(rs);
                }
            }
        }

        return adotante;
    }

    // READ - buscar por nome (sobrecarga 2)
    public List<Adotante> buscarPorNome(String nome) throws SQLException {
        List<Adotante> lista = new ArrayList<>();
        String sql = "SELECT * FROM adotante WHERE nome LIKE ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + nome + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAdotante(rs));
                }
            }
        }

        return lista;
    }

    private Adotante mapearAdotante(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nome = rs.getString("nome");
        String telefone = rs.getString("telefone");
        String email = rs.getString("email");
        int qtd = rs.getInt("qtd_animais_adotados");

        return new Adotante(id, nome, telefone, email, qtd);
    }
}
