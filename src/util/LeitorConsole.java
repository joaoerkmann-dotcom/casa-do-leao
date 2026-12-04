package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class LeitorConsole {
	private static final Scanner SCANNER = new Scanner(System.in);
	private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	/** Lê uma linha de texto digitada no console. */
	public static String lerTexto(String mensagem) {
		System.out.print(mensagem);
		return SCANNER.nextLine();
	}

	/** Lê um número inteiro válido no console, repetindo em caso de erro. */
	public static int lerInteiro(String mensagem) {
		while (true) {
			try {
				System.out.print(mensagem);
				return Integer.parseInt(SCANNER.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Digite um número inteiro válido.");
			}
		}
	}

	/** Lê um valor decimal (aceitando vírgula ou ponto) no console. */
	public static double lerDouble(String mensagem) {
		while (true) {
			try {
				System.out.print(mensagem);
				return Double.parseDouble(SCANNER.nextLine().trim().replace(",", "."));
			} catch (NumberFormatException e) {
				System.out.println("Digite um valor numérico válido.");
			}
		}
	}

	/** Lê uma data no formato dd/MM/yyyy. */
	public static LocalDate lerData(String mensagem) {
		while (true) {
			try {
				System.out.print(mensagem);
				return LocalDate.parse(SCANNER.nextLine().trim(), FMT_DATA);
			} catch (DateTimeParseException e) {
				System.out.println("Formato inválido. Use dd/MM/yyyy.");
			}
		}
	}
}