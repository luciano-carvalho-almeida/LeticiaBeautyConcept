# Manual do Usuário — Letícia Beauty Concept

> Os espaços **[PRINT DA TELA AQUI]** devem ser preenchidos pela equipe com capturas de tela
> (sem dados pessoais reais de clientes visíveis).

## 1. Apresentação do sistema

O sistema organiza o dia a dia do espaço de estética: cadastro de **clientes**, **produtos** e **serviços**,
a **agenda de atendimentos**, **relatórios em PDF** e **cópia de segurança (backup)** dos dados.
Tudo fica salvo no próprio computador e o sistema funciona **sem internet**.

O menu fica à esquerda: *Dashboard, Clientes, Produtos, Serviços, Agendamentos, Vendas,
Relatório de vendas, Fazer backup, Restaurar backup* e *Sair*.

**Todas as telas de cadastro funcionam do mesmo jeito ("lista + ações"):**
- No topo: a **busca** (filtra enquanto você digita), os filtros e o botão **+ Novo...**.
- Clique numa linha da tabela para selecioná-la: os botões de ação (Editar, Excluir etc.) ficam disponíveis.
- **Dois cliques** ou **Enter** abrem a edição; **Delete** exclui; o **botão direito** mostra todas as ações.
- Os formulários abrem numa janela própria, com **Salvar** e **Cancelar**.

> **[PRINT DA TELA AQUI]** — tela principal com o menu

## 2. Primeiros passos

1. **Instalação (uma vez só):** dê dois cliques em `LeticiaBeautyConcept-Setup-1.0.0.exe` e clique em *Avançar* até *Concluir*
   (ou, se recebeu o `.zip`, extraia e dê dois cliques em `instalar.bat`). Se aparecer "O Windows protegeu o computador",
   clique em *Mais informações → Executar assim mesmo*.
2. Dê dois cliques no atalho **Letícia Beauty Concept** (área de trabalho ou menu Iniciar).
3. Na primeira vez o sistema já cadastra as categorias de produtos, cinco serviços comuns e a profissional Letícia.
4. Antes de tudo, vá em **Agendamentos → Profissionais** e corrija os dados da Letícia (CPF, telefone).

## 3. Tela Dashboard

Mostra os totais de clientes, produtos, produtos com estoque baixo, serviços e agendamentos marcados,
a lista dos **próximos agendamentos** e dos **produtos com estoque baixo**. Use **Atualizar** para recarregar.

> **[PRINT DA TELA AQUI]**

## 4. Clientes

1. Clique em **Clientes** e depois em **+ Novo cliente**.
2. Preencha **Nome completo**, **CPF** e **Telefone** (obrigatórios). E-mail e endereço são opcionais. Clique em **Salvar**.
3. Selecione um cliente para:
   - **Editar** os dados;
   - ver o **Histórico** (todas as compras e atendimentos);
   - **Excluir** (não é possível se ele tiver compras ou agendamentos).

> **[PRINT DA TELA AQUI]**

## 5. Serviços

1. Clique em **Serviços** e depois em **+ Novo serviço**: nome, valor (ex.: `150,00`), duração em minutos e descrição.
2. Selecione um serviço para **Editar**, **Alterar valor** (rápido), **Ativar/Desativar** ou **Excluir**.
   Serviços inativos aparecem em cinza e não podem ser agendados. Marque **Só ativos** para escondê-los.

> **[PRINT DA TELA AQUI]**

## 6. Produtos: cadastrar, estoque, preço e venda rápida

A tela mostra todos os produtos numa tabela. No topo ficam a **busca** (filtra enquanto você digita),
o filtro de **categoria**, a opção **Só alertas** e o botão **+ Novo produto**.

1. **Cadastrar:** clique em **+ Novo produto**, preencha nome, categoria, preço de venda e estoque inicial
   (o botão **+** ao lado da categoria cria uma categoria nova) e clique em **Salvar**.
2. **Selecione um produto** na tabela: os botões de ação ficam disponíveis.
   - **Editar** (ou dois cliques na linha, ou Enter): altera nome, categoria, marca, descrição, estoque mínimo e validade.
   - **Ajustar estoque:** escolha **Entrada** (chegou mercadoria) ou **Saída** (perda, uso, vencido) e a quantidade.
     A janela mostra como o estoque vai ficar.
   - **Alterar preço:** muda os preços de custo e de venda e mostra o lucro por unidade e a margem.
   - **Registrar venda:** venda rápida deste produto (quantidade, desconto, pagamento e cliente opcional).
     O estoque baixa na hora. Para vender vários produtos juntos, use a tela **Vendas**.
   - **Excluir** (ou tecla Delete): só para produtos que nunca foram vendidos.
3. O **botão direito** sobre a linha mostra as mesmas ações.
4. A coluna **Situação** avisa em cores: *OK* (verde), *Estoque baixo / Vence em breve* (laranja),
   *Sem estoque / Vencido* (vermelho). Linhas com alerta ficam destacadas.

> **[PRINT DA TELA AQUI]**

## 7. Agendamentos

1. Clique em **Agendamentos**. A lista mostra os próximos 7 dias; use **Hoje**, **7 dias**, as datas *De/até*
   e o **status** para filtrar.
2. **+ Novo agendamento:** escolha cliente, serviço, profissional e data. O campo **Horário livre** mostra
   só os horários disponíveis. Clique em **Marcar horário**.
3. Selecione um agendamento para **Reagendar** (trocar data, horário, serviço ou profissional),
   **Concluir atendimento** ou **Cancelar**. Concluídos aparecem em verde e cancelados em cinza.
4. **Profissionais:** cadastrar, editar e ativar/desativar a equipe.

> **[PRINT DA TELA AQUI]**

## 8. Vendas

1. Clique em **Vendas**: a lista mostra as vendas do mês (filtre por período, **Hoje** ou **Este mês**).
2. **+ Nova venda:** escolha a cliente (opcional), o produto e a quantidade e clique em **Adicionar**
   (repita para outros produtos). Informe desconto e forma de pagamento e clique em **Finalizar venda**.
   O estoque baixa na hora.
3. Selecione uma venda e clique em **Ver itens** (ou dois cliques) para ver os produtos vendidos.
4. Para vender um único produto rápido, use **Produtos → Registrar venda**.

> **[PRINT DA TELA AQUI]**

## 8.1 Relatório de vendas

1. Clique em **Relatório de vendas** no menu (ou no botão da tela Vendas).
2. Escolha o período (**Hoje**, **Este mês**, **Mês passado**, **Últimos 30 dias** ou as datas) e clique em **Gerar**.
3. A tela mostra:
   - **Faturamento, número de vendas, ticket médio, itens vendidos e descontos**;
   - **gráfico do faturamento por dia**;
   - vendas **por forma de pagamento**, **produtos mais vendidos**, **melhores clientes** e **vendas por dia**,
     cada um com a % do faturamento.
4. **Exportar PDF** gera o mesmo relatório em PDF (salvo em `Documentos\bellagestao-relatorios`).

> **[PRINT DA TELA AQUI]**

## 9. Como gerar a agenda do dia

1. Em **Agendamentos**, escolha o dia no campo **De** (ou clique em **Hoje**).
2. Clique em **Imprimir agenda**.
3. O PDF abre automaticamente e fica salvo em `Documentos\bellagestao-relatorios`.

> **[PRINT DO PDF AQUI]**

## 10. Como gerar o relatório de produtos

1. No **Dashboard**, clique em **Relatório de produtos (PDF)**.
2. O PDF mostra produtos a vencer em 30 dias, vencidos e com estoque baixo (com a quantidade a repor).

> **[PRINT DO PDF AQUI]**

## 11. Como fazer backup

- **Pelo sistema:** clique em **Fazer backup**. O arquivo `.zip` é salvo em
  `C:\Users\<seu usuário>\.bellagestao\backups`. Copie essa pasta de vez em quando para um pendrive ou nuvem.
- **Automático:** rode uma vez `scripts\instalar_backup_agendado.bat` — o Windows fará backup todos os dias às 23:00.
- **Restaurar:** clique em **Restaurar backup**, escolha o `.zip` e confirme. Antes, o sistema guarda uma cópia dos dados atuais.
- São mantidos os **30 backups mais recentes**.

> **[PRINT DA TELA AQUI]**

## 12. Perguntas frequentes

**O sistema não abre / aparece erro de banco de dados.**
Feche todas as janelas do sistema e abra de novo. Se continuar, verifique se a pasta
`C:\Users\<seu usuário>\.bellagestao\dados` existe e não está bloqueada. O detalhe do erro fica em
`.bellagestao\logs\app.log` — envie esse arquivo para a equipe.

**Apaguei algo sem querer.** Use **Restaurar backup** com o backup mais recente anterior ao problema.

**Não aparece horário livre.** A profissional já tem atendimentos nesse dia, o horário já passou ou o
serviço é longo demais para terminar até 20:00. Escolha outra data ou outra profissional.

**Não consigo excluir um cliente/serviço.** Ele tem agendamentos. Para serviços e profissionais,
desmarque *Ativo* em vez de excluir.

**Esqueci a senha.** O sistema não usa senha: basta abrir o programa.

**Mudei de computador.** Instale o sistema no computador novo e use **Restaurar backup** com o `.zip` mais recente.
