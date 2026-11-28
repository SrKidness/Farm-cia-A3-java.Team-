package farmacia.ui;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import farmacia.modelo.*;
import farmacia.servico.*;

public class Menu {
    private final Entrada entrada = new Entrada();
    private final UsuarioService usuarios;
    private final EstoqueService estoque;
    private final VendaService vendas;
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
    private final DateTimeFormatter data = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    public Menu(UsuarioService usuarios, EstoqueService estoque, VendaService vendas) {
        this.usuarios = usuarios;
        this.estoque = estoque;
        this.vendas = vendas;
    }

    public void iniciar() {
        System.out.println("=== FARMACIA | Sistema academico ===");
        System.out.println("Dados em memoria: ao encerrar, cadastros e vendas serao reiniciados.");
        try {
            while (true) {
                System.out.println("\n1 - Entrar\n0 - Encerrar");
                if (entrada.inteiro("Opcao: ", 0, 1) == 0) break;
                try {
                    String login = entrada.obrigatorio("Login: ");
                    Usuario usuario = usuarios.autenticar(login, entrada.senha("Senha: "));
                    sessao(usuario);
                } catch (IllegalArgumentException | SecurityException e) {
                    System.out.println("Aviso: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada encerrada.");
        }
        System.out.println("Sistema finalizado.");
    }

    private void sessao(Usuario usuario) {
        while (true) {
            System.out.println("\n=== " + usuario.getNome() + " | " + usuario.getPerfil() + " ===");
            System.out.println("1 - Consultar medicamentos");
            if (usuario.possuiPermissao(Permissao.GERENCIAR_ESTOQUE)) {
                System.out.println("2 - Cadastrar medicamento/lote\n3 - Alterar medicamento");
                System.out.println("4 - Entrada de estoque\n5 - Desativar medicamento");
            }
            if (usuario.possuiPermissao(Permissao.REGISTRAR_VENDAS)) System.out.println("6 - Registrar venda");
            if (usuario.possuiPermissao(Permissao.CONSULTAR_VENDAS)) System.out.println("7 - Historico de vendas");
            if (usuario.possuiPermissao(Permissao.GERENCIAR_USUARIOS)) {
                System.out.println("8 - Cadastrar usuario\n9 - Listar usuarios\n10 - Desativar usuario");
            }
            System.out.println("0 - Sair da conta");
            int opcao = entrada.inteiro("Opcao: ", 0, 10);
            try {
                switch (opcao) {
                    case 0: return;
                    case 1: consultar(usuario); break;
                    case 2: cadastrarMedicamento(usuario); break;
                    case 3: alterarMedicamento(usuario); break;
                    case 4: adicionarEstoque(usuario); break;
                    case 5: desativarMedicamento(usuario); break;
                    case 6: registrarVenda(usuario); break;
                    case 7: historico(usuario); break;
                    case 8: cadastrarUsuario(usuario); break;
                    case 9:
                        for (Usuario cadastrado : usuarios.listar(usuario)) System.out.println(cadastrado);
                        break;
                    case 10: desativarUsuario(usuario); break;
                    default: System.out.println("Opcao invalida.");
                }
            } catch (IllegalArgumentException | SecurityException e) {
                System.out.println("Operacao nao realizada: " + e.getMessage());
            }
        }
    }

    private void consultar(Usuario usuario) {
        String termo = entrada.texto("Nome (Enter lista todos): ");
        List<Medicamento> resultado = estoque.pesquisar(usuario, termo);
        if (resultado.isEmpty()) System.out.println("Nenhum medicamento encontrado.");
        for (Medicamento m : resultado) exibirMedicamento(m);
    }

    private void exibirMedicamento(Medicamento m) {
        System.out.printf("#%d | %s | %s | %s | Estoque: %d | Lote: %s | Validade: %s | %s%s%n",
                m.getId(), m.getNome(), m.getFabricante(), moeda.format(m.getPreco()),
                m.getQuantidade(), m.getLote(), m.getValidade().format(data),
                m.isAtivo() ? "Ativo" : "Inativo", m.isVencido() ? " | VENCIDO" : "");
    }

    private void cadastrarMedicamento(Usuario usuario) {
        ControleAcesso.exigir(usuario, Permissao.GERENCIAR_ESTOQUE);
        String nome = entrada.obrigatorio("Nome/apresentacao (ex.: Paracetamol 500 mg): ");
        String fabricante = entrada.obrigatorio("Fabricante: ");
        String lote = entrada.obrigatorio("Lote: ");
        BigDecimal preco = entrada.dinheiro("Preco: ");
        LocalDate validade = entrada.data("Validade (dd/MM/aaaa): ");
        int quantidade = entrada.inteiro("Quantidade inicial: ", 0, Integer.MAX_VALUE);
        Medicamento novo = estoque.cadastrar(usuario, nome, fabricante, preco, lote, validade, quantidade);
        System.out.println("Medicamento cadastrado com ID " + novo.getId() + ".");
    }

    private void alterarMedicamento(Usuario usuario) {
        ControleAcesso.exigir(usuario, Permissao.GERENCIAR_ESTOQUE);
        int id = entrada.inteiro("ID do medicamento: ", 1, Integer.MAX_VALUE);
        exibirMedicamento(estoque.buscar(usuario, id));
        String nome = entrada.obrigatorio("Novo nome/apresentacao: ");
        String fabricante = entrada.obrigatorio("Novo fabricante: ");
        BigDecimal preco = entrada.dinheiro("Novo preco: ");
        estoque.atualizar(usuario, id, nome, fabricante, preco);
        System.out.println("Cadastro atualizado. Lote e validade sao fixos; outro lote exige novo cadastro.");
    }

    private void adicionarEstoque(Usuario usuario) {
        ControleAcesso.exigir(usuario, Permissao.GERENCIAR_ESTOQUE);
        int id = entrada.inteiro("ID do medicamento: ", 1, Integer.MAX_VALUE);
        exibirMedicamento(estoque.buscar(usuario, id));
        int quantidade = entrada.inteiro("Quantidade de entrada do mesmo lote: ", 1, Integer.MAX_VALUE);
        estoque.adicionar(usuario, id, quantidade);
        System.out.println("Estoque atualizado.");
    }

    private void desativarMedicamento(Usuario usuario) {
        ControleAcesso.exigir(usuario, Permissao.GERENCIAR_ESTOQUE);
        int id = entrada.inteiro("ID do medicamento: ", 1, Integer.MAX_VALUE);
        exibirMedicamento(estoque.buscar(usuario, id));
        if (entrada.confirmar("Desativar este medicamento/lote?")) {
            estoque.desativar(usuario, id);
            System.out.println("Medicamento desativado; historico preservado.");
        }
    }

    private void registrarVenda(Usuario usuario) {
        ControleAcesso.exigir(usuario, Permissao.REGISTRAR_VENDAS);
        Map<Integer, Integer> carrinho = new LinkedHashMap<>();
        System.out.println("Informe os IDs. Digite 0 para finalizar a selecao.");
        while (true) {
            int id = entrada.inteiro("ID do medicamento (0 finaliza): ", 0, Integer.MAX_VALUE);
            if (id == 0) break;
            try {
                Medicamento medicamento = estoque.buscar(usuario, id);
                exibirMedicamento(medicamento);
                int quantidade = entrada.inteiro("Quantidade: ", 1, Integer.MAX_VALUE);
                int atual = carrinho.getOrDefault(id, 0);
                if (quantidade > Integer.MAX_VALUE - atual) {
                    throw new IllegalArgumentException("Quantidade excede o limite.");
                }
                medicamento.validarVenda(atual + quantidade);
                carrinho.put(id, atual + quantidade);
            } catch (IllegalArgumentException e) {
                System.out.println("Item nao adicionado: " + e.getMessage());
            }
        }
        if (carrinho.isEmpty()) {
            System.out.println("Venda cancelada: carrinho vazio.");
            return;
        }
        BigDecimal total = BigDecimal.ZERO;
        System.out.println("--- Conferencia do carrinho ---");
        for (Map.Entry<Integer, Integer> item : carrinho.entrySet()) {
            Medicamento medicamento = estoque.buscar(usuario, item.getKey());
            BigDecimal subtotal = medicamento.getPreco().multiply(BigDecimal.valueOf(item.getValue()));
            total = total.add(subtotal);
            System.out.println(medicamento.getNome() + " x " + item.getValue() + " = " + moeda.format(subtotal));
        }
        System.out.println("TOTAL: " + moeda.format(total));
        if (entrada.confirmar("Confirmar venda?")) {
            exibirVenda(vendas.registrar(usuario, carrinho));
        } else System.out.println("Venda cancelada; estoque preservado.");
    }

    private void historico(Usuario usuario) {
        List<Venda> resultado = vendas.listar(usuario);
        if (resultado.isEmpty()) System.out.println("Nenhuma venda disponivel para seu perfil.");
        BigDecimal total = BigDecimal.ZERO;
        for (Venda venda : resultado) {
            exibirVenda(venda);
            total = total.add(venda.getTotal());
        }
        System.out.println("Total das vendas exibidas: " + moeda.format(total));
    }

    private void exibirVenda(Venda venda) {
        System.out.println("\n--- Venda #" + venda.getId() + " | "
                + venda.getData().format(DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm"))
                + " | Vendedor: " + venda.getVendedor() + " ---");
        for (ItemVenda item : venda.getItens()) {
            System.out.println(item.getNome() + " | lote " + item.getLote() + " | "
                    + item.getQuantidade() + " x " + moeda.format(item.getPrecoUnitario())
                    + " = " + moeda.format(item.getSubtotal()));
        }
        System.out.println("TOTAL: " + moeda.format(venda.getTotal()));
    }

    private void cadastrarUsuario(Usuario usuario) {
        ControleAcesso.exigir(usuario, Permissao.GERENCIAR_USUARIOS);
        String nome = entrada.obrigatorio("Nome: ");
        String login = entrada.obrigatorio("Login (3 a 30: letras, numeros, ponto, _ ou -): ");
        String senha = entrada.senha("Senha (minimo 6 caracteres): ");
        System.out.println("1 - Administrador\n2 - Estoquista\n3 - Atendente");
        int perfil = entrada.inteiro("Perfil: ", 1, 3);
        Usuario novo = usuarios.cadastrar(usuario, nome, login, senha, perfil);
        System.out.println("Usuario cadastrado com ID " + novo.getId() + ".");
    }

    private void desativarUsuario(Usuario usuario) {
        ControleAcesso.exigir(usuario, Permissao.GERENCIAR_USUARIOS);
        List<Usuario> lista = usuarios.listar(usuario);
        for (Usuario cadastrado : lista) System.out.println(cadastrado);
        int id = entrada.inteiro("ID do usuario: ", 1, Integer.MAX_VALUE);
        if (entrada.confirmar("Desativar usuario #" + id + "?")) {
            usuarios.desativar(usuario, id);
            System.out.println("Usuario desativado.");
        }
    }
}
