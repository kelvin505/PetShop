package com.example.petshop.Agendamento;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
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
import com.example.petshop.databinding.ActivityAgendamentoDetailBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AgendamentoDetailActivity extends AppCompatActivity {

    private ActivityAgendamentoDetailBinding binding;
    private int idAgendamento;
    private List<Horario> slotList = new ArrayList<>();
    private Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Locale locale = new Locale("pt", "BR");
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration config = resources.getConfiguration();
        config.setLocale(locale);
        resources.updateConfiguration(config, resources.getDisplayMetrics());

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAgendamentoDetailBinding.inflate(getLayoutInflater());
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

        idAgendamento = getIntent().getIntExtra("id_agendamento", -1);
        if (idAgendamento != -1) {
            carregarDetalhes();
        }

        setupDateSelector();
        
        binding.btnUpdateAgendamento.setOnClickListener(v -> salvarAlteracoes());
        binding.btnCancelAgendamentoDetail.setOnClickListener(v -> confirmarCancelamento());
    }

    private void carregarDetalhes() {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT a.*, p.nome as nome_pet, h.horario as texto_horario FROM agendamentos a " +
                         "JOIN pets p ON a.id_pet = p.id_pet " +
                         "JOIN horarios_disponiveis h ON a.id_horario = h.id_horario " +
                         "WHERE a.id_agendamento = ?";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idAgendamento);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    binding.tvPetNameDetail.setText(rs.getString("nome_pet"));
                    binding.etDateDetail.setText(rs.getString("data_agendamento"));
                    binding.tvStatusDetail.setText("Status: " + rs.getString("status"));
                    
                    String servico = rs.getString("servico");
                    setSpinnerValue(binding.spServicesDetail, servico);
                    
                    if (rs.getString("status").equalsIgnoreCase("Cancelado")) {
                        binding.btnUpdateAgendamento.setVisibility(View.GONE);
                        binding.btnCancelAgendamentoDetail.setVisibility(View.GONE);
                    }

                    carregarHorariosDisponiveis(rs.getString("data_agendamento"), rs.getInt("id_horario"));
                }

                rs.close();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao carregar detalhes", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void setSpinnerValue(android.widget.Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        if (adapter != null) {
            int position = adapter.getPosition(value);
            if (position >= 0) spinner.setSelection(position);
        }
    }

    private void setupDateSelector() {
        binding.tilDateDetail.setEndIconOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, y, m, d) -> {
                String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m + 1, d);
                binding.etDateDetail.setText(selectedDate);
                carregarHorariosDisponiveis(selectedDate, -1);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });
    }

    private void carregarHorariosDisponiveis(String data, int currentSlotId) {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            // SQL que inclui o horário atual do usuário mesmo se estiver lotado
            String sql = "SELECT h.id_horario, h.horario, (h.vagas_limite - IFNULL(a.ocupados, 0)) as vagas_restantes " +
                         "FROM horarios_disponiveis h " +
                         "LEFT JOIN (SELECT id_horario, COUNT(*) as ocupados FROM tb_agendas " +
                         "WHERE data_aula = ? AND status_agenda != 'Cancelado' GROUP BY id_horario) a " +
                         "ON h.id_horario = a.id_horario " +
                         "WHERE (IFNULL(a.ocupados, 0) < h.vagas_limite) OR h.id_horario = ?";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setString(1, data);
                ps.setInt(2, currentSlotId);
                ResultSet rs = ps.executeQuery();

                slotList.clear();
                int selectedIndex = 0;
                int count = 0;
                while (rs.next()) {
                    Horario h = new Horario(rs.getInt("id_horario"), rs.getString("horario"), rs.getInt("vagas_restantes"));
                    slotList.add(h);
                    if (h.getId() == currentSlotId) selectedIndex = count;
                    count++;
                }

                ArrayAdapter<Horario> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, slotList);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spTimesDetail.setAdapter(adapter);
                binding.spTimesDetail.setSelection(selectedIndex);

                rs.close();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao carregar horários", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void salvarAlteracoes() {
        if (slotList.isEmpty()) return;
        
        int slotIndex = binding.spTimesDetail.getSelectedItemPosition();
        int idHorario = slotList.get(slotIndex).getId();
        String servicoStr = binding.spServicesDetail.getSelectedItem().toString(); // Busca o ID do serviço se necessário, aqui salvando como string por simplificação
        String data = binding.etDateDetail.getText().toString();

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            // No modelo Salão, o serviço é um ID. Para manter compatibilidade, precisaríamos do id_servico.
            // Para esta migração, assumiremos que o Spinner de serviços agora reflete o id_servico.
            String sql = "UPDATE tb_agendas SET id_horario = ?, data_aula = ? WHERE id_agenda = ?";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idHorario);
                ps.setString(2, data);
                ps.setInt(3, idAgendamento);

                if (ps.executeUpdate() > 0) {
                    Toast.makeText(this, "Alterações salvas!", Toast.LENGTH_SHORT).show();
                    finish();
                }
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao salvar", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void confirmarCancelamento() {
        new AlertDialog.Builder(this)
                .setTitle("Cancelar Agendamento")
                .setMessage("Deseja realmente cancelar?")
                .setPositiveButton("Sim", (dialog, which) -> cancelarNoBanco())
                .setNegativeButton("Não", null)
                .show();
    }

    private void cancelarNoBanco() {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "UPDATE tb_agendas SET status_agenda = 'Cancelado' WHERE id_agenda = ?";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idAgendamento);
                if (ps.executeUpdate() > 0) {
                    Toast.makeText(this, "Cancelado com sucesso!", Toast.LENGTH_SHORT).show();
                    finish();
                }
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao cancelar", Toast.LENGTH_SHORT).show();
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