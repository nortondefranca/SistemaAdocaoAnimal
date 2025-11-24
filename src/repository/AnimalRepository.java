package repository;

import model.*;
import util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnimalRepository {

    // CREATE
    public void salvar(Animal animal) throws SQLException {
        String sql = "INSERT INTO animal (nome, idade, raca, tipo, status, vacinado, vermifugado) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, animal.getNome());
            if (animal.getIdade() != null) {
                ps.setInt(2, animal.getIdade());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, animal.getRaca());
            ps.setString(4, animal.getTipo().name());
            ps.setString(5, animal.getStatus().name());
            ps.setBoolean(6, animal.isVacinado());
            ps.setBoolean(7, animal.isVermifugado());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    animal.setId(rs.getInt(1));
                }
            }
        }
    }

    // UPDATE
    public void atualizar(Animal animal) throws SQLException {
        String sql = "UPDATE animal SET nome = ?, idade = ?, raca = ?, tipo = ?, "
                   + "status = ?, vacinado = ?, vermifugado = ? WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, animal.getNome());
            if (animal.getIdade() != null) {
                ps.setInt(2, animal.getIdade());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, animal.getRaca());
            ps.setString(4, animal.getTipo().name());
            ps.setString(5, animal.getStatus().name());
            ps.setBoolean(6, animal.isVacinado());
            ps.setBoolean(7, animal.isVermifugado());
            ps.setInt(8, animal.getId());

            ps.executeUpdate();
        }
    }

    // DELETE
    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM animal WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // READ - listar todos
    public List<Animal> listarTodos() throws SQLException {
        List<Animal> lista = new ArrayList<>();
        String sql = "SELECT * FROM animal";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearAnimal(rs));
            }
        }

        return lista;
    }

    // READ - buscar por ID (sobrecarga 1)
    public Animal buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM animal WHERE id = ?";
        Animal animal = null;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    animal = mapearAnimal(rs);
                }
            }
        }

        return animal;
    }

    // READ - buscar por nome (sobrecarga 2)
    public List<Animal> buscarPorNome(String nome) throws SQLException {
        List<Animal> lista = new ArrayList<>();
        String sql = "SELECT * FROM animal WHERE nome LIKE ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + nome + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAnimal(rs));
                }
            }
        }

        return lista;
    }

    private Animal mapearAnimal(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nome = rs.getString("nome");
        Integer idade = rs.getInt("idade");
        if (rs.wasNull()) {
            idade = null;
        }
        String raca = rs.getString("raca");
        TipoAnimal tipo = TipoAnimal.valueOf(rs.getString("tipo"));
        StatusAnimal status = StatusAnimal.valueOf(rs.getString("status"));
        boolean vacinado = rs.getBoolean("vacinado");
        boolean vermifugado = rs.getBoolean("vermifugado");

        Animal animal;
        if (tipo == TipoAnimal.CACHORRO) {
            animal = new Cachorro(id, nome, idade, raca, status, vacinado, vermifugado);
        } else {
            animal = new Gato(id, nome, idade, raca, status, vacinado, vermifugado);
        }

        return animal;
    }
}
