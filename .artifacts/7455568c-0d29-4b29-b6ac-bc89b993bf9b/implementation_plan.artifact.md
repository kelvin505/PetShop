# Plano de Vinculação: Data e Horário por Dia (Admin)

Atualmente, o Painel Administrativo trata a "Disponibilidade do Dia" e os "Horários" como coisas separadas. Vou unificá-los para que o administrador possa configurar exatamente quais horários estão abertos para cada dia específico.

## User Review Required

> [!IMPORTANT]
> **Alteração no Fluxo de Gestão:** Com esta mudança, o administrador deverá primeiro cadastrar os horários "modelos" (ex: 08:00, 09:00) e depois, para cada dia aberto no calendário, selecionar quais desses horários estarão ativos. Se um dia estiver Verde mas nenhum horário for selecionado para ele, o cliente não verá opções no agendamento.

---

## Mudanças Propostas

### 1. Banco de Dados (MySQL)

#### [NEW] Tabela `tb_horarios_por_dia`
Esta tabela será o vínculo entre a data e o horário.
```sql
CREATE TABLE tb_horarios_por_dia (
    id_horario_dia INT PRIMARY KEY AUTO_INCREMENT,
    data DATE NOT NULL,
    id_horario INT NOT NULL,
    FOREIGN KEY (id_horario) REFERENCES horarios_disponiveis(id_horario) ON DELETE CASCADE,
    UNIQUE(data, id_horario)
);
```

### 2. UI Layout (Painel Admin)

#### [MODIFY] [activity_admin.xml](file:///C:/Users/kelvin51837106/AndroidStudioProjects/PetShop/app/src/main/res/layout/activity_admin.xml)
- Reorganizar para um fluxo de cima para baixo: Selecionar Data $\rightarrow$ Lista de Horários com Checkboxes $\rightarrow$ Salvar.
- Adicionar um `RecyclerView` para listar os horários disponíveis para ativação.

### 3. Lógica Java (Admin)

#### [MODIFY] [AdminActivity.java](file:///C:/Users/kelvin51837106/AndroidStudioProjects/PetShop/app/src/main/java/com/example/petshop/Admin/AdminActivity.java)
- Implementar o carregamento dinâmico dos horários ao selecionar uma data.
- Sincronizar o estado dos checkboxes com a tabela `tb_horarios_por_dia`.
- Atualizar o método `saveCalendarRule` para processar o lote de horários vinculados.

### 4. Lógica de Agendamento (Cliente)

#### [MODIFY] [AgendamentoActivity.java](file:///C:/Users/kelvin51837106/AndroidStudioProjects/PetShop/app/src/main/java/com/example/petshop/Agendamento/AgendamentoActivity.java)
- Alterar a query de `carregarHorariosDisponiveis` para incluir um `INNER JOIN` com `tb_horarios_por_dia`.
- Isso garante que o Spinner de horários respeite a configuração manual feita pelo Admin para aquela data específica.

## Plano de Verificação

### Verificação Manual
1.  **Admin:** Selecionar uma data futura e ativar apenas 3 horários específicos. Salvar.
2.  **Cliente:** Tentar agendar para essa mesma data e validar se apenas os 3 horários aparecem.
3.  **Admin:** Desativar um horário para essa data e salvar.
4.  **Cliente:** Validar se o horário removido sumiu da lista.
