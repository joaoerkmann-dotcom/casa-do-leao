package service;

public class ParserXmlGsa {

	private static final String[] TAGS_INICIO = { "<auction>", "<item>", "<record>", "<row>", "<lot>", "<result>" };
	private static final String[] TAGS_FIM = { "</auction>", "</item>", "</record>", "</row>", "</lot>", "</result>" };

	/**
	 * Resume registros tanto em formato XML com tags quanto em pares textuais
	 * "chave":"valor".
	 */
	public String resumirRegistros(String conteudo, int limiteItens) {
		if (conteudo == null || conteudo.trim().isEmpty()) {
			return "Resposta vazia da GSA Auctions API.";
		}

		if (temTagsXml(conteudo)) {
			return resumirPorTagsXml(conteudo, limiteItens);
		}
		return resumirPorCamposTextuais(conteudo, limiteItens);
	}

	private boolean temTagsXml(String texto) {
		String lower = texto.toLowerCase();
		for (String tag : TAGS_INICIO) {
			if (lower.contains(tag)) {
				return true;
			}
		}
		return false;
	}

	private String resumirPorTagsXml(String xml, int limiteItens) {
		StringBuilder sb = new StringBuilder("=== Resumo dos Leilões (GSA Auctions) ===\n");
		int encontrados = 0;
		int pos = 0;

		while (encontrados < limiteItens) {
			int inicio = -1;
			int tipoIdx = -1;
			for (int i = 0; i < TAGS_INICIO.length; i++) {
				int achou = indexOfIgnoreCase(xml, TAGS_INICIO[i], pos);
				if (achou != -1 && (inicio == -1 || achou < inicio)) {
					inicio = achou;
					tipoIdx = i;
				}
			}
			if (inicio == -1)
				break;

			int fim = indexOfIgnoreCase(xml, TAGS_FIM[tipoIdx], inicio);
			String bloco = (fim != -1) ? xml.substring(inicio, fim) : xml.substring(inicio);

			String lote = lerTag(bloco, "lotNo");
			String nomeItem = lerTag(bloco, "itemName");
			if (nomeItem.isEmpty())
				nomeItem = lerTag(bloco, "title");
			String cidade = lerTag(bloco, "propertyCity");
			String estado = lerTag(bloco, "propertyState");

			encontrados++;
			sb.append(formatarLinha(encontrados, lote, nomeItem, cidade, estado));
			pos = (fim != -1) ? fim : inicio + 10;
		}

		if (encontrados == 0) {
			sb.append("Nenhum registro localizado.\n");
		}
		return sb.toString();
	}

	private String resumirPorCamposTextuais(String texto, int limiteItens) {
		StringBuilder sb = new StringBuilder("=== Resumo dos Leilões (GSA Auctions) ===\n");
		int encontrados = 0;
		int pos = 0;

		while (encontrados < limiteItens) {
			int idxItem = texto.indexOf("\"itemName\":", pos);
			if (idxItem == -1)
				break;

			// Recua um pouco para pegar o lote do mesmo registro se existir
			int inicioBloco = Math.max(pos, idxItem - 220);
			int proximoItem = texto.indexOf("\"itemName\":", idxItem + 11);
			int fimBloco = (proximoItem != -1) ? proximoItem : texto.length();
			String bloco = texto.substring(inicioBloco, fimBloco);

			String lote = lerCampoAspas(bloco, "lotNo");
			String nomeItem = lerCampoAspas(bloco, "itemName");
			String cidade = lerCampoAspas(bloco, "propertyCity");
			String estado = lerCampoAspas(bloco, "propertyState");

			encontrados++;
			sb.append(formatarLinha(encontrados, lote, nomeItem, cidade, estado));
			pos = fimBloco;
		}

		if (encontrados == 0) {
			sb.append("Não foi possível localizar registros.\n");
		}
		return sb.toString();
	}

	private String formatarLinha(int num, String lote, String item, String cidade, String estado) {
		return num + ". " + (lote.isEmpty() ? "" : "[Lote " + lote + "] ")
				+ (item.isEmpty() ? "Sem título" : limparTexto(item)) + " | "
				+ (cidade.isEmpty() ? "N/D" : cidade.trim()) + " - " + (estado.isEmpty() ? "N/D" : estado.trim())
				+ "\n";
	}

	private String lerTag(String bloco, String tag) {
		String abre = "<" + tag + ">";
		String fecha = "</" + tag + ">";
		int i1 = indexOfIgnoreCase(bloco, abre, 0);
		if (i1 == -1)
			return "";
		int i2 = indexOfIgnoreCase(bloco, fecha, i1 + abre.length());
		if (i2 == -1)
			return "";
		return bloco.substring(i1 + abre.length(), i2).trim();
	}

	private String lerCampoAspas(String bloco, String chave) {
		String marcador = "\"" + chave + "\":\"";
		int i1 = bloco.indexOf(marcador);
		if (i1 == -1)
			return "";
		int inicioValor = i1 + marcador.length();
		int i2 = bloco.indexOf("\"", inicioValor);
		if (i2 == -1)
			return "";
		return bloco.substring(inicioValor, i2).trim();
	}

	private int indexOfIgnoreCase(String fonte, String alvo, int aPartirDe) {
		if (aPartirDe < 0 || aPartirDe >= fonte.length())
			return -1;
		return fonte.toLowerCase().indexOf(alvo.toLowerCase(), aPartirDe);
	}

	private String limparTexto(String texto) {
		return texto.replaceAll("<[^>]*>", " ").replace("&", "&").replace("'", "'").replaceAll("\\s+", " ").trim();
	}
}