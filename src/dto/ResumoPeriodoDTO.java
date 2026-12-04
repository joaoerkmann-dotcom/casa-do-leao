package dto;

public class ResumoPeriodoDTO {
	private String rotuloPeriodo;
	private double faturamento;
	private double custoItensVendidos;
	private double lucroOuPerda;

	public ResumoPeriodoDTO(String rotuloPeriodo, double faturamento, double custoItensVendidos, double lucroOuPerda) {
		this.rotuloPeriodo = rotuloPeriodo;
		this.faturamento = faturamento;
		this.custoItensVendidos = custoItensVendidos;
		this.lucroOuPerda = lucroOuPerda;
	}

	public String getRotuloPeriodo() {
		return rotuloPeriodo;
	}

	public double getFaturamento() {
		return faturamento;
	}

	public double getCustoItensVendidos() {
		return custoItensVendidos;
	}

	public double getLucroOuPerda() {
		return lucroOuPerda;
	}

	@Override
	public String toString() {
		String status = (lucroOuPerda >= 0) ? "LUCRO" : "PERDA";
		return String.format(
				"Período %s -> Faturamento: R$ %.2f | Custo Itens Vendidos: R$ %.2f | Resultado: R$ %.2f (%s)",
				rotuloPeriodo, faturamento, custoItensVendidos, lucroOuPerda, status);
	}
}