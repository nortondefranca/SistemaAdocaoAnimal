package repository;

import model.Adocao;
import model.Adotante;
import model.Animal;
import model.StatusAnimal;
import model.TipoAnimal;
import model.Cachorro;
import model.Gato;
import util.ConnectionFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdocaoRepository {

    // CREATE
    public void salvar(Adocao adocao) throws SQLException {
        String sql = "INSERT INTO adocao (id_animal, id_adotante, data_adocao) VALUES (?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, adocao.getAnimal().getId());
            ps.setInt(2, adocao.getAdotante().getId());
            ps.setDate(3, Date.valueOf(adocao.getDataAdocao()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    adocao.setId(rs.getInt(1));
                }
            }
        }
    }

    // READ - listar todas
    public List<Adocao> listarTodas() throws SQLException {
        List<Adocao> lista = new ArrayList<>();

        String sql = "SELECT a.id AS adocao_id, a.data_adocao, " +
                     "an.id AS animal_id, an.nome AS animal_nome, an.idade, an.raca, an.tipo, an.status, an.vacinado, an.vermifugado, " +
                     "ad.id AS adotante_id, ad.nome AS adotante_nome, ad.telefone, ad.email, ad.qtd_animais_adotados " +
                     "FROM adocao a " +
                     "JOIN animal an ON a.id_animal = an.id " +
                     "JOIN adotante ad ON a.id_adotante = ad.id";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearAdocao(rs));
            }
        }

        return lista;
    }

    // Listar por adotante
    public List<Adocao> listarPorAdotante(int idAdotante) throws SQLException {
        List<Adocao> lista = new ArrayList<>();

        String sql = "SELECT a.id AS adocao_id, a.data_adocao, " +
                     "an.id AS animal_id, an.nome AS animal_nome, an.idade, an.raca, an.tipo, an.status, an.vacinado, an.vermifugado, " +
                     "ad.id AS adotante_id, ad.nome AS adotante_nome, ad.telefone, ad.email, ad.qtd_animais_adotados " +
                     "FROM adocao a " +
                     "JOIN animal an ON a.id_animal = an.id " +
                     "JOIN adotante ad ON a.id_adotante = ad.id " +
                     "WHERE ad.id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idAdotante);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAdocao(rs));
                }
            }
        }

        return lista;
    }

    // Listar por período de datas (inclusive)
    public List<Adocao> listarPorPeriodo(LocalDate inicio, LocalDate fim) throws SQLException {
        List<Adocao> lista = new ArrayList<>();

        String sql = "SELECT a.id AS adocao_id, a.data_adocao, " +
                     "an.id AS animal_id, an.nome AS animal_nome, an.idade, an.raca, an.tipo, an.status, an.vacinado, an.vermifugado, " +
                     "ad.id AS adotante_id, ad.nome AS adotante_nome, ad.telefone, ad.email, ad.qtd_animais_adotados " +
                     "FROM adocao a " +
                     "JOIN animal an ON a.id_animal = an.id " +
                     "JOIN adotante ad ON a.id_adotante = ad.id " +
                     "WHERE a.data_adocao BETWEEN ? AND ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(inicio));
            ps.setDate(2, Date.valueOf(fim));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAdocao(rs));
                }
            }
        }

        return lista;
    }

    private Adocao mapearAdocao(ResultSet rs) throws SQLException {
        int adocaoId = rs.getInt("adocao_id");
        LocalDate dataAdocao = rs.getDate("data_adocao").toLocalDate();

        // Animal
        int animalId = rs.getInt("animal_id");
        String animalNome = rs.getString("animal_nome");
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
            animal = new Cachorro(animalId, animalNome, idade, raca, status, vacinado, vermifugado);
        } else {
            animal = new Gato(animalId, animalNome, idade, raca, status, vacinado, vermifugado);
        }

        // Adotante
        int adotanteId = rs.getInt("adotante_id");
        String adotanteNome = rs.getString("adotante_nome");
        String telefone = rs.getString("telefone");
        String email = rs.getString("email");
        int qtd = rs.getInt("qtd_animais_adotados");

        Adotante adotante = new Adotante(adotanteId, adotanteNome, telefone, email, qtd);

        return new Adocao(adocaoId, animal, adotante, dataAdocao);
    }
}
