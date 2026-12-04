package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import bo.LeilaoBO;
import connection.Conexao;
import dto.FornecedorDTO;
import dto.LoteGsaDTO;
import dto.LoteImportacaoDTO;
import dto.ParticipanteDTO;
import dto.TipoItemDTO;

/**
 * Persiste lotes vindos da GSA Auctions API nas tabelas do sistema Casa do
 * Leão.
 *
 * <p>
 * <b>Papel no sistema:</b> Recebe lotes convertidos por
 * {@link ConversorLoteGsaService} e grava item, compra, leilão e venda no
 * MySQL, permitindo que os dados externos entrem nas movimentações, consultas
 * por UF, lucros/perdas e gráficos.
 * </p>
 */
public class ImportadorGsaService {

	private final ConversorLoteGsaService conversor = new ConversorLoteGsaService();

	/** Importa um lote individual escolhido da GSA como leilão aberto no banco. */
	public boolean importarLoteAvulso(LeilaoBO bo, LoteGsaDTO lote, int tipoId, Integer fornecedorIdOpcional)
			throws Exception {
		LoteImportacaoDTO dto = conversor.paraCadastroAberto(lote, tipoId, fornecedorIdOpcional, bo.listarTiposItem(),
				bo.listarFornecedores());

		return bo.cadastrarItemCompraELeilao(dto.getNomeItem(), dto.getDescricao(), dto.getTipoId(),
				dto.getFornecedorId(), dto.getValorCusto(), dto.getDataCompra(), dto.getDataLeilao());
	}

	/**
	 * Importa lotes da GSA API (completando até 36 lotes com apoio se necessário) e
	 * registra compras, leilões e vendas ao longo dos 12 meses de 2026, com
	 * compradores sorteados entre os estados do Sul e Sudeste.
	 */
	public int importarLotesComoMovimentacao2026(LeilaoBO bo, List<LoteGsaDTO> lotesApi) throws Exception {
		List<FornecedorDTO> fornecedores = bo.listarFornecedores();
		List<TipoItemDTO> tipos = bo.listarTiposItem();
		List<ParticipanteDTO> participantes = bo.listarParticipantes();

		if (fornecedores.isEmpty() || tipos.isEmpty() || participantes.isEmpty()) {
			throw new IllegalStateException("Cadastre fornecedores, tipos de item e participantes antes de importar.");
		}

		List<LoteGsaDTO> lotes = completarAteTrintaESeis(lotesApi);
		int[] ordemMeses = { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 1, 2, 3, 4,
				5, 6, 7, 8, 9, 10, 11, 12 };

		int processados = 0;
		for (int i = 0; i < lotes.size(); i++) {
			LoteImportacaoDTO dto = conversor.paraMovimentacaoComData(lotes.get(i), i,
					ordemMeses[i % ordemMeses.length], tipos, fornecedores, participantes);

			boolean cadastrou = bo.cadastrarItemCompraELeilao(dto.getNomeItem(), dto.getDescricao(), dto.getTipoId(),
					dto.getFornecedorId(), dto.getValorCusto(), dto.getDataCompra(), dto.getDataLeilao());
			if (!cadastrou) {
				continue;
			}

			int leilaoId = descobrirUltimoLeilaoId();
			if (leilaoId <= 0) {
				continue;
			}

			if ("VENDIDO".equals(dto.getStatusFinal()) && dto.getValorVenda() != null
					&& dto.getParticipanteId() != null) {
				bo.registrarVendaLeilao(leilaoId, dto.getParticipanteId(), dto.getValorVenda(), dto.getDataVenda());
			} else if ("NAO_VENDIDO".equals(dto.getStatusFinal())) {
				atualizarStatusLeilao(leilaoId, "NAO_VENDIDO");
			}
			processados++;
		}
		return processados;
	}

	private List<LoteGsaDTO> completarAteTrintaESeis(List<LoteGsaDTO> lotesApi) {
		List<LoteGsaDTO> lista = new ArrayList<>(lotesApi);
		String[] nomesApoio = { "Pickup Truck Utility", "Diesel Generator", "Rack Server", "Forklift",
				"Hydraulic Tools", "Office Desk Set", "Air Compressor", "Survey Equipment", "Laptop Workstation",
				"Water Pump", "Power Transformer", "Radio Lot" };
		int idx = 0;
		while (lista.size() < 36) {
			lista.add(new LoteGsaDTO("GSA-" + (400 + lista.size()), nomesApoio[idx % nomesApoio.length], "Chicago",
					"IL", "2026-01-01", "2026-12-31", 180.0 + (lista.size() * 25.0)));
			idx++;
		}
		return lista;
	}

	private int descobrirUltimoLeilaoId() throws Exception {
		String sql = "SELECT MAX(id) AS ultimo_id FROM leilao";
		try (Connection conn = Conexao.conectar();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			if (rs.next()) {
				return rs.getInt("ultimo_id");
			}
		}
		return -1;
	}

	private void atualizarStatusLeilao(int leilaoId, String novoStatus) throws Exception {
		String sql = "UPDATE leilao SET status = ? WHERE id = ?";
		try (Connection conn = Conexao.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, novoStatus);
			ps.setInt(2, leilaoId);
			ps.executeUpdate();
		}
	}
}