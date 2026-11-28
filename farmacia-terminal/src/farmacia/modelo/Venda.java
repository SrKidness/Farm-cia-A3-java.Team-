package farmacia.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Venda {
    private final int id;
    private final LocalDateTime data;
    private final int vendedorId;
    private final String vendedor;
    private final List<ItemVenda> itens;

    public Venda(int id, Usuario usuario, List<ItemVenda> itens) {
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("A venda precisa ter itens.");
        }
        this.id = id;
        data = LocalDateTime.now();
        vendedorId = usuario.getId();
        vendedor = usuario.getNome();
        this.itens = List.copyOf(itens);
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemVenda item : itens) total = total.add(item.getSubtotal());
        return total;
    }

    public int getId() { return id; }
    public LocalDateTime getData() { return data; }
    public int getVendedorId() { return vendedorId; }
    public String getVendedor() { return vendedor; }
    public List<ItemVenda> getItens() { return itens; }
}
