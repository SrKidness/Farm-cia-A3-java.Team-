package farmacia.ui;

import java.io.Console;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Entrada {
    private final Scanner scanner = new Scanner(System.in, "UTF-8");
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    public String texto(String mensagem) {
        System.out.print(mensagem);
        if (!scanner.hasNextLine()) throw new NoSuchElementException("Entrada encerrada.");
        return scanner.nextLine().trim();
    }

    public String obrigatorio(String mensagem) {
        while (true) {
            String valor = texto(mensagem);
            if (!valor.isEmpty()) return valor;
            System.out.println("Preencha este campo.");
        }
    }

    public String senha(String mensagem) {
        Console console = System.console();
        if (console == null) return texto(mensagem);
        char[] caracteres = console.readPassword("%s", mensagem);
        if (caracteres == null) throw new NoSuchElementException("Entrada encerrada.");
        String senha = new String(caracteres);
        java.util.Arrays.fill(caracteres, '\0');
        return senha;
    }

    public int inteiro(String mensagem, int minimo, int maximo) {
        while (true) {
            try {
                int valor = Integer.parseInt(texto(mensagem));
                if (valor >= minimo && valor <= maximo) return valor;
            } catch (NumberFormatException e) {
                // Solicita novamente sem interromper o menu.
            }
            System.out.println("Digite um inteiro entre " + minimo + " e " + maximo + ".");
        }
    }

    public BigDecimal dinheiro(String mensagem) {
        while (true) {
            String valor = texto(mensagem);
            if (valor.matches("[0-9]+([.,][0-9]{1,2})?")) {
                BigDecimal preco = new BigDecimal(valor.replace(',', '.'));
                if (preco.signum() > 0) return preco;
            }
            System.out.println("Digite um valor positivo, sem milhar, com ate 2 casas (ex.: 12,50).");
        }
    }

    public LocalDate data(String mensagem) {
        while (true) {
            try {
                return LocalDate.parse(texto(mensagem), formato);
            } catch (DateTimeParseException e) {
                System.out.println("Data invalida. Use dd/MM/aaaa, por exemplo 31/12/2027.");
            }
        }
    }

    public boolean confirmar(String mensagem) {
        while (true) {
            String resposta = texto(mensagem + " (s/n): ");
            if (resposta.equalsIgnoreCase("s")) return true;
            if (resposta.equalsIgnoreCase("n")) return false;
            System.out.println("Responda s ou n.");
        }
    }
}
