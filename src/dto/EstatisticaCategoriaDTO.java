package dto;

public class EstatisticaCategoriaDTO {
	private String categoria;
	private String subcategoria;
	private int quantidade;
	private double valorTotal;
	private double lucroTotal;

	public EstatisticaCategoriaDTO(String categoria, String subcategoria, int quantidade, double valorTotal,
			double lucroTotal) {
		this.categoria = categoria;
		this.subcategoria = subcategoria;
		this.quantidade = quantidade;
		this.valorTotal = valorTotal;
		this.lucroTotal = lucroTotal;
	}

	public String getCategoria() {
		return categoria;
	}

	public String getSubcategoria() {
		return subcategoria;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public double getValorTotal() {
		return valorTotal;
	}

	public double getLucroTotal() {
		return lucroTotal;
	}

	@Override
	public String toString() {
		String sub = (subcategoria == null || subcategoria.isEmpty()) ? "" : " (" + subcategoria + ")";
		return String.format("%s%s -> Qtd: %d | Faturamento: R$ %.2f | Lucro Líquido: R$ %.2f", categoria, sub,
				quantidade, valorTotal, lucroTotal);
	}
}