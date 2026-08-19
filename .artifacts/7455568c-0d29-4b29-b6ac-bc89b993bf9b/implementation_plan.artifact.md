# Plano: Calendário Inteligente com Cores de Atendimento (Verde/Vermelho)

Vou implementar um sistema onde o calendário de agendamento reflete visualmente a disponibilidade definida pelo administrador no banco de dados.

## User Review Required

> [!IMPORTANT]
> O componente de calendário padrão do Android (`CalendarView`) **não suporta** cores diferentes por dia.
> Para realizar essa implementação, precisaremos adicionar uma biblioteca externa chamada `MaterialCalendarView` (da ProlificInteractive) ou implementar um calendário manual via `RecyclerView`.
> **Qual abordagem você prefere?** (Bibliotecas facilitam o visual, mas aumentam o tamanho do app).

---

## Mudanças Propostas

### 1. Banco de Dados (MySQL)

#### [NEW] Tabela `calendario_atendimento`
O administrador preencherá esta tabela para definir as exceções (ex: feriados ou dias que o pet shop fechará).
```sql
CREATE TABLE calendario_atendimento (
    data DATE PRIMARY KEY,
    status ENUM('disponivel', 'indisponivel') DEFAULT 'disponivel'
);
```

### 2. Lógica Java (Backend)

#### [MODIFY] [AgendamentoActivity.java](file:///C:/Users/kelvin51837106/AndroidStudioProjects/PetShop/app/src/main/java/com/example/petshop/Agendamento/AgendamentoActivity.java)
- **Consulta de Calendário:** Ao abrir a tela, o app buscará todos os registros de `calendario_atendimento` para o mês atual.
- **Decorators (Cores):**
    - Dias com status 'disponivel' receberão um círculo verde.
    - Dias com status 'indisponivel' receberão um círculo vermelho e serão desabilitados para clique.
- **Validação de Seleção:** Se o usuário tentar forçar um dia indisponível, o sistema exibirá um aviso: "O Pet Shop não funcionará nesta data".

---

### 3. UI Layout (Ajustes)

#### [MODIFY] [activity_agendamento.xml](file:///C:/Users/kelvin51837106/AndroidStudioProjects/PetShop/app/src/main/res/layout/activity_agendamento.xml)
- Substituir o `DatePickerDialog` por um componente de calendário fixo na tela novamente (necessário para mostrar as cores o tempo todo).

## Plano de Verificação

### Verificação Manual
1. Inserir no banco de dados que a data `2026-12-25` (Natal) está como 'indisponivel'.
2. Abrir o app e verificar se o dia 25 de dezembro aparece em **Vermelho**.
3. Tentar clicar no dia e garantir que o app não permita selecionar horários.
4. Verificar se dias normais aparecem em **Verde**.

Você deseja que eu siga com a adição da biblioteca de calendário para permitir as cores?
