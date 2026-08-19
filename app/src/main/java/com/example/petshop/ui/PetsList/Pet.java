package com.example.petshop.ui.PetsList;

public class Pet {
    private int id;
    private int idUsuario;
    private String nome;
    private String especie;
    private String raca;
    private int idade;

    public Pet(int id, int idUsuario, String nome, String especie, String raca, int idade) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.idade = idade;
    }

    public int getId() { return id; }
    public int getIdUsuario() { return idUsuario; }
    public String getNome() { return nome; }
    public String getEspecie() { return especie; }
    public String getRaca() { return raca; }
    public int getIdade() { return idade; }
}