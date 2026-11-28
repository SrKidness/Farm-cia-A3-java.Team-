package farmacia.servico;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import farmacia.modelo.*;

public class VendaService {
    private final List<Venda> vendas = new ArrayList<>();
    private final EstoqueService estoque;
    private int proximoId = 1;

    public VendaService(EstoqueService estoque) { this.estoque = estoque; }

    /** O mapa associa o ID do medicamento a quantidade desejada. */
    public Venda registrar(Usuario usuario, Map<Integer, Integer> carrinho) {
        ControleAcesso.exigir(usuario, Permissao.REGISTRAR_VENDAS);
        if (carrinho == null || carrinho.isEmpty()) throw new IllegalArgumentException("Carrinho vazio.");
        List<Medicamento> lotes = new ArrayList<>();
        List<ItemVenda> itens = new ArrayList<>();
        // Valida TODOS os itens antes de baixar qualquer quantidade do estoque.
        for (Map.Entry<Integer, Integer> entrada : carrinho.entrySet()) {
            if (entrada.getKey() == null || entrada.getValue() == null) {
                throw new IllegalArgumentException("Item invalido no carrinho.");
            }
            Medicamento medicamento = estoque.buscar(usuario, entrada.getKey());
            itens.add(new ItemVenda(medicamento, entrada.getValue()));
            lotes.add(medicamento);
        }
        Venda venda = new Venda(proximoId, usuario, itens);
        for (int i = 0; i < itens.size(); i++) {
            lotes.get(i).baixarEstoque(itens.get(i).getQuantidade());
        }
        vendas.add(venda);
        proximoId++;
        return venda;
    }

    public List<Venda> listar(Usuario usuario) {
        ControleAcesso.exigir(usuario, Permissao.CONSULTAR_VENDAS);
        List<Venda> resultado = new ArrayList<>();
        for (Venda venda : vendas) {
            if (usuario.possuiPermissao(Permissao.GERENCIAR_USUARIOS)
                    || venda.getVendedorId() == usuario.getId()) resultado.add(venda);
        }
        return List.copyOf(resultado);
    }
}
