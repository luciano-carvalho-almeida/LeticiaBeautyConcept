# Consultas JPQL — Letícia Beauty Concept

As consultas usam **JPQL** (Jakarta Persistence Query Language): são escritas sobre as **classes**
e **atributos** Java (`Agendamento`, `a.dataHora`) e não sobre tabelas. O Hibernate converte cada uma
para SQL do PostgreSQL.

## Consultas principais (requisito: pelo menos duas)

### 1. Produtos com estoque baixo — Dashboard e filtro "Só alertas"
`ProdutoRepository.listarEstoqueBaixo()`
```sql
select p from Produto p
where p.quantidadeEstoque <= p.estoqueMinimo
order by p.quantidadeEstoque
```

### 2. Agenda por período e status — tela Agendamentos
`AgendamentoRepository.listar(inicio, fim, status)`
```sql
select a from Agendamento a
where a.dataHora >= :ini and a.dataHora < :fim
  [and a.status = :status]
order by a.dataHora
```

### 3. Verificação de conflito de horário — regra "não agendar o mesmo profissional duas vezes"
`AgendamentoRepository.listarAtivosDoProfissional(profissionalId, dia)`
```sql
select a from Agendamento a
where a.profissional.id = :prof and a.status = :status
  and a.dataHora >= :ini and a.dataHora < :fim
```
O resultado é usado por `Agendamento.conflitaCom()` para impedir sobreposição e para listar só os horários livres.

### 4. Pesquisa de clientes por nome ou CPF — tela Clientes
`PessoaRepositorio.pesquisar(texto)` (genérica: serve para Cliente e Profissional)
```sql
select p from Cliente p
where lower(p.nome) like :nome or p.cpf like :cpf
order by p.nome
```

### 5. Produtos por nome/marca e categoria — tela Produtos
`ProdutoRepository.pesquisar(texto, categoria)`
```sql
select p from Produto p
where 1 = 1
  [and (lower(p.nome) like :texto or lower(p.marca) like :texto)]
  [and p.categoria.id = :categoria]
order by p.nome
```

### 6. Próximos agendamentos — Dashboard
`AgendamentoRepository.listarProximos(limite)`
```sql
select a from Agendamento a
where a.status = :status and a.dataHora >= :agora
order by a.dataHora
```

## Consultas usadas nos relatórios em PDF

### 7. Produtos a vencer (próximos 30 dias, sem os já vencidos) — PDF "Produtos em alerta"
`ProdutoRepository.listarProximosDoVencimento(dias)`
```sql
select p from Produto p
where p.dataValidade is not null
  and p.dataValidade >= :hoje
  and p.dataValidade <= :limite
order by p.dataValidade
```

### 8. Produtos vencidos — PDF "Produtos em alerta"
`ProdutoRepository.listarVencidos()`
```sql
select p from Produto p
where p.dataValidade is not null and p.dataValidade < :hoje
order by p.dataValidade
```

### 9. Vendas do período (com cliente e itens) — tela Vendas e PDF "Vendas"
`VendaRepository.listarPorPeriodo(inicio, fim)`
```sql
select distinct v from Venda v
left join fetch v.cliente
left join fetch v.itens i
left join fetch i.produto
where v.dataHora >= :ini and v.dataHora < :fim
order by v.dataHora desc
```

### 10. Produtos mais vendidos (agregação) — PDF "Vendas"
`VendaRepository.produtosMaisVendidos(inicio, fim)`
```sql
select p.nome, sum(i.quantidade), sum(i.precoUnitario * i.quantidade)
from ItemVenda i join i.produto p join i.venda v
where v.dataHora >= :ini and v.dataHora < :fim
group by p.nome
order by sum(i.quantidade) desc
```

### 11. Faturamento do mês — Dashboard
`VendaRepository.faturamentoNoPeriodo(inicio, fim)`
```sql
select sum(v.total) from Venda v where v.dataHora >= :ini and v.dataHora < :fim
```

## Relatório de vendas (tela "Relatório de vendas" e PDF)

### 12. Totais do período
`VendaRepository.totaisDoPeriodo` → faturamento, nº de vendas e descontos (ticket médio = faturamento ÷ vendas)
```sql
select count(v), sum(v.total), sum(v.desconto)
from Venda v
where v.dataHora >= :ini and v.dataHora < :fim
```

### 13. Itens vendidos
`VendaRepository.itensVendidos`
```sql
select sum(i.quantidade) from ItemVenda i join i.venda v
where v.dataHora >= :ini and v.dataHora < :fim
```

### 14. Por forma de pagamento
`VendaRepository.porFormaPagamento`
```sql
select v.formaPagamento, count(v), sum(v.total)
from Venda v
where v.dataHora >= :ini and v.dataHora < :fim
group by v.formaPagamento
order by sum(v.total) desc
```

### 15. Melhores clientes
`VendaRepository.melhoresClientes` (10 primeiros)
```sql
select c.nome, count(v), sum(v.total)
from Venda v join v.cliente c
where v.dataHora >= :ini and v.dataHora < :fim
group by c.nome
order by sum(v.total) desc
```

As **vendas por dia** usam a consulta 9 e são somadas em Java (`VendaService.agruparPorDia`);
os **produtos mais vendidos** usam a consulta 10.

### 16. Histórico do cliente
`VendaRepository.listarPorCliente` e `AgendamentoRepository.listarPorCliente`
```sql
select distinct v from Venda v left join fetch v.cliente left join fetch v.itens i
left join fetch i.produto where v.cliente.id = :id order by v.dataHora desc

select a from Agendamento a where a.cliente.id = :id order by a.dataHora desc
```

O PDF **Produtos em alerta** (botão no Dashboard) usa as consultas 1, 7 e 8.
O PDF **Vendas** (botão na tela Vendas) usa as consultas 9 e 10.
O PDF **Agenda do dia** (botão "Imprimir agenda" em Agendamentos) usa a consulta 2.

## Consultas de apoio às regras de negócio

| Regra | Consulta |
|---|---|
| CPF duplicado (clientes e profissionais) | `select count(p) from Pessoa p where p.cpf = :cpf and p.id <> :id` |
| Não excluir cliente com agendamentos | `select count(a) from Agendamento a where a.cliente.id = :id` |
| Não excluir categoria com produtos | `select count(p) from Produto p where p.categoria.id = :id` |
| Não excluir serviço com agendamentos | `select count(a) from Agendamento a where a.servico.id = :id` |
| Indicadores do Dashboard | `select count(e) from Cliente e`, `select count(s) from Servico s where s.ativo = true`... |
