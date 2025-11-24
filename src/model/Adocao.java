package model;

import java.time.LocalDate;

public class Adocao {

    private Integer id;
    private Animal animal;
    private Adotante adotante;
    private LocalDate dataAdocao;

    public Adocao() {
    }

    public Adocao(Integer id, Animal animal, Adotante adotante, LocalDate dataAdocao) {
        this.id = id;
        this.animal = animal;
        this.adotante = adotante;
        this.dataAdocao = dataAdocao;
    }

    public Adocao(Animal animal, Adotante adotante, LocalDate dataAdocao) {
        this(null, animal, adotante, dataAdocao);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public void setAnimal(Animal animal) {
        this.animal = animal;
    }

    public Adotante getAdotante() {
        return adotante;
    }

    public void setAdotante(Adotante adotante) {
        this.adotante = adotante;
    }

    public LocalDate getDataAdocao() {
        return dataAdocao;
    }

    public void setDataAdocao(LocalDate dataAdocao) {
        this.dataAdocao = dataAdocao;
    }

    // Sobrescrita de toString (exigência do PDF)
    @Override
    public String toString() {
        return "Adocao{" +
                "id=" + id +
                ", animal=" + (animal != null ? animal.getNome() : "null") +
                ", adotante=" + (adotante != null ? adotante.getNome() : "null") +
                ", dataAdocao=" + dataAdocao +
                '}';
    }
}
