# Plano: Lógica do Calendário Colorido (Verde/Vermelho)

Vou implementar a lógica necessária para que o aplicativo consulte a disponibilidade do Pet Shop no banco de dados e prepare o terreno para exibir as cores no calendário.

## Mudanças Propostas

### 1. Dependências do Projeto

#### [MODIFY] [build.gradle.kts](file:///C:/Users/kelvin51837106/AndroidStudioProjects/PetShop/app/build.gradle.kts)
- Adicionar a biblioteca `MaterialCalendarView`, que permite pintar os dias individualmente.

---

### 2. Banco de Dados (MySQL)

> [!IMPORTANT]
> Você precisará executar este comando no seu banco de dados para criar a tabela de controle:

```sql
CREATE TABLE calendario_atendimento (
    id_controle INT PRIMARY KEY AUTO_INCREMENT,
    data DATE NOT NULL UNIQUE,
    status ENUM('disponivel', 'indisponivel') DEFAULT 'disponivel'
);

-- Exemplo: Bloqueando o Natal
INSERT INTO calendario_atendimento (data, status) VALUES ('2026-12-25', 'indisponivel');
```

---

### 3. Lógica Java (Backend)

#### [MODIFY] [AgendamentoActivity.java](file:///C:/Users/kelvin51837106/AndroidStudioProjects/PetShop/app/src/main/java/com/example/petshop/Agendamento/AgendamentoActivity.java)
- **Método `carregarStatusCalendario()`**: Buscará no MySQL todos os dias do mês atual que possuem uma regra (disponível ou indisponível).
- **Gerenciamento de Cores**: Criar classes "Decorators" que dizem ao calendário: "Pinte estes dias de verde e estes de vermelho".
- **Bloqueio de Clique**: Se o usuário clicar em um dia que o administrador marcou como 'indisponivel', o app mostrará um aviso e não carregará os horários.

---

### 4. UI Layout (Ajuste para Cores)

#### [MODIFY] [activity_agendamento.xml](file:///C:/Users/kelvin51837106/AndroidStudioProjects/PetShop/app/src/main/res/layout/activity_agendamento.xml)
- Substituir o componente de data atual pelo `MaterialCalendarView`, permitindo a visualização imediata dos dias de atendimento.

## Plano de Verificação

### Verificação Manual
1. Inserir um dia como `indisponivel` no MySQL.
2. Abrir a tela de Agendamento.
3. Verificar se o código Java consegue ler essa informação e se o log não apresenta erros de conexão.
4. Confirmar se os dias sem regra específica (default) são tratados como disponíveis (Verde).

Você aprova o início da implementação desta lógica?
