package farmacia.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Cada cadastro representa um lote, com sua propria validade e quantidade. */
public final class Medicamento {
    private final int id;
    private String nome;
    private String fabricante;
    private BigDecimal preco;
    private final String lote;
    private final LocalDate validade;
    private int quantidade;
    private boolean ativo = true;

    public Medicamento(int id, String nome, String fabricante, BigDecimal preco,
                       String lote, LocalDate validade, int quantidade) {
        if (id <= 0 || quantidade < 0 || lote == null || lote.trim().isEmpty()
                || validade == null || validade.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Lote, validade ou quantidade invalida.");
        }
        this.id = id;
        this.lote = lote.trim();
        this.validade = validade;
        this.quantidade = quantidade;
        atualizar(nome, fabricante, preco);
    }

    public void atualizar(String nome, String fabricante, BigDecimal preco) {
        if (nome == null || nome.trim().isEmpty() || fabricante == null
                || fabricante.trim().isEmpty() || preco == null
                || preco.signum() <= 0 || preco.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Nome/fabricante obrigatorios; preco positivo com ate 2 casas.");
        }
        this.nome = nome.trim();
        this.fabricante = fabricante.trim();
        this.preco = preco.setScale(2, RoundingMode.UNNECESSARY);
    }

    public void adicionarEstoque(int quantidade) {
        if (!ativo || isVencido() || quantidade <= 0
                || quantidade > Integer.MAX_VALUE - this.quantidade) {
            throw new IllegalArgumentException("Entrada invalida: verifique lote, validade e quantidade.");
        }
        this.quantidade += quantidade;
    }

    public void validarVenda(int quantidade) {
        if (!ativo) throw new IllegalArgumentException("Medicamento inativo: " + nome);
        if (isVencido()) throw new IllegalArgumentException("Medicamento vencido: " + nome);
        if (quantidade <= 0 || quantidade > this.quantidade) {
            throw new IllegalArgumentException("Quantidade invalida ou estoque insuficiente: " + nome);
        }
    }

    public void baixarEstoque(int quantidade) {
        validarVenda(quantidade);
        this.quantidade -= quantidade;
    }

    public void desativar() { ativo = false; }
    public boolean isVencido() { return validade.isBefore(LocalDate.now()); }
    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getFabricante() { return fabricante; }
    public BigDecimal getPreco() { return preco; }
    public String getLote() { return lote; }
    public LocalDate getValidade() { return validade; }
    public int getQuantidade() { return quantidade; }
    public boolean isAtivo() { return ativo; }
}
