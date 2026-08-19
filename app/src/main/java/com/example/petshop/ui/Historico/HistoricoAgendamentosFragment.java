package com.example.petshop.ui.Historico;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.petshop.Agendamento.AgendamentoDetailActivity;
import com.example.petshop.ConexaoMySQL;
import com.example.petshop.R;
import com.example.petshop.databinding.FragmentHistoricoAgendamentosBinding;
import com.example.petshop.databinding.ItemAgendamentoBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HistoricoAgendamentosFragment extends Fragment {

    private FragmentHistoricoAgendamentosBinding binding;
    private List<Agendamento> agendamentos = new ArrayList<>();
    private AgendamentoAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoricoAgendamentosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new AgendamentoAdapter(agendamentos);
        binding.rvHistory.setAdapter(adapter);

        carregarHistorico();
    }

    private void carregarHistorico() {
        agendamentos.clear();
        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        int idUsuario = preferences.getInt("id_usuario", -1);

        if (idUsuario == -1) return;

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            // SQL com JOIN para buscar o nome do pet e o texto do horário
            String sql = "SELECT a.*, p.nome as nome_pet, h.horario as texto_horario FROM agendamentos a " +
                         "JOIN pets p ON a.id_pet = p.id_pet " +
                         "JOIN horarios_disponiveis h ON a.id_horario = h.id_horario " +
                         "WHERE p.id_usuario = ? " +
                         "ORDER BY a.data_agendamento DESC, h.horario DESC";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idUsuario);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    agendamentos.add(new Agendamento(
                            rs.getInt("id_agendamento"),
                            rs.getString("nome_pet"),
                            rs.getString("servico"),
                            rs.getString("data_agendamento"),
                            rs.getString("texto_horario"),
                            rs.getString("status")
                    ));
                }

                adapter.notifyDataSetChanged();
                binding.tvNoHistory.setVisibility(agendamentos.isEmpty() ? View.VISIBLE : View.GONE);

                rs.close();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(requireContext(), "Erro ao carregar histórico: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    class AgendamentoAdapter extends RecyclerView.Adapter<AgendamentoAdapter.ViewHolder> {
        private List<Agendamento> list;

        public AgendamentoAdapter(List<Agendamento> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemAgendamentoBinding itemBinding = ItemAgendamentoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Agendamento item = list.get(position);
            holder.binding.tvHistoryPetName.setText(item.getNomePet());
            holder.binding.tvHistoryService.setText(item.getServico());
            holder.binding.tvHistoryDateTime.setText(item.getData() + " às " + item.getHorario());
            holder.binding.tvHistoryStatus.setText(item.getStatus());

            // Lógica de Cores Dinâmicas para o Status
            int color;
            switch (item.getStatus().toLowerCase()) {
                case "concluído":
                case "concluido":
                    color = Color.parseColor("#4CAF50"); // Verde
                    break;
                case "cancelado":
                    color = Color.parseColor("#F44336"); // Vermelho
                    break;
                default: // Pendente
                    color = Color.parseColor("#FF9800"); // Laranja
                    break;
            }
            holder.binding.tvHistoryStatus.setBackgroundTintList(ColorStateList.valueOf(color));

            // Navegar para os detalhes/edição do agendamento
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), AgendamentoDetailActivity.class);
                intent.putExtra("id_agendamento", item.getIdAgendamento());
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ItemAgendamentoBinding binding;
            public ViewHolder(ItemAgendamentoBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}