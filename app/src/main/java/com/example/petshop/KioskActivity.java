package com.example.petshop;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.petshop.Admin.GenericModel;
import com.example.petshop.databinding.ActivityKioskBinding;
import com.example.petshop.databinding.ItemTotemServiceBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KioskActivity extends AppCompatActivity {

    private ActivityKioskBinding binding;
    private enum Step { START, SERVICE, TIME, PHONE }
    private Step currentStep = Step.START;
    
    private final List<GenericModel> times = new ArrayList<>();
    private final List<GenericModel> services = new ArrayList<>();
    private final List<Integer> unavailableTimeIds = new ArrayList<>();
    
    private int selectedTimeId = -1;
    private int selectedServiceId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKioskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        KioskHelper.enableKioskMode(getWindow());

        binding.btnStartTotem.setOnClickListener(v -> transitionTo(Step.SERVICE));
        binding.btnBackTotem.setOnClickListener(v -> handleBack());
        binding.btnConfirmPhone.setOnClickListener(v -> finalizeSchedule());

        // Aplicar máscara de telefone no Totem
        binding.etPhoneTotem.addTextChangedListener(new com.example.petshop.utils.PhoneMaskWatcher(binding.etPhoneTotem));

        new Thread(this::fetchAllServices).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        KioskHelper.enableKioskMode(getWindow());
    }

    private void handleBack() {
        if (currentStep == Step.SERVICE) transitionTo(Step.START);
        else if (currentStep == Step.TIME) transitionTo(Step.SERVICE);
        else if (currentStep == Step.PHONE) transitionTo(Step.TIME);
    }

    private void transitionTo(Step step) {
        currentStep = step;
        binding.stepStart.setVisibility(step == Step.START ? View.VISIBLE : View.GONE);
        binding.stepSelection.setVisibility((step == Step.SERVICE || step == Step.TIME) ? View.VISIBLE : View.GONE);
        binding.stepPhone.setVisibility(step == Step.PHONE ? View.VISIBLE : View.GONE);
        binding.btnBackTotem.setVisibility(step == Step.START ? View.GONE : View.VISIBLE);
        
        if (step == Step.SERVICE) {
            binding.tvSelectionTitle.setText("Selecione o Serviço");
            updateGrid(services, false);
        } else if (step == Step.TIME) {
            binding.tvSelectionTitle.setText("Selecione o Horário");
            fetchTimesForService(selectedServiceId);
        }
    }

    private void fetchAllServices() {
        services.clear();
        services.add(new GenericModel(1, "Barbearia"));
        services.add(new GenericModel(2, "Cabeleireiro"));
        services.add(new GenericModel(3, "Maquiagem"));
        services.add(new GenericModel(4, "Design de Sobrancelhas"));

        new Thread(() -> {
            Connection conn = ConexaoMySQL.conectar();
            if (conn != null) {
                try {
                    PreparedStatement ps = conn.prepareStatement("SELECT id_produto, nome_produto FROM produto WHERE situacao = 'A'");
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        int id = rs.getInt(1);
                        String nome = rs.getString(2);
                        boolean existe = false;
                        for (GenericModel m : services) {
                            if (m.getName().equalsIgnoreCase(nome)) { existe = true; break; }
                        }
                        if (!existe) services.add(new GenericModel(id, nome));
                    }
                    rs.close(); ps.close();
                    ConexaoMySQL.fecharConexao(conn);
                    
                    runOnUiThread(() -> {
                        if (currentStep == Step.SERVICE) updateGrid(services, false);
                    });
                } catch (SQLException e) { e.printStackTrace(); }
            }
        }).start();
    }

    private void fetchTimesForService(int serviceId) {
        new Thread(() -> {
            times.clear();
            // Horários mockados para o Totem
            times.add(new GenericModel(101, "09:00"));
            times.add(new GenericModel(102, "10:00"));
            times.add(new GenericModel(103, "11:00"));
            times.add(new GenericModel(104, "13:00"));
            times.add(new GenericModel(105, "14:00"));
            times.add(new GenericModel(106, "15:00"));
            times.add(new GenericModel(107, "16:00"));
            times.add(new GenericModel(108, "17:00"));

            // Simular alguns horários indisponíveis aleatoriamente (apenas para demonstração)
            if (unavailableTimeIds.isEmpty()) {
                unavailableTimeIds.add(102); // 10:00 ocupado
                unavailableTimeIds.add(105); // 14:00 ocupado
            }

            runOnUiThread(() -> {
                if (currentStep == Step.TIME) updateGrid(times, true);
            });
        }).start();
    }

    private void updateGrid(List<GenericModel> data, boolean isTime) {
        TotemAdapter adapter = new TotemAdapter(data, getLayoutInflater(), item -> {
            if (isTime) {
                if (unavailableTimeIds.contains(item.getId())) {
                    Toast.makeText(this, "Este horário já está ocupado!", Toast.LENGTH_SHORT).show();
                    return;
                }
                selectedTimeId = item.getId();
                // O usuário pediu que ao selecionar, se demonstre indisponível
                unavailableTimeIds.add(item.getId()); 
                updateGrid(times, true); // Atualiza a tela para mostrar o efeito
                
                // Aguarda um pouco para o usuário ver o efeito e vai para o telefone
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> transitionTo(Step.PHONE), 800);
            } else {
                selectedServiceId = item.getId();
                transitionTo(Step.TIME);
            }
        });
        binding.rvTotemSelection.setAdapter(adapter);
    }

    private void finalizeSchedule() {
        String name = binding.etNameTotem.getText().toString().trim();
        String email = binding.etEmailTotem.getText().toString().trim();
        String phone = binding.etPhoneTotem.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos para continuar", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validação de formato de e-mail
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Por favor, insira um e-mail válido", Toast.LENGTH_SHORT).show();
            binding.etEmailTotem.requestFocus();
            return;
        }

        new Thread(() -> {
            Connection conn = ConexaoMySQL.conectar();
            if (conn != null) {
                try {
                    conn.setAutoCommit(false);
                    int idUsuario = -1;
                    int idModelo = -1;

                    // 1. Verificar/Inserir Usuário
                    PreparedStatement psCheck = conn.prepareStatement("SELECT id_usuario FROM usuario WHERE email = ?");
                    psCheck.setString(1, email);
                    ResultSet rsCheck = psCheck.executeQuery();
                    if (rsCheck.next()) {
                        idUsuario = rsCheck.getInt(1);
                    } else {
                        String senhaPadrao = org.mindrot.jbcrypt.BCrypt.hashpw("senac123", org.mindrot.jbcrypt.BCrypt.gensalt());
                        PreparedStatement psIns = conn.prepareStatement("INSERT INTO usuario (email, nome_usuario, senha) VALUES (?, ?, ?)", java.sql.Statement.RETURN_GENERATED_KEYS);
                        psIns.setString(1, email);
                        psIns.setString(2, name);
                        psIns.setString(3, senhaPadrao);
                        psIns.executeUpdate();
                        ResultSet rsIns = psIns.getGeneratedKeys();
                        if (rsIns.next()) idUsuario = rsIns.getInt(1);
                        rsIns.close(); psIns.close();
                    }
                    rsCheck.close(); psCheck.close();

                    if (idUsuario != -1) {
                        // 2. Verificar/Inserir Modelo (Telefone)
                        PreparedStatement psCheckM = conn.prepareStatement("SELECT id_modelo FROM modelo WHERE id_usuario = ?");
                        psCheckM.setInt(1, idUsuario);
                        ResultSet rsCheckM = psCheckM.executeQuery();
                        if (rsCheckM.next()) {
                            idModelo = rsCheckM.getInt(1);
                        } else {
                            PreparedStatement psInsM = conn.prepareStatement("INSERT INTO modelo (id_usuario, telefone) VALUES (?, ?)", java.sql.Statement.RETURN_GENERATED_KEYS);
                            psInsM.setInt(1, idUsuario);
                            psInsM.setString(2, phone);
                            psInsM.executeUpdate();
                            ResultSet rsInsM = psInsM.getGeneratedKeys();
                            if (rsInsM.next()) idModelo = rsInsM.getInt(1);
                            rsInsM.close(); psInsM.close();
                        }
                        rsCheckM.close(); psCheckM.close();

                        // Salvar Usuário e Modelo primeiro para garantir que apareçam no banco
                        conn.commit();

                        // 3. Buscar Disponibilidade Real (Fallback se mock)
                        int idDispReal = -1;
                        PreparedStatement psDisp = conn.prepareStatement("SELECT id_disponibilidade FROM disponibilidade LIMIT 1");
                        ResultSet rsDisp = psDisp.executeQuery();
                        if (rsDisp.next()) idDispReal = rsDisp.getInt(1);
                        rsDisp.close(); psDisp.close();

                        if (idDispReal != -1 && idModelo != -1) {
                            String sqlAg = "INSERT INTO agendamento (data_hora_agendamento, situacao, id_disponibilidade, id_modelo, id_usuario) VALUES (NOW(), 'Pendente', ?, ?, ?)";
                            PreparedStatement psAg = conn.prepareStatement(sqlAg);
                            psAg.setInt(1, idDispReal);
                            psAg.setInt(2, idModelo);
                            psAg.setInt(3, idUsuario);
                            psAg.executeUpdate();
                            psAg.close();

                            conn.commit();
                            runOnUiThread(() -> {
                                Toast.makeText(this, "Obrigado, " + name + "! Agendamento confirmado.", Toast.LENGTH_LONG).show();
                                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                                    clearKioskFields();
                                    transitionTo(Step.START);
                                }, 3000);
                            });
                        } else {
                            // Se não houver disponibilidade cadastrada, o usuário/modelo já foram salvos acima!
                            runOnUiThread(() -> {
                                Toast.makeText(this, "Usuário '" + name + "' salvo! Mas adicione registros na tabela 'disponibilidade' do banco para registrar agendamentos.", Toast.LENGTH_LONG).show();
                                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                                    clearKioskFields();
                                    transitionTo(Step.START);
                                }, 3500);
                            });
                        }
                    }
                    ConexaoMySQL.fecharConexao(conn);
                } catch (java.sql.SQLException e) {
                    try { conn.rollback(); } catch (java.sql.SQLException ex) {}
                    runOnUiThread(() -> Toast.makeText(this, "Erro no banco: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            } else {
                runOnUiThread(() -> Toast.makeText(this, "Erro de conexão com o servidor", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void clearKioskFields() {
        selectedServiceId = -1;
        selectedTimeId = -1;
        binding.etNameTotem.setText("");
        binding.etEmailTotem.setText("");
        binding.etPhoneTotem.setText("");
    }

    interface OnTotemItemClickListener { 
        void onItemClick(GenericModel item); 
    }

    class TotemAdapter extends RecyclerView.Adapter<TotemAdapter.ViewHolder> {
        private final List<GenericModel> list;
        private final LayoutInflater inflater;
        private final OnTotemItemClickListener listener;

        TotemAdapter(List<GenericModel> list, LayoutInflater inflater, OnTotemItemClickListener listener) {
            this.list = list;
            this.inflater = inflater;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(ItemTotemServiceBinding.inflate(inflater, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            GenericModel item = list.get(position);
            holder.binding.tvTotemName.setText(item.getName());
            
            // Lógica de indisponibilidade visual
            boolean isUnavailable = unavailableTimeIds.contains(item.getId());
            holder.binding.tvIndisponivel.setVisibility(isUnavailable ? View.VISIBLE : View.GONE);
            holder.binding.cvTotemItem.setAlpha(isUnavailable ? 0.4f : 1.0f);
            
            // Mudar ícone para horário se for o caso
            if (currentStep == Step.TIME) {
                holder.binding.ivTotemIcon.setImageResource(R.drawable.ic_history);
            } else {
                holder.binding.ivTotemIcon.setImageResource(R.drawable.ic_scissors);
            }

            holder.itemView.setOnClickListener(v -> {
                if (!isUnavailable) listener.onItemClick(item);
                else Toast.makeText(KioskActivity.this, "Horário indisponível", Toast.LENGTH_SHORT).show();
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            ItemTotemServiceBinding binding;
            ViewHolder(ItemTotemServiceBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}