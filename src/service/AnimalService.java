package service;

import model.*;
import repository.AnimalRepository;

import java.sql.SQLException;
import java.util.List;

public class AnimalService {

    private final AnimalRepository animalRepository;

    public AnimalService() {
        this.animalRepository = new AnimalRepository();
    }

    public void cadastrarAnimal(Animal animal) throws SQLException {
        animalRepository.salvar(animal);
    }

    public void atualizarAnimal(Animal animal) throws SQLException {
        animalRepository.atualizar(animal);
    }

    public void removerAnimal(int id) throws SQLException {
        animalRepository.deletar(id);
    }

    public List<Animal> listarAnimais() throws SQLException {
        return animalRepository.listarTodos();
    }

    public Animal buscarPorId(int id) throws SQLException {
        return animalRepository.buscarPorId(id);
    }

    public List<Animal> buscarPorNome(String nome) throws SQLException {
        return animalRepository.buscarPorNome(nome);
    }
}
