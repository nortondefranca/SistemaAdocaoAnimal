package service;

import exception.AnimalIndisponivelException;
import exception.LimiteAdocoesException;
import model.*;
import repository.AdocaoRepository;
import repository.AdotanteRepository;
import repository.AnimalRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AdocaoService {

    private final AdocaoRepository adocaoRepository;
    private final AnimalRepository animalRepository;
    private final AdotanteRepository adotanteRepository;

    private static final int LIMITE_ANIMAIS_POR_ADOTANTE = 3;

    public AdocaoService() {
        this.adocaoRepository = new AdocaoRepository();
        this.animalRepository = new AnimalRepository();
        this.adotanteRepository = new AdotanteRepository();
    }

    public void realizarAdocao(int idAdotante, int idAnimal, LocalDate dataAdocao)
            throws SQLException, LimiteAdocoesException, AnimalIndisponivelException {

        Adotante adotante = adotanteRepository.buscarPorId(idAdotante);
        if (adotante == null) {
            throw new IllegalArgumentException("Adotante não encontrado.");
        }

        Animal animal = animalRepository.buscarPorId(idAnimal);
        if (animal == null) {
            throw new IllegalArgumentException("Animal não encontrado.");
        }

        // Regra 1: limite de animais
        if (adotante.getQtdAnimaisAdotados() >= LIMITE_ANIMAIS_POR_ADOTANTE) {
            throw new LimiteAdocoesException(
                    "O adotante já possui o limite de " + LIMITE_ANIMAIS_POR_ADOTANTE + " animais.");
        }

        // Regra 2: animal deve estar disponível
        if (animal.getStatus() != StatusAnimal.DISPONIVEL) {
            throw new AnimalIndisponivelException("O animal não está disponível para adoção.");
        }

        // Se passou nas regras:
        Adocao adocao = new Adocao(animal, adotante, dataAdocao);

        // Atualizar estados em memória
        animal.setStatus(StatusAnimal.ADOTADO);
        adotante.incrementarQtdAnimais();

        // Persistir
        adocaoRepository.salvar(adocao);
        animalRepository.atualizar(animal);
        adotanteRepository.atualizar(adotante);
    }

    public List<Adocao> listarTodas() throws SQLException {
        return adocaoRepository.listarTodas();
    }

    public List<Adocao> listarPorAdotante(int idAdotante) throws SQLException {
        return adocaoRepository.listarPorAdotante(idAdotante);
    }

    public List<Adocao> listarPorPeriodo(LocalDate inicio, LocalDate fim) throws SQLException {
        return adocaoRepository.listarPorPeriodo(inicio, fim);
    }
}
