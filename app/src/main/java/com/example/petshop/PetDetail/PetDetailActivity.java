package com.example.petshop.PetDetail;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.petshop.ConexaoMySQL;
import com.example.petshop.R;
import com.example.petshop.databinding.ActivityPetDetailBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PetDetailActivity extends AppCompatActivity {

    private ActivityPetDetailBinding binding;
    private int idPet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityPetDetailBinding.inflate(getLayoutInflater());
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

        idPet = getIntent().getIntExtra("id_pet", -1);
        if (idPet != -1) {
            carregarDetalhesPet();
        }

        binding.btnDeletePet.setOnClickListener(v -> confirmarExclusao());
    }

    private void carregarDetalhesPet() {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT * FROM pets WHERE id_pet = ?";
            try {
                PreparedStatement preparedStatement = conexao.prepareStatement(sql);
                preparedStatement.setInt(1, idPet);
                ResultSet resultSet = preparedStatement.executeQuery();

                if (resultSet.next()) {
                    binding.tvPetNameDetail.setText(resultSet.getString("nome"));
                    binding.tvPetSpeciesDetail.setText(resultSet.getString("especie"));
                    binding.tvPetBreedDetail.setText(resultSet.getString("raca"));
                    binding.tvPetAgeDetail.setText(resultSet.getInt("idade") + " anos");
                }

                resultSet.close();
                preparedStatement.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao carregar detalhes: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton("Sim", (dialog, which) -> excluirPet())
                .setNegativeButton("Não", null)
                .show();
    }

    private void excluirPet() {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "DELETE FROM pets WHERE id_pet = ?";
            try {
                PreparedStatement preparedStatement = conexao.prepareStatement(sql);
                preparedStatement.setInt(1, idPet);
                int rows = preparedStatement.executeUpdate();

                if (rows > 0) {
                    Toast.makeText(this, R.string.delete_success, Toast.LENGTH_SHORT).show();
                    finish();
                }

                preparedStatement.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao excluir pet: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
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