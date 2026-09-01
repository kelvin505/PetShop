package com.example.petshop.Agendamento;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.petshop.ConexaoMySQL;
import com.example.petshop.R;
import com.example.petshop.databinding.ActivityAgendamentoBinding;
import com.example.petshop.ui.PetsList.Pet;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.DayViewDecorator;
import com.prolificinteractive.materialcalendarview.DayViewFacade;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class AgendamentoActivity extends AppCompatActivity {

    private ActivityAgendamentoBinding binding;
    private List<Pet> petList = new ArrayList<>();
    private List<String> petNames = new ArrayList<>();
    private List<Horario> slotList = new ArrayList<>();
    private HashSet<CalendarDay> diasDisponiveis = new HashSet<>();
    private HashSet<CalendarDay> diasIndisponiveis = new HashSet<>();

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
        binding = ActivityAgendamentoBinding.inflate(getLayoutInflater());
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

        // Inicializar data com hoje no formato YYYY-MM-DD
        Calendar calendar = Calendar.getInstance();
        String dataHoje = String.format(Locale.getDefault(), "%04d-%02d-%02d", 
                calendar.get(Calendar.YEAR), 
                calendar.get(Calendar.MONTH) + 1, 
                calendar.get(Calendar.DAY_OF_MONTH));
        binding.etDate.setText(dataHoje);

        binding.tilDate.setEndIconOnClickListener(v -> mostrarCalendarioColorido());

        carregarStatusCalendario();
        carregarPets();
        carregarHorariosDisponiveis(dataHoje);

        binding.btnConfirmSchedule.setOnClickListener(v -> confirmarAgendamento());
    }

    private void carregarStatusCalendario() {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                // Carregar Regras (Controle Calendário)
                String sql = "SELECT data, possui_atendimento FROM controle_calendario";
                PreparedStatement ps = conexao.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
                diasDisponiveis.clear();
                diasIndisponiveis.clear();
                while (rs.next()) {
                    java.sql.Date date = rs.getDate("data");
                    boolean possui = rs.getBoolean("possui_atendimento");
                    Calendar cal = Calendar.getInstance(); 
                    cal.setTime(date);
                    CalendarDay day = CalendarDay.from(cal);
                    if (possui) diasDisponiveis.add(day);
                    else diasIndisponiveis.add(day);
                }
                rs.close(); ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    private void mostrarCalendarioColorido() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_calendario, null);
        MaterialCalendarView calendarView = view.findViewById(R.id.calendarViewDialog);

        // Decorator dinâmico para pintar todos os dias baseando-se na semana + exceções
        calendarView.addDecorator(new DayViewDecorator() {
            @Override
            public boolean shouldDecorate(CalendarDay day) { return true; }

            @Override
            public void decorate(DayViewFacade view) {
                // Deixamos vazio aqui e usamos decorators específicos para cores para não sobrepor
            }
        });

        // Decorator para dias DISPONÍVEIS (Verde)
        calendarView.addDecorator(new DayViewDecorator() {
            @Override
            public boolean shouldDecorate(CalendarDay day) {
                return diasDisponiveis.contains(day);
            }
            @Override
            public void decorate(DayViewFacade view) {
                view.setBackgroundDrawable(ContextCompat.getDrawable(AgendamentoActivity.this, R.drawable.bg_circle_green));
            }
        });

        // Decorator para dias INDISPONÍVEIS (Vermelho)
        calendarView.addDecorator(new DayViewDecorator() {
            @Override
            public boolean shouldDecorate(CalendarDay day) {
                return diasIndisponiveis.contains(day);
            }
            @Override
            public void decorate(DayViewFacade view) {
                view.setBackgroundDrawable(ContextCompat.getDrawable(AgendamentoActivity.this, R.drawable.bg_circle_red));
            }
        });

        builder.setView(view);
        AlertDialog dialog = builder.create();

        calendarView.setOnDateChangedListener((widget, date, selected) -> {
            // Validar se o dia clicado é disponível (Verde)
            if (diasDisponiveis.contains(date)) {
                String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", 
                        date.getYear(), date.getMonth() + 1, date.getDay());
                binding.etDate.setText(selectedDate);
                carregarHorariosDisponiveis(selectedDate);
                dialog.dismiss();
            } else {
                // Se não estiver na lista de dias verdes, bloqueia o agendamento
                Toast.makeText(this, "O Pet Shop não funciona nesta data", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void carregarPets() {
        SharedPreferences preferences = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        int idUsuario = preferences.getInt("id_usuario", -1);

        if (idUsuario == -1) return;

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT * FROM pets WHERE id_usuario = ?";
            try {
                PreparedStatement preparedStatement = conexao.prepareStatement(sql);
                preparedStatement.setInt(1, idUsuario);
                ResultSet resultSet = preparedStatement.executeQuery();

                petNames.clear();
                petList.clear();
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
                    petNames.add(pet.getNome());
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, petNames);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spPets.setAdapter(adapter);

                resultSet.close();
                preparedStatement.close();
                ConexaoMySQL.fecharConexao(conexao);

            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao carregar pets: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void carregarHorariosDisponiveis(String data) {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT h.id_horario, h.horario, (h.vagas_limite - IFNULL(a.ocupados, 0)) as vagas_restantes " +
                         "FROM horarios_disponiveis h " +
                         "LEFT JOIN (SELECT id_horario, COUNT(*) as ocupados FROM agendamentos " +
                         "WHERE data_agendamento = ? AND status != 'Cancelado' GROUP BY id_horario) a " +
                         "ON h.id_horario = a.id_horario " +
                         "WHERE IFNULL(a.ocupados, 0) < h.vagas_limite";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setString(1, data);
                ResultSet rs = ps.executeQuery();

                slotList.clear();
                while (rs.next()) {
                    slotList.add(new Horario(
                            rs.getInt("id_horario"), 
                            rs.getString("horario"),
                            rs.getInt("vagas_restantes")
                    ));
                }

                ArrayAdapter<Horario> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, slotList);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spTimes.setAdapter(adapter);

                rs.close();
                ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao carregar horários: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void confirmarAgendamento() {
        if (petList.isEmpty()) {
            Toast.makeText(this, "Cadastre um pet primeiro", Toast.LENGTH_SHORT).show();
            return;
        }

        if (slotList.isEmpty()) {
            Toast.makeText(this, "Não há horários disponíveis para esta data", Toast.LENGTH_SHORT).show();
            return;
        }

        int petIndex = binding.spPets.getSelectedItemPosition();
        int idPet = petList.get(petIndex).getId();
        
        int slotIndex = binding.spTimes.getSelectedItemPosition();
        int idHorario = slotList.get(slotIndex).getId();
        
        String servico = binding.spServices.getSelectedItem().toString();
        String data = binding.etDate.getText().toString().trim();

        if (data.isEmpty()) {
            Toast.makeText(this, "Selecione ou digite uma data", Toast.LENGTH_SHORT).show();
            return;
        }

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "INSERT INTO agendamentos (id_pet, id_horario, servico, data_agendamento) VALUES (?, ?, ?, ?)";
            try {
                PreparedStatement preparedStatement = conexao.prepareStatement(sql);
                preparedStatement.setInt(1, idPet);
                preparedStatement.setInt(2, idHorario);
                preparedStatement.setString(3, servico);
                preparedStatement.setString(4, data);

                int rows = preparedStatement.executeUpdate();
                if (rows > 0) {
                    Toast.makeText(this, "Agendamento realizado!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                preparedStatement.close();
                ConexaoMySQL.fecharConexao(conexao);

            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao agendar: " + e.getMessage(), Toast.LENGTH_LONG).show();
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