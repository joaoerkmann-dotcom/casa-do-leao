package dto;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class RegistroVendaDetalheDTO {
	private String item;
	private String tipoItem;
	private String fornecedor;
	private String ufFornecedor;
	private String comprador;
	private String ufComprador;
	private LocalDate dataVenda;
	private double valorCusto;
	private double valorFinal;
	private double resultadoLiquido;

	public void setItem(String item) {
		this.item = item;
	}

	public void setTipoItem(String tipoItem) {
		this.tipoItem = tipoItem;
	}

	public void setFornecedor(String fornecedor) {
		this.fornecedor = fornecedor;
	}

	public void setUfFornecedor(String ufFornecedor) {
		this.ufFornecedor = ufFornecedor;
	}

	public void setComprador(String comprador) {
		this.comprador = comprador;
	}

	public void setUfComprador(String ufComprador) {
		this.ufComprador = ufComprador;
	}

	public void setDataVenda(LocalDate dataVenda) {
		this.dataVenda = dataVenda;
	}

	public void setValorCusto(double valorCusto) {
		this.valorCusto = valorCusto;
	}

	public void setValorFinal(double valorFinal) {
		this.valorFinal = valorFinal;
	}

	public void setResultadoLiquido(double resultadoLiquido) {
		this.resultadoLiquido = resultadoLiquido;
	}

	@Override
	public String toString() {
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		String dt = (dataVenda != null) ? dataVenda.format(fmt) : "-";
		String situacao = (resultadoLiquido >= 0) ? "LUCRO" : "PERDA";
		return String.format(
				"%s (%s) | Fornecedor: %s [%s] | Comprador: %s [%s] | Data: %s | Custo: R$ %.2f | Venda: R$ %.2f | Resultado: R$ %.2f (%s)",
				item, tipoItem, fornecedor, ufFornecedor, comprador, ufComprador, dt, valorCusto, valorFinal,
				resultadoLiquido, situacao);
	}
}