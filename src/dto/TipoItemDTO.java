package dto;

public class TipoItemDTO {
	private int id;
	private String nome;

	public TipoItemDTO(int id, String nome) {
		this.id = id;
		this.nome = nome;
	}

	public int getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	@Override
	public String toString() {
		return "[" + id + "] " + nome;
	}
}