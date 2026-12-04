# Sistema Casa do Leão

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
```text
Casa_Leao/
├── docs/                   # Documentação e diagramas do sistema
├── src/
│   ├── bo/                 # Regras de negócio e orquestração (LeilaoBO)
│   ├── connection/         # Configuração de conexão JDBC com MySQL (Conexao)
│   ├── dao/                # Acesso a dados e consultas SQL (LeilaoDAO)
│   ├── dto/                # Objetos de transferência de dados
│   ├── enums/              # Enumerações de domínio (StatusLeilao, TipoGrafico)
│   ├── interfaces/         # Contratos de repositório e serviços externos
│   ├── main/               # Ponto de entrada e fluxos de interação no console
│   ├── service/            # Serviços especializados (GSA API, tradução, importação e gráficos)
│   └── util/               # Utilitários de leitura e validação no console
├── .gitignore
└── README.md

classDiagram
    class PrincipalCasaDoLeao {
        +main(args : String[]) void
    }

    class FluxoOperacoesLote {
        +gerenciarLotes(bo : LeilaoBO) void
    }

    class FluxoConsultas {
        +consultarDados(bo : LeilaoBO) void
    }

    class FluxoGraficosGsa {
        +gerarGrafico(bo : LeilaoBO, exportador : ExportadorGoogleChartsService) void
        +consultarGsaXml(bo : LeilaoBO) void
    }

    class LeilaoBO {
        -repositorio : IRepositorioLeilao
        -servicoExterno : IServicoConsultaExterno
        -importadorGsa : ImportadorGsaService
        -preenchedorHistorico : PreenchimentoHistoricoGsaService
        +cadastrarItemCompraELeilao(...) boolean
        +registrarVendaLeilao(...) boolean
        +excluirItemCompleto(itemId : int) boolean
        +importarLoteGsaParaSistema(...) boolean
        +preencherMovimentacaoComGsa() int
    }

    class IRepositorioLeilao {
        <<interface>>
    }

    class IServicoConsultaExterno {
        <<interface>>
    }

    class LeilaoDAO {
        +conectar() Connection
    }

    class GsaAuctionsApiService {
        -extrator : ExtratorLotesGsa
        -parser : ParserXmlGsa
        +buscarLotesEstruturados(apiKey : String, limite : int) List~LoteGsaDTO~
    }

    class ImportadorGsaService {
        -conversor : ConversorLoteGsaService
        +importarLoteAvulso(...) boolean
        +importarLotesComoMovimentacao2026(...) int
    }

    class ConversorLoteGsaService {
        -tradutor : TradutorLoteGsaService
        -random : Random
        +paraCadastroAberto(...) LoteImportacaoDTO
        +paraMovimentacaoComData(...) LoteImportacaoDTO
    }

    class TradutorLoteGsaService {
        +traduzirEPadronizar(nomeBruto : String) String
    }

    class PreenchimentoHistoricoGsaService {
        +preencherMesesFaltantes2026(...) int
    }

    class ExportadorGoogleChartsService {
        -montador : MontadorDadosGrafico
        -gerador : GeradorGraficoService
        -desenhador : DesenhadorGrafico
        +exportarHtml(...) String
    }

    PrincipalCasaDoLeao --> FluxoOperacoesLote
    PrincipalCasaDoLeao --> FluxoConsultas
    PrincipalCasaDoLeao --> FluxoGraficosGsa
    PrincipalCasaDoLeao --> LeilaoBO
    PrincipalCasaDoLeao --> ExportadorGoogleChartsService

    FluxoOperacoesLote --> LeilaoBO
    FluxoConsultas --> LeilaoBO
    FluxoGraficosGsa --> LeilaoBO
    FluxoGraficosGsa --> ExportadorGoogleChartsService

    LeilaoBO --> IRepositorioLeilao
    LeilaoBO --> IServicoConsultaExterno
    LeilaoBO --> ImportadorGsaService
    LeilaoBO --> PreenchimentoHistoricoGsaService

    LeilaoDAO ..|> IRepositorioLeilao
    GsaAuctionsApiService ..|> IServicoConsultaExterno

    ImportadorGsaService --> ConversorLoteGsaService
    ConversorLoteGsaService --> TradutorLoteGsaService
    
    ![Diagrama de Classes](docs/diagrama-classes.png)
=======
![(diagrama)](/docs/diagrama-classes.png)
>>>>>>> 72d66cd4fcea2425a9d5e85b8aba0ac40b90e124
