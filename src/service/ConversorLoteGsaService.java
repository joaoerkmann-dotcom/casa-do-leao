package service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import dto.FornecedorDTO;
import dto.LoteGsaDTO;
import dto.LoteImportacaoDTO;
import dto.ParticipanteDTO;
import dto.TipoItemDTO;

/**
 * Converte lotes extraídos da GSA Auctions API em estruturas prontas para o
 * banco.
 *
 * <p>
 * <b>Papel no sistema:</b> Traduz os campos de {@link LoteGsaDTO} para o
 * domínio do sistema Casa do Leão, delega a tradução e padronização dos nomes
 * para {@link TradutorLoteGsaService}, infere a categoria {@code tipo_item}
 * mais coerente e sorteia compradores de forma aleatória entre os participantes
 * cadastrados para distribuir os lotes importados entre os estados do Sul e
 * Sudeste.
 * </p>
 */
public class ConversorLoteGsaService {

	private final TradutorLoteGsaService tradutor = new TradutorLoteGsaService();
	private final Random random = new Random();

	/**
	 * Converte um lote da GSA para cadastro em aberto ({@code EM_LEILAO}) no
	 * sistema.
	 */
	public LoteImportacaoDTO paraCadastroAberto(LoteGsaDTO lote, int tipoIdEscolhido, Integer fornecedorIdOpcional,
			List<TipoItemDTO> tipos, List<FornecedorDTO> fornecedores) {

		if (lote == null) {
			throw new IllegalArgumentException("Lote da GSA inválido.");
		}
		if (tipos.isEmpty() || fornecedores.isEmpty()) {
			throw new IllegalStateException("É necessário ter ao menos um tipo de item e um fornecedor cadastrados.");
		}

		int tipoId = (tipoIdEscolhido > 0) ? resolverTipoId(tipos, tipoIdEscolhido)
				: inferirTipoPorNome(lote.getNomeItem(), tipos, 0);
		int fornecedorId = resolverFornecedorId(fornecedores, fornecedorIdOpcional);

		String titulo = tradutor.traduzirEPadronizar(lote.getNomeItem());
		String descricao = "Lote GSA " + lote.getLote() + " (" + lote.getCidade() + "-" + lote.getEstado()
				+ ") | Janela: " + lote.getDataInicio() + " a " + lote.getDataFim();

		double custo = calcularCustoEstimado(lote.getValorReferencia(), 14.0, 1200.0);
		LocalDate hoje = LocalDate.now();

		return new LoteImportacaoDTO(titulo, descricao, tipoId, fornecedorId, null, custo, null, hoje, hoje.plusDays(7),
				null, "EM_LEILAO");
	}

	/**
	 * Converte um lote da GSA em um registro completo com datas de compra, leilão e
	 * venda, sorteando o comprador de forma aleatória entre os participantes
	 * disponíveis.
	 */
	public LoteImportacaoDTO paraMovimentacaoComData(LoteGsaDTO lote, int indice, int mes, List<TipoItemDTO> tipos,
			List<FornecedorDTO> fornecedores, List<ParticipanteDTO> participantes) {

		int tipoId = inferirTipoPorNome(lote.getNomeItem(), tipos, indice);
		int fornecedorId = fornecedores.get(indice % fornecedores.size()).getId();
		int participanteId = sortearParticipanteId(participantes);

		LocalDate dataCompra = LocalDate.of(2026, mes, 5);
		LocalDate dataLeilao = LocalDate.of(2026, mes, 20);
		LocalDate dataVenda = dataLeilao.plusDays(2);

		String titulo = tradutor.traduzirEPadronizar(lote.getNomeItem());
		String descricao = "Lote GSA " + lote.getLote() + " (" + lote.getCidade() + "-" + lote.getEstado() + ")";
		double custo = calcularCustoEstimado(lote.getValorReferencia(), 18.0, 1800.0);

		if (indice % 7 == 5) {
			return new LoteImportacaoDTO(titulo, descricao, tipoId, fornecedorId, null, custo, null, dataCompra,
					dataLeilao, null, "EM_LEILAO");
		}

		if (indice % 10 == 8) {
			return new LoteImportacaoDTO(titulo, descricao, tipoId, fornecedorId, null, custo, null, dataCompra,
					dataLeilao, null, "NAO_VENDIDO");
		}

		double multiplicador = (indice % 5 == 2) ? 0.92 : 1.32;
		double valorVenda = Math.round(custo * multiplicador * 100.0) / 100.0;

		return new LoteImportacaoDTO(titulo, descricao, tipoId, fornecedorId, participanteId, custo, valorVenda,
				dataCompra, dataLeilao, dataVenda, "VENDIDO");
	}

	private int sortearParticipanteId(List<ParticipanteDTO> participantes) {
		return participantes.get(random.nextInt(participantes.size())).getId();
	}

	/**
	 * Infere a categoria mais coerente a partir de palavras-chave do nome do item.
	 */
	private int inferirTipoPorNome(String nomeItem, List<TipoItemDTO> tipos, int fallbackIndice) {
		String upper = (nomeItem == null) ? "" : nomeItem.toUpperCase(Locale.ROOT);
		String categoriaAlvo = null;

		if (contemAlgum(upper, "COMPUTER", "MONITOR", "PRINTER", "TABLET", "LAPTOP", "NOTEBOOK", "SERVER", "RADIO",
				"CAMERA", "PROJECTOR")) {
			categoriaAlvo = "Eletrônicos";
		} else if (contemAlgum(upper, "TRUCK", "CAR", "VEHICLE", "LOADER", "TRACTOR", "TRAILER", "BOAT", "BEECHCRAFT",
				"AIRCRAFT", "VAN", "SUV")) {
			categoriaAlvo = "Veículos";
		} else if (contemAlgum(upper, "DESK", "CHAIR", "TABLE", "CABINET", "SOFA", "FURNITURE", "BOOKCASE")) {
			categoriaAlvo = "Móveis";
		} else if (contemAlgum(upper, "TOOL", "GENERATOR", "COMPRESSOR", "SAW", "DRILL", "PUMP", "WRENCH",
				"FORKLIFT")) {
			categoriaAlvo = "Ferramentas";
		} else if (contemAlgum(upper, "REFRIGERATOR", "FREEZER", "WASHER", "DRYER", "OVEN", "MICROWAVE")) {
			categoriaAlvo = "Eletrodomésticos";
		} else if (contemAlgum(upper, "PIANO", "GUITAR", "VIOLIN", "DRUM", "TRUMPET")) {
			categoriaAlvo = "Instrumentos Musicais";
		}

		if (categoriaAlvo != null) {
			for (TipoItemDTO t : tipos) {
				if (t.getNome().equalsIgnoreCase(categoriaAlvo)) {
					return t.getId();
				}
			}
		}
		return tipos.get(fallbackIndice % tipos.size()).getId();
	}

	private boolean contemAlgum(String texto, String... termos) {
		for (String termo : termos) {
			if (texto.contains(termo)) {
				return true;
			}
		}
		return false;
	}

	private double calcularCustoEstimado(double valorReferencia, double fator, double minimo) {
		double base = (valorReferencia > 0) ? valorReferencia * fator : minimo;
		return Math.max(minimo, Math.round(base * 100.0) / 100.0);
	}

	private int resolverFornecedorId(List<FornecedorDTO> fornecedores, Integer opcional) {
		if (opcional != null) {
			for (FornecedorDTO f : fornecedores) {
				if (f.getId() == opcional) {
					return f.getId();
				}
			}
		}
		return fornecedores.get(0).getId();
	}

	private int resolverTipoId(List<TipoItemDTO> tipos, int tipoId) {
		for (TipoItemDTO t : tipos) {
			if (t.getId() == tipoId) {
				return t.getId();
			}
		}
		return tipos.get(0).getId();
	}
}