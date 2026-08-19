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
import com.example.petshop.PetDetail.PetDetailActivity;
import com.example.petshop.PetForm.PetFormActivity;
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
    private List<Pet> petList = new ArrayList<>();
    private PetAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPetsListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new PetAdapter(petList);
        binding.rvPets.setAdapter(adapter);

        binding.fabAddPet.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), PetFormActivity.class);
            startActivity(intent);
        });

        carregarPets();
    }

    @Override
    public void onResume() {
        super.onResume();
        carregarPets();
    }

    private void carregarPets() {
        petList.clear();
        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        int idUsuario = preferences.getInt("id_usuario", -1);

        if (idUsuario == -1) return;

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT * FROM pets WHERE id_usuario = ?";
            try {
                PreparedStatement preparedStatement = conexao.prepareStatement(sql);
                preparedStatement.setInt(1, idUsuario);
                ResultSet resultSet = preparedStatement.executeQuery();

                while (resultSet.next()) {
                    Pet pet = new Pet(
                            resultSet.getInt("id_pet"),
                            resultSet.getInt("id_usuario"),
                            resultSet.getString("nome"),
                            resultSet.getString("especie"),
                            resultSet.getString("raca"),
                            resultSet.getInt("idade")
                    );
                    petList.add(pet);
                }

                adapter.notifyDataSetChanged();

                if (petList.isEmpty()) {
                    binding.tvNoPets.setVisibility(View.VISIBLE);
                } else {
                    binding.tvNoPets.setVisibility(View.GONE);
                }

                resultSet.close();
                preparedStatement.close();
                ConexaoMySQL.fecharConexao(conexao);

            } catch (SQLException e) {
                Toast.makeText(requireContext(), "Erro ao carregar pets: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // Adapter Interno
    class PetAdapter extends RecyclerView.Adapter<PetAdapter.PetViewHolder> {

        private List<Pet> pets;

        public PetAdapter(List<Pet> pets) {
            this.pets = pets;
        }

        @NonNull
        @Override
        public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemPetBinding itemBinding = ItemPetBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new PetViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
            Pet pet = pets.get(position);
            holder.binding.tvPetName.setText(pet.getNome());
            holder.binding.tvPetInfo.setText(pet.getEspecie() + " - " + pet.getRaca());

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), PetDetailActivity.class);
                intent.putExtra("id_pet", pet.getId());
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return pets.size();
        }

        class PetViewHolder extends RecyclerView.ViewHolder {
            ItemPetBinding binding;

            public PetViewHolder(ItemPetBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}