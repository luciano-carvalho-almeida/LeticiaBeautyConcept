# Documento de Requisitos — Letícia Beauty Concept

Sistema desktop de gestão para o espaço de estética **Letícia Beauty Concept | Esteticista e Cosmetóloga**.
Projeto de extensão da disciplina Programação Orientada a Objetos II (UNIFAN).

> Itens marcados com **[EQUIPE]** devem ser conferidos/completados com a parceira
> (datas das entrevistas, nomes, decisões tomadas nos encontros).

## 1. Atores

| Ator | Descrição |
|---|---|
| **Letícia (administradora)** | Esteticista e cosmetóloga, dona do espaço. Usa o sistema no dia a dia: cadastros, agenda, controle de produtos, relatórios e backup. |
| **Cliente (indireto)** | Pessoa atendida. Não usa o sistema; seus dados são cadastrados pela Letícia. |

## 2. Requisitos funcionais

| Código | Requisito |
|---|---|
| RF01 | Cadastrar, editar e excluir clientes (nome, CPF, telefone, e-mail, endereço). |
| RF02 | Pesquisar clientes por nome ou CPF. |
| RF03 | Cadastrar, editar, excluir e inativar profissionais (nome, CPF, telefone, e-mail, especialidade). |
| RF04 | Cadastrar, editar e excluir categorias de produtos. |
| RF05 | Cadastrar, editar e excluir produtos (nome, categoria, marca, descrição, preço de custo e de venda, estoque, estoque mínimo, validade). |
| RF06 | Pesquisar produtos por nome/marca e filtrar por categoria. |
| RF07 | Indicar a situação de cada produto: sem estoque, estoque baixo, vencido, vence em breve, OK. |
| RF08 | Filtrar somente produtos em alerta (estoque baixo ou vencimento próximo). |
| RF09 | Cadastrar, editar, excluir e inativar serviços (nome, descrição, valor, duração). |
| RF10 | Pesquisar serviços por nome. |
| RF11 | Marcar agendamento escolhendo cliente, serviço, profissional, data e horário. |
| RF12 | Mostrar apenas os horários livres da profissional para o serviço e a data escolhidos. |
| RF13 | Editar um agendamento ainda não realizado. |
| RF14 | Concluir um atendimento. |
| RF15 | Cancelar um agendamento. |
| RF16 | Consultar a agenda por período (hoje, 7 dias ou intervalo) e por status. |
| RF17 | Exibir no Dashboard: totais de clientes, produtos, produtos com estoque baixo, serviços e agendamentos marcados; próximos agendamentos; produtos com estoque baixo. |
| RF18 | Gerar PDF da **agenda do dia**, separada por profissional, com total de atendimentos e valor estimado. |
| RF19 | Gerar PDF de **produtos em alerta** (a vencer em 30 dias, vencidos e com estoque baixo). |
| RF20 | Fazer backup dos dados pelo menu e restaurar um backup escolhido. |
| RF21 | Cadastrar automaticamente, na primeira execução, categorias, serviços comuns e a profissional Letícia. |
| RF22 | Registrar venda de um ou mais produtos (cliente opcional), com quantidade, desconto e forma de pagamento (dinheiro, Pix, crédito, débito). |
| RF23 | Baixar automaticamente o estoque ao finalizar a venda. |
| RF24 | Consultar vendas por período e ver os itens de cada venda. |
| RF25 | Gerar PDF das vendas do período com os produtos mais vendidos. |
| RF26 | Mostrar no Dashboard o valor e a quantidade de vendas do mês. |
| RF27 | Na tela de Produtos, ações rápidas sobre o produto selecionado: editar, ajustar estoque (entrada/saída), alterar preço (com margem), registrar venda rápida e excluir. |
| RF28 | Busca enquanto digita; atalhos (duplo clique/Enter edita, Delete exclui, menu do botão direito) em todas as listas. |
| RF29 | Todas as telas de cadastro no padrão "lista + ações": formulário em janela própria e botões habilitados só com linha selecionada. |
| RF30 | Consultar o histórico do cliente (compras e atendimentos). |
| RF31 | Ativar/desativar serviços e profissionais; alterar rapidamente o valor de um serviço. |
| RF32 | Reagendar um agendamento (data, horário, serviço ou profissional). |
| RF33 | Relatório de vendas por período: faturamento, número de vendas, ticket médio, itens, descontos, gráfico por dia, formas de pagamento, produtos mais vendidos e melhores clientes, com exportação em PDF. |

## 3. Requisitos não funcionais

| Código | Requisito |
|---|---|
| RNF01 | Aplicação desktop em Java 21 + JavaFX 21, telas em FXML editáveis no Scene Builder. |
| RNF02 | Persistência com JPA (Hibernate). Banco **H2 embarcado** por padrão (não exige instalação); PostgreSQL opcional. |
| RNF03 | Funciona **sem internet**, no computador da parceira. |
| RNF04 | Distribuído como executável Windows (`jpackage`), com Java embutido. |
| RNF05 | LGPD: coletar só os dados necessários ao atendimento; nenhum dado real no repositório Git; backups e logs ficam apenas na máquina da parceira. |
| RNF06 | Mensagens de erro claras em português; registro técnico em log (`~/.bellagestao/logs/app.log`). |
| RNF07 | Interface simples, com componentes padrão do JavaFX, adequada a quem tem pouca familiaridade com computador. |

## 4. Regras de negócio

| Código | Regra |
|---|---|
| RN01 | A mesma profissional não pode ter dois atendimentos com horários sobrepostos. |
| RN02 | Atendimentos só entre 08:00 e 20:00; o serviço precisa terminar até 20:00. |
| RN03 | Não é possível marcar em data/horário que já passou. |
| RN04 | CPF obrigatório, válido (dígitos verificadores) e único entre clientes e profissionais. |
| RN05 | Não excluir categoria que possui produtos. |
| RN06 | Não excluir cliente, profissional ou serviço que possui agendamentos (inativar quando for o caso). |
| RN07 | Preços, estoque e estoque mínimo não podem ser negativos; preço de venda é obrigatório. |
| RN08 | Somente agendamentos com status "Agendado" podem ser editados, concluídos ou cancelados. |
| RN09 | Só serviços ativos podem ser agendados; só profissionais ativos aparecem na agenda. |
| RN10 | O sistema mantém os 30 backups mais recentes. |
| RN11 | Não é possível vender quantidade maior que o estoque disponível; a venda e a baixa de estoque são gravadas juntas (tudo ou nada). |
| RN12 | O desconto não pode ser negativo nem maior que o subtotal. |
| RN13 | Produto já vendido não pode ser excluído; cliente com compras não pode ser excluído. |

## 5. Casos de uso

### UC01 — Cadastrar cliente
- **Ator:** Letícia. **Pré-condição:** sistema aberto.
- **Fluxo principal:** 1. Abre *Clientes*. 2. Preenche nome, CPF e telefone (e-mail e endereço opcionais). 3. Clica em *Salvar*. 4. O sistema valida e grava; o cliente aparece na tabela.
- **Fluxos alternativos:** 3a. CPF inválido ou já cadastrado → mensagem e nada é gravado. 3b. Campo obrigatório vazio → mensagem indicando o campo.
- **Pós-condição:** cliente disponível para agendamento.

### UC02 — Agendar atendimento
- **Ator:** Letícia. **Pré-condições:** cliente, serviço ativo e profissional ativa cadastrados.
- **Fluxo principal:** 1. Abre *Agendamentos*. 2. Escolhe cliente, serviço, profissional e data. 3. O sistema lista os horários livres (RN01, RN02, RN03). 4. Escolhe o horário e clica em *Marcar horário*. 5. O agendamento aparece na agenda com status "Agendado".
- **Fluxos alternativos:** 3a. Nenhum horário livre → aviso "Sem horários livres". 4a. Outro agendamento ocupou o horário antes de salvar → mensagem de conflito com o horário ocupado.

### UC03 — Concluir atendimento
- **Pré-condição:** agendamento com status "Agendado".
- **Fluxo principal:** 1. Seleciona o agendamento na tabela. 2. Clica em *Concluir atendimento*. 3. O status muda para "Concluído".
- **Fluxo alternativo:** 2a. Agendamento cancelado ou já concluído → mensagem (RN08).

### UC04 — Cancelar atendimento
- **Pré-condição:** agendamento com status "Agendado".
- **Fluxo principal:** 1. Seleciona o agendamento. 2. Clica em *Cancelar* e confirma. 3. O status muda para "Cancelado" e o horário volta a ficar livre.
- **Fluxos alternativos:** 2a. Letícia não confirma → nada muda. 2b. Agendamento já concluído → mensagem (RN08).

### UC05 — Gerar relatório da agenda do dia
- **Fluxo principal:** 1. Em *Agendamentos*, escolhe a data no campo *De*. 2. Clica em *Imprimir agenda*. 3. O sistema gera o PDF em `Documentos/bellagestao-relatorios` e abre no leitor de PDF.
- **Fluxo alternativo:** 3a. Nenhum atendimento no dia → PDF informa "Nenhum atendimento marcado".

### UC06 — Gerar relatório de produtos em alerta
- **Fluxo principal:** 1. No *Dashboard*, clica em *Relatório de produtos (PDF)*. 2. O sistema gera o PDF com produtos a vencer, vencidos e com estoque baixo, e o abre.

### UC07 — Fazer e restaurar backup
- **Fluxo principal (backup):** 1. Clica em *Fazer backup* no menu. 2. O sistema gera `bellagestao-AAAA-MM-DD-HHMMSS.zip` em `~/.bellagestao/backups` e informa o caminho.
- **Fluxo principal (restaurar):** 1. Clica em *Restaurar backup*. 2. Escolhe o `.zip`. 3. Confirma. 4. O sistema guarda uma cópia dos dados atuais, restaura o backup e recarrega o Dashboard.
- **Fluxo alternativo:** 2a. Arquivo inválido → mensagem.

### UC09 — Consultar relatório de vendas
- **Ator:** Letícia.
- **Fluxo principal:** 1. Abre *Relatório de vendas*. 2. Escolhe o período (atalhos ou datas) e clica em *Gerar*. 3. O sistema mostra indicadores, gráfico por dia e as tabelas de formas de pagamento, produtos mais vendidos, melhores clientes e vendas por dia. 4. (Opcional) *Exportar PDF*.
- **Fluxo alternativo:** 2a. Período inválido (fim antes do início) → mensagem. 3a. Sem vendas → indicadores zerados e tabelas vazias.

### UC08 — Registrar venda
- **Ator:** Letícia. **Pré-condição:** produto com estoque.
- **Fluxo principal:** 1. Abre *Vendas*. 2. (Opcional) escolhe a cliente. 3. Escolhe o produto, a quantidade e clica em *Adicionar* (repete para outros produtos). 4. Informa desconto (opcional) e forma de pagamento. 5. Clica em *Finalizar venda*. 6. O sistema grava a venda, baixa o estoque e mostra o número da venda.
- **Fluxos alternativos:** 3a. Quantidade maior que o estoque → mensagem (RN11). 4a. Desconto inválido → aviso abaixo do total (RN12). 5a. Sem itens ou sem forma de pagamento → mensagem.

## 6. Levantamento com a parceira **[EQUIPE]**

| Data | Tipo (entrevista/observação/validação) | Presentes | Principais decisões |
|---|---|---|---|
| __/__/____ | | | |
| __/__/____ | | | |
