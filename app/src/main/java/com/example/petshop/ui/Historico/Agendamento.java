package com.example.petshop.ui.Historico;

public class Agendamento {
    private int idAgendamento;
    private String nomePet;
    private String servico;
    private String data;
    private String horario;
    private String status;

    public Agendamento(int idAgendamento, String nomePet, String servico, String data, String horario, String status) {
        this.idAgendamento = idAgendamento;
        this.nomePet = nomePet;
        this.servico = servico;
        this.data = data;
        // Formata de 08:00:00 para 08:00
        this.horario = (horario != null && horario.length() >= 5) ? horario.substring(0, 5) : horario;
        this.status = status;
    }

    public int getIdAgendamento() { return idAgendamento; }
    public String getNomePet() { return nomePet; }
    public String getServico() { return servico; }
    public String getData() { return data; }
    public String getHorario() { return horario; }
    public String getStatus() { return status; }
}