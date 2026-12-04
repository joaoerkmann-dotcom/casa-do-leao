package service;

import java.awt.Desktop;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import dto.EstatisticaCategoriaDTO;
import dto.ResumoPeriodoDTO;
import enums.TipoGrafico;

/**
 * Gera um arquivo HTML com Google Charts e abre no navegador do sistema.
 *
 * <p>
 * <b>Papel no sistema:</b> Substitui o armazenamento contínuo de imagens PNG
 * locais por uma visualização interativa no navegador alimentada pelos dados do
 * Casa do Leão.
 * </p>
 */
public class ExportadorGoogleChartsService {

	private final MontadorDadosGrafico montador = new MontadorDadosGrafico();

	/** Gera o HTML do gráfico solicitado e tenta abri-lo no navegador. */
	public void abrirGrafico(TipoGrafico tipo, List<ResumoPeriodoDTO> resumos,
			List<EstatisticaCategoriaDTO> estatisticas, int emLeilao, int vendido, int naoVendido) throws Exception {

		String html = montarHtml(tipo, resumos, estatisticas, emLeilao, vendido, naoVendido);
		File arquivo = new File("grafico_casa_do_leao.html");
		Files.writeString(arquivo.toPath(), html, StandardCharsets.UTF_8);

		String caminho = arquivo.getAbsolutePath();
		System.out.println("Gráfico HTML gerado em: " + caminho);

		if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
			Desktop.getDesktop().browse(arquivo.toURI());
		} else {
			try {
				new ProcessBuilder("xdg-open", caminho).start();
			} catch (Exception e) {
				System.out.println("Abra no navegador: file://" + caminho);
			}
		}
	}

	private String montarHtml(TipoGrafico tipo, List<ResumoPeriodoDTO> resumos, List<EstatisticaCategoriaDTO> stats,
			int emLeilao, int vendido, int naoVendido) {

		String linhas = montador.montarLinhas(tipo, resumos, stats, emLeilao, vendido, naoVendido);
		String tipoChart = montador.resolverTipoChart(tipo);
		String subtitulo = montador.resolverSubtitulo(tipo, emLeilao, vendido, naoVendido);
		String explicacao = montador.resolverExplicacao(tipo);

		return "<!DOCTYPE html>\n<html lang=\"pt-BR\">\n<head>\n  <meta charset=\"UTF-8\">\n"
				+ "  <title>Casa do Leão - Google Charts</title>\n"
				+ "  <script src=\"https://www.gstatic.com/charts/loader.js\"></script>\n" + "  <script>\n"
				+ "    google.charts.load('current', {'packages':['corechart']});\n"
				+ "    google.charts.setOnLoadCallback(desenhar);\n" + "    function desenhar() {\n"
				+ "      var data = google.visualization.arrayToDataTable([" + linhas + "]);\n"
				+ "      var options = {\n" + "        title: 'Casa do Leão - " + tipo.getTitulo() + "',\n"
				+ "        width: 1120,\n" + "        height: 560,\n" + "        legend: { position: 'top' }\n"
				+ "      };\n" + "      var chart = new " + tipoChart + "(document.getElementById('grafico'));\n"
				+ "      chart.draw(data, options);\n" + "    }\n" + "  </script>\n</head>\n"
				+ "<body style=\"font-family: Arial, sans-serif; margin: 24px; color: #1e293b;\">\n"
				+ "  <h2 style=\"margin-bottom: 6px;\">Casa do Leão - " + tipo.getTitulo() + "</h2>\n"
				+ "  <p style=\"margin: 0 0 12px 0; color: #475569; font-size: 14px;\">" + subtitulo + "</p>\n"
				+ "  <div id=\"grafico\"></div>\n"
				+ "  <div style=\"margin-top: 14px; padding: 12px 16px; background: #f8fafc; border-left: 4px solid #2563eb; font-size: 13px; line-height: 1.5; max-width: 1080px;\">\n"
				+ "    <strong>O que este gráfico mostra:</strong> " + explicacao + "\n" + "  </div>\n"
				+ "</body>\n</html>\n";
	}
}