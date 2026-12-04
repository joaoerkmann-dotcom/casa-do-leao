package dto;

public class EstadoDTO {
	private String uf;
	private String nome;
	private String regiao;

	public EstadoDTO(String uf, String nome, String regiao) {
		this.uf = uf;
		this.nome = nome;
		this.regiao = regiao;
	}

	public String getUf() {
		return uf;
	}

	public String getNome() {
		return nome;
	}

	public String getRegiao() {
		return regiao;
	}

	@Override
	public String toString() {
		return uf + " - " + nome + " (" + regiao + ")";
	}
}