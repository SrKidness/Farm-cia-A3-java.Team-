package farmacia.modelo;

import java.math.BigDecimal;

/** Guarda os dados da compra, mesmo que o cadastro seja alterado depois. */
public class ItemVenda {
    private final int medicamentoId;
    private final String nome;
    private final String lote;
    private final int quantidade;
    private final BigDecimal precoUnitario;

    public ItemVenda(Medicamento medicamento, int quantidade) {
        medicamento.validarVenda(quantidade);
        medicamentoId = medicamento.getId();
        nome = medicamento.getNome();
        lote = medicamento.getLote();
        this.quantidade = quantidade;
        precoUnitario = medicamento.getPreco();
    }

    public BigDecimal getSubtotal() { return precoUnitario.multiply(BigDecimal.valueOf(quantidade)); }
    public int getMedicamentoId() { return medicamentoId; }
    public String getNome() { return nome; }
    public String getLote() { return lote; }
    public int getQuantidade() { return quantidade; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }
}
