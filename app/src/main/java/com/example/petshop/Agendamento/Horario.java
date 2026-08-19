package com.example.petshop.Agendamento;

import androidx.annotation.NonNull;

public class Horario {
    private int id; // ID único do horário no banco de dados
    private String hora; // Texto da hora (ex: 08:00)
    private int vagasRestantes; // Quantidade de pets que ainda podem agendar

    public Horario(int id, String hora, int vagasRestantes) {
        this.id = id;
        // Corta os segundos do banco (08:00:00 -> 08:00) para ficar mais bonito na tela
        this.hora = (hora != null && hora.length() >= 5) ? hora.substring(0, 5) : hora;
        this.vagasRestantes = vagasRestantes;
    }

    public int getId() { return id; }
    public String getHora() { return hora; }
    public int getVagasRestantes() { return vagasRestantes; }

    @NonNull
    @Override
    // Este método define o que o usuário vai ler a lista de seleção (Spinner)
    public String toString() {
        return hora + " (" + vagasRestantes + " vagas)";
    }
}