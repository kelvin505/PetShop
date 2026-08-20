package com.example.petshop.Admin;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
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
import com.example.petshop.databinding.ActivityAdminBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Locale;

public class AdminActivity extends AppCompatActivity {

    private ActivityAdminBinding binding;
    private Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Forçar idioma Português (Brasil) para o calendário
        Locale locale = new Locale("pt", "BR");
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration config = resources.getConfiguration();
        config.setLocale(locale);
        resources.updateConfiguration(config, resources.getDisplayMetrics());

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAdminBinding.inflate(getLayoutInflater());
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

        // Configurar seletor de data
        binding.tilAdminDate.setEndIconOnClickListener(v -> showDatePicker());
        binding.etAdminDate.setOnClickListener(v -> showDatePicker());

        binding.btnSaveCalendar.setOnClickListener(v -> saveCalendarRule());
        binding.btnSaveTimeSlot.setOnClickListener(v -> saveTimeSlot());
        binding.btnManageUsers.setOnClickListener(v -> {
             Intent intent = new Intent(this, ManageUsersActivity.class);
             startActivity(intent);
        });
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            binding.etAdminDate.setText(selectedDate);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveCalendarRule() {
        String data = binding.etAdminDate.getText().toString();
        boolean possuiAtendimento = binding.switchHasAtendimento.isChecked();

        if (data.isEmpty()) {
            Toast.makeText(this, "Selecione uma data", Toast.LENGTH_SHORT).show();
            return;
        }

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "INSERT INTO controle_calendario (data, possui_atendimento) VALUES (?, ?) " +
                         "ON DUPLICATE KEY UPDATE possui_atendimento = VALUES(possui_atendimento)";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setString(1, data);
                ps.setBoolean(2, possuiAtendimento);
                ps.executeUpdate();
                Toast.makeText(this, "Regra salva para " + data, Toast.LENGTH_SHORT).show();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao salvar regra", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveTimeSlot() {
        String horario = binding.etAdminTime.getText().toString();
        String vagasStr = binding.etAdminVagas.getText().toString();

        if (horario.isEmpty() || vagasStr.isEmpty()) {
            Toast.makeText(this, "Preencha horário e vagas", Toast.LENGTH_SHORT).show();
            return;
        }

        // Garantir formato HH:mm:ss para o MySQL
        if (horario.length() == 5) horario += ":00";

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "INSERT INTO horarios_disponiveis (horario, vagas_limite) VALUES (?, ?) " +
                         "ON DUPLICATE KEY UPDATE vagas_limite = VALUES(vagas_limite)";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setString(1, horario);
                ps.setInt(2, Integer.parseInt(vagasStr));
                ps.executeUpdate();
                Toast.makeText(this, "Horário e vagas salvos!", Toast.LENGTH_SHORT).show();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao salvar horário", Toast.LENGTH_SHORT).show();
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