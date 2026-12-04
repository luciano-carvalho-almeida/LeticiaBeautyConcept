# Letícia Beauty Concept | Esteticista e Cosmetóloga

Sistema **desktop** em Java 21 + JavaFX 21 para o espaço de estética Letícia Beauty Concept:
clientes, produtos, serviços, agenda de atendimentos, **vendas com baixa automática do estoque**, **relatório de vendas** (tela e PDF) e backup.
Todas as telas de cadastro seguem o padrão **"lista + ações"**: tabela com busca ao vivo, botões de ação para a linha selecionada,
formulários em janelas próprias, duplo clique/Enter para editar, Delete para excluir e menu do botão direito.
Os dados ficam num banco **H2 embarcado** no próprio computador (sem internet e sem instalar banco),
com **JPA/Hibernate**. PostgreSQL continua disponível como perfil opcional para a equipe.
Projeto de extensão da disciplina **Programação Orientada a Objetos II — UNIFAN**.

---

## 1. Pré-requisitos

| Para quem | Precisa de |
|---|---|
| Parceira (usar o sistema) | Nada: o executável já traz o Java. |
| Equipe (desenvolver) | **JDK 21** (com `jpackage`), **Maven**, IntelliJ IDEA, Scene Builder. PostgreSQL 14+ só se usar o perfil PostgreSQL. |
| Gerar o instalador `.exe` | Além do JDK 21: **WiX Toolset 3.x** (só para `jpackage.bat instalador`). |

## 2. Instalação rápida (parceira, Windows)

1. Receba a pasta `LeticiaBeautyConcept` (gerada por `scripts\jpackage.bat`) ou o instalador `LeticiaBeautyConcept-1.0.0.exe`.
2. Pasta: copie para `C:\LeticiaBeautyConcept` e crie um atalho para `LeticiaBeautyConcept.exe`.
   Instalador: duplo clique → instalar → abrir pelo menu Iniciar ou atalho da área de trabalho.
3. Na primeira execução o banco é criado em `C:\Users\<usuário>\.bellagestao\dados` com categorias,
   serviços e a profissional Letícia já cadastrados.

## 3. Instalação para desenvolvedores

```bash
git clone <url-do-repositorio>
cd leticia-beauty-concept
mvn clean package          # compila, roda os testes e gera target/bellagestao-1.0.0-fat.jar
mvn javafx:run             # executa
# ou
java -jar target/bellagestao-1.0.0-fat.jar
```

No IntelliJ: **File → Open** na pasta do `pom.xml`, SDK 21, e rode a configuração **Letícia Beauty Concept**
(ou o `main` de `Launcher.java`).

## 4. Configuração do banco (`src/main/resources/database.properties`)

| Perfil | Quando usar | Como |
|---|---|---|
| **H2 (padrão)** | Computador da parceira e uso normal | Já vem configurado. Arquivo do banco: `~/.bellagestao/dados/bellagestao.mv.db`. |
| **PostgreSQL** | Equipe, para ver os dados no pgAdmin 4 | Comente as linhas do H2, descomente as do PostgreSQL e ajuste a senha. Crie o banco `bellagestao` e rode `sql/02_criar_tabelas.sql` e `sql/03_dados_iniciais.sql`. |

- Um `database.properties` colocado **na pasta do executável** tem prioridade (troca de banco sem recompilar).
- Banco PostgreSQL criado por versões anteriores (tabelas `cliente`/`profissional` separadas): rode antes `sql/00_limpar_banco_antigo.sql`.
- Migração de dados PostgreSQL → H2: não é necessária enquanto a parceira não tiver dados reais; o sistema começa do zero no H2.

## 5. Como gerar o executável / instalador

| Arquivo (duplo clique no Windows) | Gera | Precisa de |
|---|---|---|
| `GERAR_INSTALADOR.bat` | **`target\installer\LeticiaBeautyConcept-Setup-1.0.0.exe`**: instalador com assistente em português, atalhos, backup diário e desinstalação pelo Windows | [Inno Setup 7 ou 6.3](https://jrsoftware.org/isdl.php) (gratuito). Sem ele, gera o instalador em `.zip` |
| `GERAR_EXECUTAVEL.bat` | `target\app\LeticiaBeautyConcept\` (pasta com o `.exe`) e `target\LeticiaBeautyConcept-Instalador.zip` (pasta + `instalar.bat`) | nada além do JDK 21 e do Maven (os do IntelliJ servem) |

Os scripts encontram sozinhos o JDK 21 baixado pelo IntelliJ (`%USERPROFILE%\.jdks`) e o Maven que vem dentro do IntelliJ.

- **Setup.exe:** a parceira dá dois cliques e segue o assistente (não precisa de administrador; instala em `%LOCALAPPDATA%\Programs`). Desinstala por *Configurações → Aplicativos*.
- **Instalador .zip:** a parceira extrai o `.zip` e dá dois cliques em `instalar.bat` (copia o programa, cria atalhos na área de trabalho e no menu Iniciar e agenda o backup). Para remover: menu Iniciar → *Desinstalar Leticia Beauty Concept*.
- Reinstalar/atualizar **não apaga os dados** (ficam em `%USERPROFILE%\.bellagestao`).
- Como o instalador não tem assinatura digital, o Windows pode mostrar "O Windows protegeu o computador": *Mais informações → Executar assim mesmo*.
- Opcional: `scripts\jpackage.bat instalador` gera um `.exe` pelo próprio jpackage (exige WiX Toolset 3.x). Linux/macOS: `scripts/jpackage.sh`.

**Sem instalar nada (GitHub Actions):** com o projeto no GitHub, abra *Actions → Executavel Windows → Run workflow* e baixe
o `LeticiaBeautyConcept-Setup` em *Artifacts*.

## 6. Como fazer backup

- Botão **Fazer backup** no menu → `~/.bellagestao/backups/bellagestao-AAAA-MM-DD-HHMMSS.zip` (mantém os 30 últimos).
- Botão **Restaurar backup** → escolhe o `.zip` (guarda antes uma cópia dos dados atuais).
- Automático: execute uma vez `scripts\instalar_backup_agendado.bat` (tarefa diária às 23:00; conferir com `schtasks /Query /TN LeticiaBeautyBackup`).
- No perfil PostgreSQL o botão usa o `pg_dump` (configure `backup.pgdump`) e a restauração é pelo pgAdmin.

## 7. Relatórios

| Relatório | Onde | Consultas JPQL |
|---|---|---|
| **Agenda do dia** (por profissional, total de atendimentos e valor estimado) | Agendamentos → *Imprimir agenda* | `AgendamentoRepository.listar` |
| **Produtos em alerta** (a vencer em 30 dias, vencidos, estoque baixo) | Dashboard → *Relatório de produtos (PDF)* | `listarProximosDoVencimento`, `listarVencidos`, `listarEstoqueBaixo` |
| **Relatório de vendas** (tela + PDF): faturamento, nº de vendas, ticket médio, itens, descontos, gráfico por dia, formas de pagamento, produtos mais vendidos, melhores clientes | Menu *Relatório de vendas* (ou botão na tela Vendas) → *Exportar PDF* | `totaisDoPeriodo`, `itensVendidos`, `porFormaPagamento`, `produtosMaisVendidos`, `melhoresClientes`, `listarPorPeriodo` |

Os PDFs são salvos em `Documentos/bellagestao-relatorios` e abertos automaticamente.
Todas as consultas estão em [`docs/CONSULTAS_JPQL.md`](docs/CONSULTAS_JPQL.md).

## 8. Como rodar os testes

```bash
mvn test
```

| Teste | O que verifica |
|---|---|
| `ValidadorTest` | CPF, e-mail, campos obrigatórios |
| `ConversorTest` | valores digitados (`1.234,56`, `R$ 50,00`...) |
| `AgendamentoTest` | conflito de horário, concluir/cancelar |
| `ProdutoTest` | estoque baixo, vencimento próximo, baixa de estoque |
| `VendaTest` | subtotal, desconto, total, estoque insuficiente |
| `ProdutoServiceTest` | validações de ajuste de estoque e alteração de preço |
| `ResumoVendasTest` | ticket médio, % do faturamento, vendas agrupadas por dia |
| `AgendamentoServiceTest` | horários livres (com repositório falso, sem banco) |
| `RepositorioIntegracaoTest` | JPA de verdade com H2 em memória: salvar/buscar, categoria em uso, CPF duplicado |

## 9. Estrutura de pastas

```
src/main/java/br/com/bellagestao/
├── App.java / Launcher.java  início do sistema (Launcher evita o erro "JavaFX runtime components are missing")
├── model/        entidades JPA: EntidadeBase, Pessoa (herança SINGLE_TABLE) → Cliente, Profissional;
│                 Categoria, Produto, Servico, Agendamento, Venda, ItemVenda, FormaPagamento,
│                 StatusAgendamento, NegocioException
├── repository/   Repositorio<T> (interface), RepositorioJpa<T>, PessoaRepositorio<T>, um repositório
│                 por entidade, BackupRepository, BancoDadosException
├── service/      regras de negócio e validações; RelatorioService (PDF), BackupService, DadosIniciaisService
├── controller/   um controller por tela FXML + Alertas, Tabelas, Janelas, Arquivos
├── config/       JPAUtil (EntityManagerFactory) e DatabaseConfig (perfis H2/PostgreSQL)
└── util/         Formatador (datas, moeda, CPF) — usado por controller e service
src/main/resources/
├── view/               20 FXML (abrem no Scene Builder): 9 telas "lista + ações" + 11 janelas (formulários e ações)
├── css/estilo.css      tema rosa, bege e dourado (ligado em cada FXML por stylesheets="@../css/estilo.css")
├── images/             logo.png (janela) e logo.ico (executável)
├── META-INF/persistence.xml
├── database.properties perfis de banco
└── logback.xml         log em ~/.bellagestao/logs/app.log
src/test/               testes JUnit 5 (+ database.properties com H2 em memória)
sql/                    scripts do perfil PostgreSQL
scripts/                jpackage.bat/.sh, backup_agendado.bat, instalar_backup_agendado.bat
docs/                   diagrama de classes (PNG, Mermaid e PlantUML), requisitos, manual do usuário, consultas JPQL
```

## 10. Requisitos da disciplina (resumo)

| Requisito da proposta | Onde |
|---|---|
| Encapsulamento, herança, polimorfismo, exceções | entidades com atributos privados; `Pessoa` → `Cliente`/`Profissional` (`getTipo()`); `PessoaService.validarEspecifico()`; `Repositorio<T>`; `NegocioException`/`BancoDadosException` |
| MVC em camadas | `model`, `repository`, `service`, `controller`, `view` |
| FXML, TableView, busca, filtro, validação, navegação | 20 FXML com CSS; todas as listas com busca ao vivo, filtros e ações; menu lateral |
| ≥ 4 entidades, 1:N, **herança mapeada** | 9 classes de entidade (7 tabelas); Categoria–Produto, Venda–ItemVenda (cascade), Cliente/Profissional/Serviço–Agendamento; `@Inheritance(SINGLE_TABLE)` |
| CRUD completo | clientes, profissionais, categorias, produtos, serviços, agendamentos; registro e consulta de vendas |
| ≥ 2 JPQL gerando relatório útil | tela de Relatório de vendas + 3 PDFs (agenda do dia, produtos em alerta, relatório de vendas) |
| Banco embarcado, executável, backup | H2, `jpackage`, botão + tarefa agendada |
| LGPD | só dados necessários; nada real no Git (`.gitignore` ignora backups e `database.properties` externo); backups e logs só na máquina da parceira |

Documentação: [requisitos e casos de uso](docs/requisitos.md) · [manual do usuário](docs/manual-usuario.md) ·
[diagrama de classes](docs/diagrama-classes.png)

## 11. Autores e licença

**[EQUIPE]** Nomes e matrículas dos integrantes.
Professor responsável: Daniel Corrêa da Silva — UNIFAN, Engenharia de Software, 4º período.

Licença MIT — uso livre pela parceira e pela comunidade.
