package service;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

import dto.ResumoPeriodoDTO;
import enums.TipoGrafico;

public class GeradorGraficoService {

	/** Salva o gráfico em PNG e abre uma janela Swing para visualização. */
	public void exibirGrafico(TipoGrafico tipo, List<ResumoPeriodoDTO> resumos, int qtdEmLeilao, int qtdVendido,
			int qtdNaoVendido) throws Exception {

		DesenhadorGrafico painel = new DesenhadorGrafico(tipo, resumos, qtdEmLeilao, qtdVendido, qtdNaoVendido);

		BufferedImage imagem = new BufferedImage(840, 520, BufferedImage.TYPE_INT_RGB);
		Graphics2D g2 = imagem.createGraphics();
		painel.setSize(840, 520);
		painel.paint(g2);
		g2.dispose();
		ImageIO.write(imagem, "png", new File("grafico_" + tipo.name().toLowerCase() + ".png"));

		JFrame janela = new JFrame("Casa do Leão - Gráfico");
		janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		janela.add(painel);
		janela.pack();
		janela.setLocationRelativeTo(null);
		janela.setVisible(true);
	}
}