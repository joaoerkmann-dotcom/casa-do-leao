package service;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Traduz e padroniza nomes de lotes vindos da GSA Auctions API para o padrão do
 * sistema.
 *
 * <p>
 * <b>Papel no sistema:</b> Aplica um dicionário local de termos de
 * leilão/inventário (do inglês para o português, sem JSON e sem chamadas
 * externas extras) e formata os títulos de forma consistente com os itens
 * cadastrados no Casa do Leão.
 * </p>
 */
public class TradutorLoteGsaService {

	private static final Map<String, String> DICIONARIO_PT = criarDicionario();

	private static Map<String, String> criarDicionario() {
		Map<String, String> mapa = new LinkedHashMap<>();
		// Expressões compostas primeiro
		mapa.put("front end loader", "Pá Carregadeira");
		mapa.put("computer monitors", "Monitores de Computador");
		mapa.put("computer monitor", "Monitor de Computador");
		mapa.put("printers & monitors", "Impressoras e Monitores");
		mapa.put("printers and monitors", "Impressoras e Monitores");
		mapa.put("power generator", "Gerador de Energia");
		mapa.put("diesel generator", "Gerador a Diesel");
		mapa.put("air compressor", "Compressor de Ar");
		mapa.put("office chair", "Cadeira de Escritório");
		mapa.put("office desk", "Mesa de Escritório");
		mapa.put("filing cabinet", "Arquivo de Aço");
		mapa.put("pickup truck", "Caminhonete");
		mapa.put("dump truck", "Caminhão Basculante");
		mapa.put("cargo van", "Furgão de Carga");
		mapa.put("musical instrument", "Instrumento Musical");

		// Palavras frequentes
		mapa.put("printers", "Impressoras");
		mapa.put("printer", "Impressora");
		mapa.put("monitors", "Monitores");
		mapa.put("monitor", "Monitor");
		mapa.put("computers", "Computadores");
		mapa.put("computer", "Computador");
		mapa.put("laptops", "Notebooks");
		mapa.put("laptop", "Notebook");
		mapa.put("tablets", "Tablets");
		mapa.put("tablet", "Tablet");
		mapa.put("servers", "Servidores");
		mapa.put("server", "Servidor");
		mapa.put("projectors", "Projetores");
		mapa.put("projector", "Projetor");
		mapa.put("cameras", "Câmeras");
		mapa.put("camera", "Câmera");
		mapa.put("radios", "Rádios");
		mapa.put("radio", "Rádio");
		mapa.put("trucks", "Caminhões");
		mapa.put("truck", "Caminhão");
		mapa.put("vehicles", "Veículos");
		mapa.put("vehicle", "Veículo");
		mapa.put("cars", "Carros");
		mapa.put("car", "Carro");
		mapa.put("vans", "Furgões");
		mapa.put("van", "Furgão");
		mapa.put("trailers", "Reboques");
		mapa.put("trailer", "Reboque");
		mapa.put("tractors", "Tratores");
		mapa.put("tractor", "Trator");
		mapa.put("loaders", "Carregadeiras");
		mapa.put("loader", "Carregadeira");
		mapa.put("aircraft", "Aeronave");
		mapa.put("beechcraft", "Aeronave Beechcraft");
		mapa.put("boats", "Embarcações");
		mapa.put("boat", "Embarcação");
		mapa.put("desks", "Mesas");
		mapa.put("desk", "Mesa");
		mapa.put("chairs", "Cadeiras");
		mapa.put("chair", "Cadeira");
		mapa.put("tables", "Mesas");
		mapa.put("table", "Mesa");
		mapa.put("cabinets", "Armários");
		mapa.put("cabinet", "Armário");
		mapa.put("furniture", "Mobiliário");
		mapa.put("tools", "Ferramentas");
		mapa.put("tool", "Ferramenta");
		mapa.put("generators", "Geradores");
		mapa.put("generator", "Gerador");
		mapa.put("compressors", "Compressores");
		mapa.put("compressor", "Compressor");
		mapa.put("pumps", "Bombas");
		mapa.put("pump", "Bomba");
		mapa.put("drills", "Furadeiras");
		mapa.put("drill", "Furadeira");
		mapa.put("saws", "Serras");
		mapa.put("saw", "Serra");
		mapa.put("forklifts", "Empilhadeiras");
		mapa.put("forklift", "Empilhadeira");
		mapa.put("refrigerators", "Geladeiras");
		mapa.put("refrigerator", "Geladeira");
		mapa.put("freezers", "Freezers");
		mapa.put("freezer", "Freezer");
		mapa.put("pianos", "Pianos");
		mapa.put("piano", "Piano");
		mapa.put("guitars", "Guitarras");
		mapa.put("guitar", "Guitarra");
		mapa.put("lot", "Lote");
		mapa.put("and", "e");
		return mapa;
	}

	/**
	 * Traduz termos conhecidos para português e formata o nome do item de maneira
	 * uniforme, preservando marcas, modelos e códigos técnicos.
	 */
	public String traduzirEPadronizar(String nomeBruto) {
		if (nomeBruto == null || nomeBruto.trim().isEmpty()) {
			return "Item Diverso";
		}

		String texto = nomeBruto.trim().replaceAll("\\s+", " ");
		String minusculo = texto.toLowerCase(Locale.ROOT);

		for (Map.Entry<String, String> entry : DICIONARIO_PT.entrySet()) {
			minusculo = minusculo.replaceAll("(?i)\\b" + Pattern.quote(entry.getKey()) + "\\b", entry.getValue());
		}

		minusculo = minusculo.replace("&", "e").replaceAll("\\s+", " ").trim();

		String[] partes = minusculo.split(" ");
		StringBuilder sb = new StringBuilder();
		for (String parte : partes) {
			if (parte.isEmpty()) {
				continue;
			}
			if (sb.length() > 0) {
				sb.append(' ');
			}

			boolean jaCapitalizada = Character.isUpperCase(parte.charAt(0));
			if (parte.equals("e") || parte.equals("de") || parte.equals("da") || parte.equals("do")
					|| parte.equals("a")) {
				sb.append(parte);
			} else if (jaCapitalizada) {
				sb.append(parte);
			} else {
				sb.append(Character.toUpperCase(parte.charAt(0))).append(parte.substring(1));
			}
		}

		String resultado = sb.toString();
		return resultado.length() > 120 ? resultado.substring(0, 120) : resultado;
	}
}