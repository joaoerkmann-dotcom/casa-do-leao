package bo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import dto.EstadoDTO;
import dto.EstatisticaCategoriaDTO;
import dto.FornecedorDTO;
import dto.LoteGsaDTO;
import dto.ParticipanteDTO;
import dto.RegistroVendaDetalheDTO;
import dto.ResumoPeriodoDTO;
import dto.TipoItemDTO;
import interfaces.IRepositorioLeilao;
import interfaces.IServicoConsultaExterno;
import service.ExtratorLotesGsa;
import service.GsaAuctionsApiService;
import service.ImportadorGsaService;
import service.PreenchimentoHistoricoGsaService;

/**
 * Camada de regras de negócio (Business Object) do sistema Casa do Leão.
 *
 * <p>
 * <b>Papel no sistema:</b> Centraliza as validações de domínio (datas, valores,
 * UFs, identificadores) e coordena as operações entre os fluxos de interface
 * ({@code main}), a camada de persistência ({@link IRepositorioLeilao}) e os
 * serviços externos de integração com a GSA Auctions API
 * ({@link IServicoConsultaExterno}).
 * </p>
 */
public class LeilaoBO {
	private final IRepositorioLeilao repositorio;
	private final IServicoConsultaExterno servicoApi;
	private final ImportadorGsaService importadorGsa = new ImportadorGsaService();
	private final PreenchimentoHistoricoGsaService preenchimentoHistoricoGsa = new PreenchimentoHistoricoGsaService();

	/**
	 * Construtor que injeta o repositório de persistência e o serviço da API
	 * externa.
	 */
	public LeilaoBO(IRepositorioLeilao repositorio, IServicoConsultaExterno servicoApi) {
		this.repositorio = repositorio;
		this.servicoApi = servicoApi;
	}

	/** Lista todos os estados cadastrados (Sul e Sudeste). */
	public List<EstadoDTO> listarEstados() throws Exception {
		return repositorio.listarEstados();
	}

	/** Lista todos os tipos de item disponíveis. */
	public List<TipoItemDTO> listarTiposItem() throws Exception {
		return repositorio.listarTiposItem();
	}

	/** Lista todos os fornecedores cadastrados. */
	public List<FornecedorDTO> listarFornecedores() throws Exception {
		return repositorio.listarFornecedores();
	}

	/** Lista todos os participantes (compradores) cadastrados. */
	public List<ParticipanteDTO> listarParticipantes() throws Exception {
		return repositorio.listarParticipantes();
	}

	/** Lista os leilões atualmente em aberto (EM_LEILAO). */
	public List<String> listarLeiloesEmAberto() throws Exception {
		return repositorio.listarLeiloesEmAberto();
	}

	/**
	 * Lista todas as vendas detalhadas com fornecedor, comprador e resultado
	 * líquido.
	 */
	public List<RegistroVendaDetalheDTO> listarVendasDetalhadas() throws Exception {
		return repositorio.listarVendasDetalhadas();
	}

	/** Filtra vendas concluídas pela UF do comprador. */
	public List<RegistroVendaDetalheDTO> listarVendasPorUfComprador(String uf) throws Exception {
		if (uf == null || uf.trim().length() != 2) {
			throw new IllegalArgumentException("Informe uma sigla de UF válida (ex.: SC, SP).");
		}
		return repositorio.listarVendasPorUfComprador(uf.trim());
	}

	/** Filtra vendas concluídas por ano e opcionalmente por mês (1 a 12). */
	public List<RegistroVendaDetalheDTO> listarVendasPorPeriodo(int ano, Integer mes) throws Exception {
		if (ano < 2000 || ano > 2100) {
			throw new IllegalArgumentException("Ano inválido.");
		}
		if (mes != null && (mes < 1 || mes > 12)) {
			throw new IllegalArgumentException("Mês deve estar entre 1 e 12.");
		}
		return repositorio.listarVendasPorPeriodo(ano, mes);
	}

	/** Retorna o balanço financeiro consolidado por mês. */
	public List<ResumoPeriodoDTO> obterResumoPorMes() throws Exception {
		return repositorio.obterResumoPorMes();
	}

	/** Retorna o balanço financeiro consolidado por ano. */
	public List<ResumoPeriodoDTO> obterResumoPorAno() throws Exception {
		return repositorio.obterResumoPorAno();
	}

	/** Retorna o ranking de tipos de item mais vendidos. */
	public List<EstatisticaCategoriaDTO> obterRankingTiposVendidos() throws Exception {
		return repositorio.obterRankingTiposVendidos();
	}

	/** Retorna a sazonalidade de vendas por tipo de item e mês. */
	public List<EstatisticaCategoriaDTO> obterSazonalidadeTipoPorMes() throws Exception {
		return repositorio.obterSazonalidadeTipoPorMes();
	}

	/** Retorna o desempenho de faturamento e lucro por UF do comprador. */
	public List<EstatisticaCategoriaDTO> obterDesempenhoPorUf() throws Exception {
		return repositorio.obterDesempenhoPorUf();
	}

	/**
	 * Retorna os itens mais valiosos vendidos (opcionalmente filtrados por ano e
	 * mês).
	 */
	public List<EstatisticaCategoriaDTO> obterTopItensVendidos(Integer ano, Integer mes, int limite) throws Exception {
		return repositorio.obterTopItensVendidos(ano, mes, limite <= 0 ? 10 : limite);
	}

	/** Conta quantos leilões existem com o status informado. */
	public int contarLeiloesPorStatus(String status) throws Exception {
		return repositorio.contarLeiloesPorStatus(status);
	}

	/** Valida regras de negócio e cadastra item, compra e leilão. */
	public boolean cadastrarItemCompraELeilao(String nomeItem, String descricao, int tipoId, int fornecedorId,
			double valorCusto, LocalDate dataCompra, LocalDate dataLeilao) throws Exception {

		if (nomeItem == null || nomeItem.trim().isEmpty()) {
			throw new IllegalArgumentException("O nome do item é obrigatório.");
		}
		if (valorCusto <= 0) {
			throw new IllegalArgumentException("O valor de custo deve ser maior que zero.");
		}
		if (dataLeilao.isBefore(dataCompra)) {
			throw new IllegalArgumentException("A data do leilão não pode ser anterior à data da compra.");
		}

		return repositorio.cadastrarItemCompraELeilao(nomeItem.trim(), descricao == null ? "" : descricao.trim(),
				tipoId, fornecedorId, valorCusto, dataCompra, dataLeilao);
	}

	/** Valida dados e registra a venda de um leilão. */
	public boolean registrarVendaLeilao(int leilaoId, int participanteId, double valorFinal, LocalDate dataVenda)
			throws Exception {
		if (leilaoId <= 0 || participanteId <= 0) {
			throw new IllegalArgumentException("IDs de leilão e participante devem ser positivos.");
		}
		if (valorFinal <= 0) {
			throw new IllegalArgumentException("O valor final da venda deve ser maior que zero.");
		}
		return repositorio.registrarVendaLeilao(leilaoId, participanteId, valorFinal, dataVenda);
	}

	/** Exclui um item e os seus registos vinculados (venda, leilão e compra). */
	public boolean excluirItemCompleto(int itemId) throws Exception {
		if (itemId <= 0) {
			throw new IllegalArgumentException("ID do item inválido.");
		}
		return repositorio.excluirItemCompleto(itemId);
	}

	/** Busca dados brutos da GSA Auctions API em formato XML/texto. */
	public String consultarGsaXml(String apiKey) throws Exception {
		return servicoApi.buscarLeiloesGsaXml(apiKey);
	}

	/** Extrai um resumo textual legível a partir da resposta da GSA Auctions. */
	public String resumirGsaXml(String apiKey, int limite) throws Exception {
		String xml = servicoApi.buscarLeiloesGsaXml(apiKey);
		if (servicoApi instanceof GsaAuctionsApiService) {
			return ((GsaAuctionsApiService) servicoApi).resumirRespostaXml(xml, limite);
		}
		return xml;
	}

	/**
	 * Extrai objetos LoteGsaDTO a partir da resposta XML/textual da GSA API (sem
	 * JSON).
	 */
	public List<LoteGsaDTO> buscarLotesGsaEstruturados(String apiKey, int limite) throws Exception {
		String bruto = servicoApi.buscarLeiloesGsaXml(apiKey);
		return new ExtratorLotesGsa().extrairLotes(bruto, limite);
	}

	/**
	 * Importa um lote obtido da GSA Auctions API diretamente para o MySQL do
	 * sistema.
	 */
	/**
	 * Importa um lote obtido da GSA Auctions API diretamente para o MySQL do
	 * sistema.
	 */
	public boolean importarLoteGsaParaSistema(LoteGsaDTO lote, int tipoId, Integer fornecedorIdOpcional)
			throws Exception {
		return importadorGsa.importarLoteAvulso(this, lote, tipoId, fornecedorIdOpcional);
	}

	/**
	 * Preenche compras, leilões e vendas nos 12 meses de 2026 com apoio de dados da
	 * GSA.
	 */
	public int preencherMovimentacaoComGsa() throws Exception {
		List<LoteGsaDTO> lotesApi = new ArrayList<>();
		try {
			lotesApi = buscarLotesGsaEstruturados(null, 24);
		} catch (Exception ignored) {
		}
		return importadorGsa.importarLotesComoMovimentacao2026(this, lotesApi);
	}
}