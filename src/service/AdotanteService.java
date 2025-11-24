package service;

import model.Adotante;
import repository.AdotanteRepository;

import java.sql.SQLException;
import java.util.List;

public class AdotanteService {

    private final AdotanteRepository adotanteRepository;

    public AdotanteService() {
        this.adotanteRepository = new AdotanteRepository();
    }

    public void cadastrarAdotante(Adotante adotante) throws SQLException {
        adotanteRepository.salvar(adotante);
    }

    public void atualizarAdotante(Adotante adotante) throws SQLException {
        adotanteRepository.atualizar(adotante);
    }

    public void removerAdotante(int id) throws SQLException {
        adotanteRepository.deletar(id);
    }

    public List<Adotante> listarAdotantes() throws SQLException {
        return adotanteRepository.listarTodos();
    }

    public Adotante buscarPorId(int id) throws SQLException {
        return adotanteRepository.buscarPorId(id);
    }

    public List<Adotante> buscarPorNome(String nome) throws SQLException {
        return adotanteRepository.buscarPorNome(nome);
    }
}
