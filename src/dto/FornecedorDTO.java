package dto;

public class FornecedorDTO {
	private int id;
	private String nome;
	private String uf;

	public FornecedorDTO(int id, String nome, String uf) {
		this.id = id;
		this.nome = nome;
		this.uf = uf;
	}

	public int getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getUf() {
		return uf;
	}

	@Override
	public String toString() {
		return String.format("[%d] %s (UF: %s)", id, nome, uf);
	}
}