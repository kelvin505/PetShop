package com.example.petshop.Admin;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;
import androidx.recyclerview.widget.RecyclerView;

import com.example.petshop.ConexaoMySQL;
import com.example.petshop.R;
import com.example.petshop.databinding.ActivityAdminBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AdminActivity extends AppCompatActivity {

    private ActivityAdminBinding binding;
    private String selectedDateStr;
    private Calendar calendar = Calendar.getInstance();
    private List<ActiveTime> activeTimes = new ArrayList<>();
    private ActiveTimeAdapter adapter;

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

        // Configurar Lista de Horários Ativos
        adapter = new ActiveTimeAdapter(activeTimes);
        binding.rvTimeLinks.setAdapter(adapter);

        // Seletores de Data
        binding.tilAdminDate.setEndIconOnClickListener(v -> showDatePicker());
        binding.etAdminDate.setOnClickListener(v -> showDatePicker());

        binding.btnSaveCalendar.setOnClickListener(v -> saveSchedule());
        binding.btnManageUsers.setOnClickListener(v -> {
             Intent intent = new Intent(this, ManageUsersActivity.class);
             startActivity(intent);
        });
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDateStr = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            binding.etAdminDate.setText(selectedDateStr);
            
            // Carregar status e horários configurados para esta data
            carregarDadosData(selectedDateStr);
            
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void carregarDadosData(String data) {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                // 1. Status do Dia (Verde/Vermelho)
                String sqlStatus = "SELECT possui_atendimento FROM controle_calendario WHERE data = ?";
                PreparedStatement psStatus = conexao.prepareStatement(sqlStatus);
                psStatus.setString(1, data);
                ResultSet rsStatus = psStatus.executeQuery();
                if (rsStatus.next()) {
                    binding.switchHasAtendimento.setChecked(rsStatus.getBoolean("possui_atendimento"));
                } else {
                    binding.switchHasAtendimento.setChecked(true); // Padrão
                }
                rsStatus.close(); psStatus.close();

                // 2. Horários Ativos para esta Data
                String sqlTimes = "SELECT th.id_horario_dia, h.horario, h.vagas_limite FROM tb_horarios_por_dia th " +
                                 "JOIN horarios_disponiveis h ON th.id_horario = h.id_horario " +
                                 "WHERE th.data = ? ORDER BY h.horario ASC";
                PreparedStatement psTimes = conexao.prepareStatement(sqlTimes);
                psTimes.setString(1, data);
                ResultSet rsTimes = psTimes.executeQuery();
                
                activeTimes.clear();
                while (rsTimes.next()) {
                    activeTimes.add(new ActiveTime(
                        rsTimes.getInt("id_horario_dia"),
                        rsTimes.getString("horario"),
                        rsTimes.getInt("vagas_limite")
                    ));
                }
                adapter.notifyDataSetChanged();
                rsTimes.close(); psTimes.close();
                
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) { 
                Toast.makeText(this, "Erro ao carregar dados: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void saveSchedule() {
        if (selectedDateStr == null || selectedDateStr.isEmpty()) {
            Toast.makeText(this, "Selecione uma data no calendário", Toast.LENGTH_SHORT).show();
            return;
        }

        String time = binding.etAdminTime.getText().toString().trim();
        String vacancies = binding.etAdminVagas.getText().toString().trim();

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                conexao.setAutoCommit(false);

                // 1. Salvar/Atualizar status do dia
                String sqlDay = "INSERT INTO controle_calendario (data, possui_atendimento) VALUES (?, ?) " +
                                "ON DUPLICATE KEY UPDATE possui_atendimento = VALUES(possui_atendimento)";
                PreparedStatement psDay = conexao.prepareStatement(sqlDay);
                psDay.setString(1, selectedDateStr);
                psDay.setBoolean(2, binding.switchHasAtendimento.isChecked());
                psDay.executeUpdate();
                psDay.close();

                // 2. Se informou horário, salvar e vincular ao dia
                if (!time.isEmpty() && !vacancies.isEmpty()) {
                    if (time.length() == 5) time += ":00";

                    // Inserir ou atualizar limite do horário modelo
                    String sqlH = "INSERT INTO horarios_disponiveis (horario, vagas_limite) VALUES (?, ?) " +
                                 "ON DUPLICATE KEY UPDATE vagas_limite = VALUES(vagas_limite)";
                    PreparedStatement psH = conexao.prepareStatement(sqlH, PreparedStatement.RETURN_GENERATED_KEYS);
                    psH.setString(1, time);
                    psH.setInt(2, Integer.parseInt(vacancies));
                    psH.executeUpdate();
                    
                    int idH = -1;
                    ResultSet rsH = psH.getGeneratedKeys();
                    if (rsH.next()) {
                        idH = rsH.getInt(1);
                    } else {
                        // Se não gerou chave (já existia), buscar o ID existente
                        PreparedStatement psFind = conexao.prepareStatement("SELECT id_horario FROM horarios_disponiveis WHERE horario = ?");
                        psFind.setString(1, time);
                        ResultSet rsF = psFind.executeQuery();
                        if (rsF.next()) idH = rsF.getInt(1);
                        rsF.close(); psFind.close();
                    }
                    rsH.close(); psH.close();

                    // Criar o vínculo na tabela tb_horarios_por_dia
                    if (idH != -1) {
                        String sqlLink = "INSERT IGNORE INTO tb_horarios_por_dia (data, id_horario) VALUES (?, ?)";
                        PreparedStatement psL = conexao.prepareStatement(sqlLink);
                        psL.setString(1, selectedDateStr);
                        psL.setInt(2, idH);
                        psL.executeUpdate();
                        psL.close();
                    }
                    
                    // Limpar campos de horário para nova inserção
                    binding.etAdminTime.setText("");
                    binding.etAdminVagas.setText("");
                }

                conexao.commit();
                Toast.makeText(this, "Configuração salva com sucesso!", Toast.LENGTH_SHORT).show();
                
                // Recarregar lista
                carregarDadosData(selectedDateStr);
                
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                try { conexao.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
                Toast.makeText(this, "Erro ao salvar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deleteTimeFromDay(int idHorarioDia) {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                String sql = "DELETE FROM tb_horarios_por_dia WHERE id_horario_dia = ?";
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idHorarioDia);
                if (ps.executeUpdate() > 0) {
                    Toast.makeText(this, "Horário removido deste dia!", Toast.LENGTH_SHORT).show();
                    carregarDadosData(selectedDateStr);
                }
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao excluir: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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

    // Modelo para a lista de horários ativos
    class ActiveTime {
        int idLink;
        String time;
        int vacancies;
        ActiveTime(int id, String t, int v) {
            this.idLink = id;
            this.time = t;
            this.vacancies = v;
        }
    }

    // Adapter para mostrar os horários do dia com botão de excluir
    class ActiveTimeAdapter extends RecyclerView.Adapter<ActiveTimeAdapter.ViewHolder> {
        private List<ActiveTime> list;
        ActiveTimeAdapter(List<ActiveTime> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_time_link_delete, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ActiveTime item = list.get(position);
            // Formatar horário para HH:mm
            String displayTime = item.time.length() > 5 ? item.time.substring(0, 5) : item.time;
            holder.tv.setText(displayTime + " (" + item.vacancies + " vagas)");
            
            holder.btnDel.setOnClickListener(v -> deleteTimeFromDay(item.idLink));
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tv;
            View btnDel;
            ViewHolder(View v) {
                super(v);
                tv = v.findViewById(R.id.tvTimeValue);
                btnDel = v.findViewById(R.id.ivDeleteTime);
            }
        }
    }
}