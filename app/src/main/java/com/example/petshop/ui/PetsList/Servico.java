package com.example.petshop.ui.PetsList;

public class Servico {
    private int id;
    private String nome;
    private String descricao;
    private String horarioInicio;
    private String horarioFim;

    public Servico(int id, String nome, String descricao, String horarioInicio, String horarioFim) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.horarioInicio = horarioInicio;
        this.horarioFim = horarioFim;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String getHorarioInicio() { return horarioInicio; }
    public String getHorarioFim() { return horarioFim; }

    @Override
    public String toString() {
        return nome;
    }
}