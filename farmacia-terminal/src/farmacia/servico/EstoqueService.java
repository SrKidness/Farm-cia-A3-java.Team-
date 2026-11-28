package farmacia.servico;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import farmacia.modelo.*;

public class EstoqueService {
    private final List<Medicamento> medicamentos = new ArrayList<>();
    private int proximoId = 1;

    public Medicamento cadastrar(Usuario usuario, String nome, String fabricante,
            BigDecimal preco, String lote, LocalDate validade, int quantidade) {
        ControleAcesso.exigir(usuario, Permissao.GERENCIAR_ESTOQUE);
        for (Medicamento medicamento : medicamentos) {
            if (medicamento.getFabricante().equalsIgnoreCase(fabricante == null ? "" : fabricante.trim())
                    && medicamento.getLote().equalsIgnoreCase(lote == null ? "" : lote.trim())
                    && medicamento.getNome().equalsIgnoreCase(nome == null ? "" : nome.trim())) {
                throw new IllegalArgumentException("Este medicamento/lote ja esta cadastrado.");
            }
        }
        Medicamento novo = new Medicamento(proximoId, nome, fabricante, preco, lote, validade, quantidade);
        medicamentos.add(novo);
        proximoId++;
        return novo;
    }

    public List<Medicamento> pesquisar(Usuario usuario, String termo) {
        ControleAcesso.exigir(usuario, Permissao.CONSULTAR_MEDICAMENTOS);
        List<Medicamento> resultado = new ArrayList<>();
        String busca = termo == null ? "" : termo.trim().toLowerCase(Locale.ROOT);
        for (Medicamento medicamento : medicamentos) {
            if (medicamento.getNome().toLowerCase(Locale.ROOT).contains(busca)) resultado.add(medicamento);
        }
        return List.copyOf(resultado);
    }

    public Medicamento buscar(Usuario usuario, int id) {
        ControleAcesso.exigir(usuario, Permissao.CONSULTAR_MEDICAMENTOS);
        for (Medicamento medicamento : medicamentos) {
            if (medicamento.getId() == id) return medicamento;
        }
        throw new IllegalArgumentException("Medicamento nao encontrado.");
    }

    public void atualizar(Usuario usuario, int id, String nome, String fabricante, BigDecimal preco) {
        ControleAcesso.exigir(usuario, Permissao.GERENCIAR_ESTOQUE);
        Medicamento medicamento = buscar(usuario, id);
        if (!medicamento.isAtivo()) throw new IllegalArgumentException("Medicamento inativo.");
        medicamento.atualizar(nome, fabricante, preco);
    }

    public void adicionar(Usuario usuario, int id, int quantidade) {
        ControleAcesso.exigir(usuario, Permissao.GERENCIAR_ESTOQUE);
        buscar(usuario, id).adicionarEstoque(quantidade);
    }

    public void desativar(Usuario usuario, int id) {
        ControleAcesso.exigir(usuario, Permissao.GERENCIAR_ESTOQUE);
        Medicamento medicamento = buscar(usuario, id);
        if (!medicamento.isAtivo()) throw new IllegalArgumentException("Medicamento ja esta inativo.");
        medicamento.desativar();
    }
}
