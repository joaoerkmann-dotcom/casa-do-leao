package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import bo.LeilaoBO;
import connection.Conexao;
import dto.FornecedorDTO;
import dto.LoteGsaDTO;
import dto.ParticipanteDTO;
import dto.TipoItemDTO;

/**
 * Popula compras, leilões e vendas usando lotes extraídos da GSA Auctions API.
 *
 * <p>
 * <b>Papel no sistema:</b> Garante movimentação contínua ao longo de 2026
 * (priorizando os meses 10, 11 e 12 e cobrindo os 12 meses), distribuída entre
 * estados do Sul e Sudeste, diferentes tipos de item e status de leilão
 * ({@code VENDIDO}, {@code EM_LEILAO} e {@code NAO_VENDIDO}) para alimentar
 * relatórios e gráficos do Casa do Leão sem uso de JSON.
 * </p>
 */
public class PreenchimentoHistoricoGsaService {

	/**
	 * Insere lotes a partir da resposta da GSA (com apoio caso venham menos de 24
	 * itens) e registra compras, leilões e vendas em datas de 2026.
	 */
	public int preencherMovimentacaoCompleta(LeilaoBO bo, List<LoteGsaDTO> lotesApi) throws Exception {
		List<FornecedorDTO> fornecedores = bo.listarFornecedores();
		List<TipoItemDTO> tipos = bo.listarTiposItem();
		List<ParticipanteDTO> participantes = bo.listarParticipantes();

		if (fornecedores.isEmpty() || tipos.isEmpty() || participantes.isEmpty()) {
			throw new IllegalStateException("Cadastre fornecedores, tipos de item e participantes antes de preencher.");
		}

		List<LoteGsaDTO> lotes = new ArrayList<>(lotesApi);
		String[] nomesApoio = { "Caminhonete Utilitária 4x4", "Gerador Diesel Industrial", "Servidor Rack Corporativo",
				"Empilhadeira Elétrica", "Conjunto Ferramentas Hidráulicas", "Mobiliário Executivo Completo",
				"Compressor de Ar Alta Pressão", "Equipamento de Topografia", "Notebook Estação Gráfica",
				"Bomba Hidráulica Submersa", "Transformador Trifásico", "Lote Rádios Comunicadores" };
		int idxApoio = 0;
		while (lotes.size() < 24) {
			lotes.add(new LoteGsaDTO("GSA-" + (200 + lotes.size()), nomesApoio[idxApoio % nomesApoio.length],
					"Springfield", "IL", "2026-01-01", "2026-12-31", 150.0 + (lotes.size() * 25.0)));
			idxApoio++;
		}

		int[] ordemMeses = { 10, 11, 12, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 1, 2, 3, 4, 5, 6, 7, 8, 9 };

		int inseridos = 0;
		for (int i = 0; i < lotes.size(); i++) {
			LoteGsaDTO lote = lotes.get(i);
			int mes = ordemMeses[i % ordemMeses.length];
			LocalDate dataCompra = LocalDate.of(2026, mes, 5);
			LocalDate dataLeilao = LocalDate.of(2026, mes, 20);

			int tipoId = tipos.get(i % tipos.size()).getId();
			int fornecedorId = fornecedores.get(i % fornecedores.size()).getId();
			int participanteId = participantes.get(i % participantes.size()).getId();

			String nome = "[GSA " + lote.getLote() + "] " + lote.getNomeItem();
			if (nome.length() > 120) {
				nome = nome.substring(0, 120);
			}
			String desc = "Importado GSA (" + lote.getCidade() + "-" + lote.getEstado() + ")";
			double custo = Math.max(1800.0, (lote.getValorReferencia() > 0 ? lote.getValorReferencia() : 140.0) * 18.0);

			if (!bo.cadastrarItemCompraELeilao(nome, desc, tipoId, fornecedorId, custo, dataCompra, dataLeilao)) {
				continue;
			}

			int leilaoId = descobrirUltimoLeilaoId();
			if (leilaoId <= 0) {
				continue;
			}

			if (i % 6 == 4) {
				// Mantém como EM_LEILAO
			} else if (i % 9 == 7) {
				atualizarStatusLeilao(leilaoId, "NAO_VENDIDO");
			} else {
				double multiplicador = (i % 5 == 1) ? 0.92 : 1.32;
				double valorVenda = Math.round(custo * multiplicador * 100.0) / 100.0;
				bo.registrarVendaLeilao(leilaoId, participanteId, valorVenda, dataLeilao.plusDays(2));
			}
			inseridos++;
		}
		return inseridos;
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