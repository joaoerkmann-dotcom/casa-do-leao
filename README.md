#  Casa do Leão

Sistema de gestão de leilões, compras, vendas e análise financeira desenvolvido em Java com persistência em MySQL, integração com a API externa **GSA Auctions (XML)** e exportação de gráficos gerenciais via **Google Charts**.

---

## Funcionalidades Principais

- **Gestão de Lotes e Movimentações:**
  - Cadastro manual de itens, compras e leilões.
  - Registro de vendas concluídas com cálculo automático de lucro ou prejuízo.
  - Exclusão completa de itens e seus registros vinculados.
- **Integração com GSA Auctions API (XML):**
  - Consulta de lotes reais via API externa (com suporte a `DEMO_KEY` ou chave própria).
  - Extração, parsing XML, tradução e padronização de títulos para português (`TradutorLoteGsaService`).
  - Importação de lote individual ou preenchimento histórico distribuído ao longo de 2026 com alocação regional de compradores.
- **Consultas e Relatórios Financeiros:**
  - Listagem detalhada de vendas (item, categoria, fornecedor, comprador, datas, custo, valor de venda e resultado).
  - Filtro de vendas por UF do comprador nas regiões Sul e Sudeste (`SC`, `SP`, `PR`, `RS`, `MG`, `RJ`, `ES`).
  - Resumos financeiros por ano/mês e consulta de cadastros (fornecedores, compradores e tipos de item).
- **Gráficos Gerenciais (Google Charts):**
  - Exportação de relatórios visuais interativos em HTML utilizando a biblioteca Google Charts.

---

## Arquitetura do Projeto

O sistema segue uma organização em camadas dentro de `src/`:

<<<<<<< HEAD

[(diagrama)](/docs/diagrama-classes.png)
