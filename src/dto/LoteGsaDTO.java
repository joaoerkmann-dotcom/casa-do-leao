package dto;

public class LoteGsaDTO {
	private String lote;
	private String nomeItem;
	private String cidade;
	private String estado;
	private String dataInicio;
	private String dataFim;
	private double valorReferencia;

	public LoteGsaDTO(String lote, String nomeItem, String cidade, String estado, String dataInicio, String dataFim,
			double valorReferencia) {
		this.lote = lote;
		this.nomeItem = nomeItem;
		this.cidade = cidade;
		this.estado = estado;
		this.dataInicio = dataInicio;
		this.dataFim = dataFim;
		this.valorReferencia = valorReferencia;
	}

	public String getLote() {
		return lote;
	}

	public String getNomeItem() {
		return nomeItem;
	}

	public String getCidade() {
		return cidade;
	}

	public String getEstado() {
		return estado;
	}

	public String getDataInicio() {
		return dataInicio;
	}

	public String getDataFim() {
		return dataFim;
	}

	public double getValorReferencia() {
		return valorReferencia;
	}

	@Override
	public String toString() {
		return String.format("[Lote %s] %s | %s-%s | Período: %s a %s | Ref.: US$ %.2f", lote, nomeItem, cidade, estado,
				dataInicio, dataFim, valorReferencia);
	}
}