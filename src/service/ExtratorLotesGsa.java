package service;

import java.util.ArrayList;
import java.util.List;
import dto.LoteGsaDTO;

public class ExtratorLotesGsa {

	/**
	 * Extrai uma lista de LoteGsaDTO a partir de tags XML ou pares textuais
	 * "chave":"valor".
	 */
	public List<LoteGsaDTO> extrairLotes(String conteudo, int limite) {
		List<LoteGsaDTO> lotes = new ArrayList<>();
		if (conteudo == null || conteudo.trim().isEmpty()) {
			return lotes;
		}

		int pos = 0;
		while (lotes.size() < limite) {
			int idxNome = conteudo.indexOf("\"itemName\":", pos);
			if (idxNome == -1) {
				idxNome = conteudo.toLowerCase().indexOf("<itemname>", pos);
				if (idxNome == -1)
					break;
			}

			int inicioBloco = Math.max(pos, idxNome - 260);
			int prox = conteudo.indexOf("\"itemName\":", idxNome + 11);
			int fimBloco = (prox != -1) ? prox : conteudo.length();
			String bloco = conteudo.substring(inicioBloco, fimBloco);

			String lote = lerValor(bloco, "lotNo");
			String nome = limparTexto(lerValor(bloco, "itemName"));
			String cidade = lerValor(bloco, "propertyCity");
			String estado = lerValor(bloco, "propertyState");
			String inicio = lerValor(bloco, "aucStartDt");
			String fim = lerValor(bloco, "aucEndDt");
			double ref = parseDoubleSeguro(lerValor(bloco, "aucIncrement"));

			if (lote.isEmpty())
				lote = "-";
			if (nome.isEmpty())
				nome = "Item GSA";
			if (cidade.isEmpty())
				cidade = "N/D";
			if (estado.isEmpty())
				estado = "N/D";
			if (inicio.isEmpty())
				inicio = "-";
			if (fim.isEmpty())
				fim = "-";

			lotes.add(new LoteGsaDTO(lote, nome, cidade, estado, inicio, fim, ref));
			pos = fimBloco;
		}
		return lotes;
	}

	private String lerValor(String bloco, String chave) {
		// Tenta formato XML <chave>valor</chave>
		String abreXml = "<" + chave + ">";
		String fechaXml = "</" + chave + ">";
		int x1 = bloco.toLowerCase().indexOf(abreXml.toLowerCase());
		if (x1 != -1) {
			int x2 = bloco.toLowerCase().indexOf(fechaXml.toLowerCase(), x1 + abreXml.length());
			if (x2 != -1) {
				return bloco.substring(x1 + abreXml.length(), x2).trim();
			}
		}

		// Tenta formato textual "chave":"valor"
		String marcador = "\"" + chave + "\":\"";
		int i1 = bloco.indexOf(marcador);
		if (i1 != -1) {
			int ini = i1 + marcador.length();
			int i2 = bloco.indexOf("\"", ini);
			if (i2 != -1) {
				return bloco.substring(ini, i2).trim();
			}
		}
		return "";
	}

	private double parseDoubleSeguro(String texto) {
		if (texto == null || texto.trim().isEmpty() || texto.equalsIgnoreCase("null")) {
			return 100.0;
		}
		try {
			return Double.parseDouble(texto.trim());
		} catch (NumberFormatException e) {
			return 100.0;
		}
	}

	private String limparTexto(String texto) {
		return texto.replaceAll("<[^>]*>", " ").replace("&", "&").replace("'", "'").replaceAll("\\s+", " ").trim();
	}
}