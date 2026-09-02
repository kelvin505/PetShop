package com.example.petshop.Admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.petshop.ConexaoMySQL;
import com.example.petshop.databinding.ActivityManageUsersBinding;
import com.example.petshop.databinding.ItemUserBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ManageUsersActivity extends AppCompatActivity {

    private ActivityManageUsersBinding binding;
    private List<User> userList = new ArrayList<>();
    private UserAdapter adapter;
    private User selectedUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityManageUsersBinding.inflate(getLayoutInflater());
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

        adapter = new UserAdapter(userList);
        binding.rvUsers.setAdapter(adapter);

        carregarUsuarios();

        binding.btnCancelEdit.setOnClickListener(v -> binding.cardEditUser.setVisibility(View.GONE));
        binding.btnSaveUserLevel.setOnClickListener(v -> salvarNivelUsuario());
    }

    private void carregarUsuarios() {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT * FROM tb_clientes ORDER BY nome_cliente ASC";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
                userList.clear();
                while (rs.next()) {
                    userList.add(new User(
                            rs.getInt("id_cliente"),
                            rs.getString("nome_cliente"),
                            rs.getString("email_cliente"),
                            rs.getString("telefone"),
                            rs.getInt("nivel")
                    ));
                }
                adapter.notifyDataSetChanged();
                rs.close();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao carregar usuários", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void salvarNivelUsuario() {
        if (selectedUser == null) return;

        int novoNivel = binding.rbLevel2.isChecked() ? 2 : 1;

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "UPDATE tb_clientes SET nivel = ? WHERE id_cliente = ?";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, novoNivel);
                ps.setInt(2, selectedUser.getId());
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    Toast.makeText(this, "Nível atualizado!", Toast.LENGTH_SHORT).show();
                    binding.cardEditUser.setVisibility(View.GONE);
                    carregarUsuarios();
                }
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao salvar nível", Toast.LENGTH_SHORT).show();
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

    class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
        private List<User> list;

        public UserAdapter(List<User> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemUserBinding itemBinding = ItemUserBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            User user = list.get(position);
            holder.binding.tvUserName.setText(user.getNome());
            holder.binding.tvUserEmail.setText(user.getEmail());
            holder.binding.tvUserLevel.setText("Nível " + user.getNivel());

            holder.itemView.setOnClickListener(v -> {
                selectedUser = user;
                binding.tvEditUserName.setText(user.getNome());
                binding.tvEditUserInfo.setText(user.getEmail() + " | " + user.getTelefone());
                if (user.getNivel() == 2) binding.rbLevel2.setChecked(true);
                else binding.rbLevel1.setChecked(true);
                binding.cardEditUser.setVisibility(View.VISIBLE);
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ItemUserBinding binding;
            public ViewHolder(ItemUserBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}