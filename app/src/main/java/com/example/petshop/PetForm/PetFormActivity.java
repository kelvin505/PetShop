package com.example.petshop.PetForm;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.petshop.ConexaoMySQL;
import com.example.petshop.databinding.ActivityPetFormBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PetFormActivity extends AppCompatActivity {

    private ActivityPetFormBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityPetFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnSavePet.setOnClickListener(v -> salvarPet());
    }

    private void salvarPet() {
        if (binding.etPetName.getText() == null || binding.etPetSpecies.getText() == null ||
            binding.etPetBreed.getText() == null || binding.etPetAge.getText() == null) return;

        String nome = binding.etPetName.getText().toString().trim();
        String especie = binding.etPetSpecies.getText().toString().trim();
        String raca = binding.etPetBreed.getText().toString().trim();
        String idadeStr = binding.etPetAge.getText().toString().trim();

        if (nome.isEmpty() || especie.isEmpty() || raca.isEmpty() || idadeStr.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        int idade = Integer.parseInt(idadeStr);
        SharedPreferences preferences = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        int idUsuario = preferences.getInt("id_usuario", -1);

        if (idUsuario == -1) {
            Toast.makeText(this, "Erro: Usuário não logado", Toast.LENGTH_SHORT).show();
            return;
        }

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "INSERT INTO pets (id_usuario, nome, especie, raca, idade) VALUES (?, ?, ?, ?, ?)";
            try {
                PreparedStatement preparedStatement = conexao.prepareStatement(sql);
                preparedStatement.setInt(1, idUsuario);
                preparedStatement.setString(2, nome);
                preparedStatement.setString(3, especie);
                preparedStatement.setString(4, raca);
                preparedStatement.setInt(5, idade);

                int rowsInserted = preparedStatement.executeUpdate();

                if (rowsInserted > 0) {
                    Toast.makeText(this, "Pet salvo com sucesso!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Erro ao salvar pet", Toast.LENGTH_SHORT).show();
                }

                preparedStatement.close();
                ConexaoMySQL.fecharConexao(conexao);

            } catch (SQLException e) {
                Toast.makeText(this, "Erro no banco de dados: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Erro ao conectar ao servidor", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}