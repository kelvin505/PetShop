package com.example.petshop.ui.PetsList;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.petshop.ConexaoMySQL;
import com.example.petshop.R;
import com.example.petshop.databinding.FragmentPetsListBinding;
import com.example.petshop.databinding.ItemPetBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PetsListFragment extends Fragment {

    private FragmentPetsListBinding binding;
    private List<Servico> serviceList = new ArrayList<>();
    private ServicoAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPetsListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new ServicoAdapter(serviceList);
        binding.rvPets.setAdapter(adapter);

        // Ocultar botão de adicionar (Serviços são fixos pelo salão no dump SQL)
        binding.fabAddPet.setVisibility(View.GONE);

        carregarServicos();
    }

    @Override
    public void onResume() {
        super.onResume();
        carregarServicos();
    }

    private void carregarServicos() {
        serviceList.clear();
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT * FROM tb_servicos ORDER BY nome_servico ASC";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    serviceList.add(new Servico(
                            rs.getInt("id_servico"),
                            rs.getString("nome_servico"),
                            rs.getString("descricao"),
                            rs.getString("horario_inicio"),
                            rs.getString("horario_fim")
                    ));
                }

                adapter.notifyDataSetChanged();
                binding.tvNoPets.setVisibility(serviceList.isEmpty() ? View.VISIBLE : View.GONE);

                rs.close(); ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(requireContext(), "Erro ao carregar serviços", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    class ServicoAdapter extends RecyclerView.Adapter<ServicoAdapter.ViewHolder> {
        private List<Servico> list;
        public ServicoAdapter(List<Servico> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemPetBinding itemBinding = ItemPetBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Servico s = list.get(position);
            holder.binding.tvPetName.setText(s.getNome());
            holder.binding.tvPetInfo.setText(s.getDescricao());
            // Ícone já configurado no XML como tesoura
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            ItemPetBinding binding;
            public ViewHolder(ItemPetBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}