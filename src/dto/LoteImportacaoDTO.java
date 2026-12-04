package dto;

import java.time.LocalDate;

/**
 * Representa um lote pronto para ser persistido no MySQL a partir da GSA
 * Auctions API.
 *
 * <p>
 * <b>Papel no sistema:</b> Transporta os dados convertidos de um lote externo
 * (título, descrição, tipo, fornecedor, comprador, custos, valores e datas)
 * entre o conversor de lotes da GSA e a persistência do sistema Casa do Leão.
 * </p>
 */
public class LoteImportacaoDTO {
	private final String nomeItem;
	private final String descricao;
	private final int tipoId;
	private final int fornecedorId;
	private final Integer participanteId; // null se não houver venda registrada ainda
	private final double valorCusto;
	private final Double valorVenda; // null se ficar EM_LEILAO ou NAO_VENDIDO
	private final LocalDate dataCompra;
	private final LocalDate dataLeilao;
	private final LocalDate dataVenda;
	private final String statusFinal; // VENDIDO, EM_LEILAO ou NAO_VENDIDO

	public LoteImportacaoDTO(String nomeItem, String descricao, int tipoId, int fornecedorId, Integer participanteId,
			double valorCusto, Double valorVenda, LocalDate dataCompra, LocalDate dataLeilao, LocalDate dataVenda,
			String statusFinal) {
		this.nomeItem = nomeItem;
		this.descricao = descricao;
		this.tipoId = tipoId;
		this.fornecedorId = fornecedorId;
		this.participanteId = participanteId;
		this.valorCusto = valorCusto;
		this.valorVenda = valorVenda;
		this.dataCompra = dataCompra;
		this.dataLeilao = dataLeilao;
		this.dataVenda = dataVenda;
		this.statusFinal = statusFinal;
	}

	public String getNomeItem() {
		return nomeItem;
	}

	public String getDescricao() {
		return descricao;
	}

	public int getTipoId() {
		return tipoId;
	}

	public int getFornecedorId() {
		return fornecedorId;
	}

	public Integer getParticipanteId() {
		return participanteId;
	}

	public double getValorCusto() {
		return valorCusto;
	}

	public Double getValorVenda() {
		return valorVenda;
	}

	public LocalDate getDataCompra() {
		return dataCompra;
	}

	public LocalDate getDataLeilao() {
		return dataLeilao;
	}

	public LocalDate getDataVenda() {
		return dataVenda;
	}

	public String getStatusFinal() {
		return statusFinal;
	}
}