package service;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.JPanel;

import dto.ResumoPeriodoDTO;
import enums.StatusLeilao;
import enums.TipoGrafico;

public class DesenhadorGrafico extends JPanel {
	private static final long serialVersionUID = 1L;
	private final TipoGrafico tipo;
	private final List<ResumoPeriodoDTO> resumos;
	private final int qtdEmLeilao;
	private final int qtdVendido;
	private final int qtdNaoVendido;

	/**
	 * Cria o painel gráfico com tamanho ampliado para evitar textos sobrepostos.
	 */
	public DesenhadorGrafico(TipoGrafico tipo, List<ResumoPeriodoDTO> resumos, int qtdEmLeilao, int qtdVendido,
			int qtdNaoVendido) {
		this.tipo = tipo;
		this.resumos = resumos;
		this.qtdEmLeilao = qtdEmLeilao;
		this.qtdVendido = qtdVendido;
		this.qtdNaoVendido = qtdNaoVendido;
		setPreferredSize(new Dimension(1120, 600));
		setBackground(Color.WHITE);
	}

	/** Desenha cabeçalho, legenda e o gráfico correspondente ao tipo escolhido. */
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		g2.setColor(new Color(15, 23, 42));
		g2.setFont(new Font("SansSerif", Font.BOLD, 18));
		g2.drawString("Casa do Leão - " + tipo.getTitulo(), 35, 34);

		g2.setColor(new Color(100, 116, 139));
		g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
		g2.drawString("Arquivo salvo em: grafico_" + tipo.name().toLowerCase() + ".png", 35, 54);

		if (tipo == TipoGrafico.STATUS_LEILOES) {
			desenharPizzaStatus(g2);
		} else {
			desenharLegendaBarras(g2);
			desenharBarrasPeriodo(g2);
		}
	}

	/** Desenha a legenda de cores no topo direito do gráfico de barras. */
	private void desenharLegendaBarras(Graphics2D g2) {
		g2.setFont(new Font("SansSerif", Font.BOLD, 12));
		if (tipo == TipoGrafico.LUCRO_POR_MES) {
			desenharItemLegenda(g2, 760, 38, new Color(22, 163, 74), "Lucro (R$)");
			desenharItemLegenda(g2, 870, 38, new Color(220, 38, 38), "Perda (R$)");
		} else {
			desenharItemLegenda(g2, 730, 38, new Color(22, 163, 74), "Faturamento");
			desenharItemLegenda(g2, 855, 38, new Color(37, 99, 235), "Custo Itens");
		}
	}

	private void desenharItemLegenda(Graphics2D g2, int x, int y, Color cor, String texto) {
		g2.setColor(cor);
		g2.fillRect(x, y - 10, 14, 14);
		g2.setColor(new Color(30, 41, 59));
		g2.drawString(texto, x + 20, y + 2);
	}

	/**
	 * Desenha barras com escala no eixo Y e rótulos alternados para não encavalar.
	 */
	private void desenharBarrasPeriodo(Graphics2D g2) {
		int xBase = 95;
		int yBase = 470;
		int larguraArea = 980;
		int alturaMax = 330;

		if (resumos == null || resumos.isEmpty()) {
			g2.setColor(Color.DARK_GRAY);
			g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
			g2.drawString("Sem dados no período para gerar o gráfico.", xBase + 220, 280);
			return;
		}

		double maior = 1.0;
		for (ResumoPeriodoDTO r : resumos) {
			double candidato = (tipo == TipoGrafico.LUCRO_POR_MES) ? Math.abs(r.getLucroOuPerda())
					: Math.max(r.getFaturamento(), r.getCustoItensVendidos());
			if (candidato > maior) {
				maior = candidato;
			}
		}

		// Linhas de grade e escala no eixo Y (0%, 50% e 100% do maior valor)
		g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
		for (int passo = 0; passo <= 2; passo++) {
			double frac = passo / 2.0;
			int yLinha = yBase - (int) (frac * alturaMax);
			g2.setColor(passo == 0 ? new Color(71, 85, 105) : new Color(226, 232, 240));
			g2.drawLine(xBase, yLinha, xBase + larguraArea, yLinha);

			g2.setColor(new Color(71, 85, 105));
			String rotuloY = String.format("R$ %.0f", maior * frac);
			g2.drawString(rotuloY, 12, yLinha + 4);
		}
		g2.setColor(new Color(71, 85, 105));
		g2.drawLine(xBase, yBase - alturaMax - 10, xBase, yBase);

		int n = resumos.size();
		int espaco = larguraArea / n;
		FontMetrics fm = g2.getFontMetrics(new Font("SansSerif", Font.BOLD, 10));

		for (int i = 0; i < n; i++) {
			ResumoPeriodoDTO r = resumos.get(i);
			int centro = xBase + (i * espaco) + (espaco / 2);

			if (tipo == TipoGrafico.LUCRO_POR_MES) {
				double val = r.getLucroOuPerda();
				int alt = (int) ((Math.abs(val) / maior) * alturaMax);
				int larguraBarra = Math.min(34, Math.max(12, espaco - 12));
				g2.setColor(val >= 0 ? new Color(22, 163, 74) : new Color(220, 38, 38));
				g2.fillRect(centro - larguraBarra / 2, yBase - alt, larguraBarra, alt);

				String txtVal = String.format("%.0f", val);
				g2.setColor(new Color(15, 23, 42));
				g2.setFont(new Font("SansSerif", Font.BOLD, 10));
				int yTxt = (i % 2 == 0) ? (yBase - alt - 6) : (yBase - alt - 18);
				g2.drawString(txtVal, centro - fm.stringWidth(txtVal) / 2, Math.max(70, yTxt));
			} else {
				int altFat = (int) ((r.getFaturamento() / maior) * alturaMax);
				int altCus = (int) ((r.getCustoItensVendidos() / maior) * alturaMax);
				int wBar = Math.min(16, Math.max(6, (espaco - 14) / 2));

				g2.setColor(new Color(22, 163, 74));
				g2.fillRect(centro - wBar - 1, yBase - altFat, wBar, altFat);

				g2.setColor(new Color(37, 99, 235));
				g2.fillRect(centro + 1, yBase - altCus, wBar, altCus);
			}

			// Alterna a altura do rótulo do período quando há muitos meses para não
			// sobrepor
			String periodo = r.getRotuloPeriodo();
			g2.setColor(new Color(15, 23, 42));
			g2.setFont(new Font("SansSerif", Font.BOLD, 10));
			int yPeriodo = (n > 10 && i % 2 == 1) ? (yBase + 34) : (yBase + 18);
			g2.drawString(periodo, centro - fm.stringWidth(periodo) / 2, yPeriodo);
		}
	}

	/** Desenha pizza com percentuais e legenda clara ao lado. */
	private void desenharPizzaStatus(Graphics2D g2) {
		int total = qtdEmLeilao + qtdVendido + qtdNaoVendido;
		if (total == 0) {
			g2.setColor(Color.DARK_GRAY);
			g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
			g2.drawString("Nenhum leilão registrado.", 260, 280);
			return;
		}

		int[] valores = { qtdEmLeilao, qtdVendido, qtdNaoVendido };
		String[] labels = { StatusLeilao.EM_LEILAO.getDescricao(), StatusLeilao.VENDIDO.getDescricao(),
				StatusLeilao.NAO_VENDIDO.getDescricao() };
		Color[] cores = { new Color(37, 99, 235), new Color(22, 163, 74), new Color(220, 38, 38) };

		int angulo = 0;
		for (int i = 0; i < 3; i++) {
			int arco = (i == 2) ? (360 - angulo) : (int) Math.round((valores[i] * 360.0) / total);
			g2.setColor(cores[i]);
			g2.fillArc(120, 130, 300, 300, angulo, arco);
			angulo += arco;

			double pct = (valores[i] * 100.0) / total;
			int yLeg = 175 + (i * 55);
			g2.setColor(cores[i]);
			g2.fillRect(480, yLeg, 20, 20);

			g2.setColor(new Color(15, 23, 42));
			g2.setFont(new Font("SansSerif", Font.BOLD, 14));
			g2.drawString(String.format("%s: %d (%.1f%%)", labels[i], valores[i], pct), 512, yLeg + 15);
		}
	}
}