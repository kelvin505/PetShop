package com.example.petshop.ui.Dashboard;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.petshop.Agendamento.AgendamentoActivity;
import com.example.petshop.ConexaoMySQL;
import com.example.petshop.R;
import com.example.petshop.databinding.FragmentDashboardBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Recuperar nome do usuário
        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String nome = preferences.getString("nome_usuario", "Usuário");

        // Atualizar saudação
        String saudacao = "Olá, " + nome + "!";
        binding.tvWelcome.setText(saudacao);

        // Cliques nos Cards
        binding.cardSchedule.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AgendamentoActivity.class);
            startActivity(intent);
        });

        binding.cardMyPets.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.nav_pets);
        });

        carregarProximoAgendamento();
    }

    @Override
    public void onResume() {
        super.onResume();
        carregarProximoAgendamento();
    }

    private void carregarProximoAgendamento() {
        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        int idUsuario = preferences.getInt("id_usuario", -1);

        if (idUsuario == -1) return;

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT a.*, p.nome as nome_pet, h.horario as texto_horario FROM agendamentos a " +
                         "JOIN pets p ON a.id_pet = p.id_pet " +
                         "JOIN horarios_disponiveis h ON a.id_horario = h.id_horario " +
                         "WHERE p.id_usuario = ? AND a.data_agendamento >= CURDATE() AND a.status = 'Pendente' " +
                         "ORDER BY a.data_agendamento ASC, h.horario ASC LIMIT 1";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idUsuario);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    String textoHorario = rs.getString("texto_horario");
                    // Formata de 08:00:00 para 08:00
                    if (textoHorario != null && textoHorario.length() >= 5) {
                        textoHorario = textoHorario.substring(0, 5);
                    }

                    String info = rs.getString("servico") + " com " + rs.getString("nome_pet") + 
                                  " às " + textoHorario;
                    binding.tvNextAppointmentInfo.setText(info);
                } else {
                    binding.tvNextAppointmentInfo.setText(R.string.no_appointments);
                }

                rs.close();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                // Silenciosamente falha ou loga
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}