package com.example.petshop.Cadastro;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.petshop.ConexaoMySQL;
import com.example.petshop.databinding.ActivityCadastroBinding;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Cadastro extends AppCompatActivity {

    private ActivityCadastroBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityCadastroBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnRegister.setOnClickListener(v -> cadastrarUsuario());

        binding.tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void cadastrarUsuario() {
        if (binding.etNome.getText() == null || binding.etEmailRegister.getText() == null ||
            binding.etPhone.getText() == null || binding.etPasswordRegister.getText() == null) return;

        String nome = binding.etNome.getText().toString().trim();
        String email = binding.etEmailRegister.getText().toString().trim();
        String telefone = binding.etPhone.getText().toString().trim();
        String senha = binding.etPasswordRegister.getText().toString().trim();

        if (nome.isEmpty() || email.isEmpty() || telefone.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "INSERT INTO tb_clientes (nome_cliente, email_cliente, senha, telefone) VALUES (?, ?, ?, ?)";
            try {
                // Criptografar a senha com BCrypt
                String senhaCriptografada = BCrypt.hashpw(senha, BCrypt.gensalt());

                PreparedStatement preparedStatement = conexao.prepareStatement(sql);
                preparedStatement.setString(1, nome);
                preparedStatement.setString(2, email);
                preparedStatement.setString(3, senhaCriptografada);
                preparedStatement.setString(4, telefone);

                int rowsInserted = preparedStatement.executeUpdate();

                if (rowsInserted > 0) {
                    Toast.makeText(this, "Usuário cadastrado com sucesso!", Toast.LENGTH_SHORT).show();
                    finish(); // Volta para a tela de login
                } else {
                    Toast.makeText(this, "Erro ao realizar cadastro", Toast.LENGTH_SHORT).show();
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
}