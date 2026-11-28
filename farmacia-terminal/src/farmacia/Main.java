package farmacia;

import java.math.BigDecimal;
import java.time.LocalDate;
import farmacia.modelo.Usuario;
import farmacia.servico.EstoqueService;
import farmacia.servico.UsuarioService;
import farmacia.servico.VendaService;
import farmacia.ui.Menu;

public class Main {
    public static void main(String[] args) {
        UsuarioService usuarios = new UsuarioService();
        EstoqueService estoque = new EstoqueService();
        VendaService vendas = new VendaService(estoque);
        Usuario administrador = usuarios.autenticar("admin", "admin123");
        estoque.cadastrar(administrador, "Paracetamol 500 mg", "Laboratorio Exemplo",
                new BigDecimal("8.50"), "PAR001", LocalDate.now().plusYears(1), 30);
        estoque.cadastrar(administrador, "Soro fisiologico 100 ml", "Laboratorio Exemplo",
                new BigDecimal("6.90"), "SOR001", LocalDate.now().plusMonths(8), 20);
        new Menu(usuarios, estoque, vendas).iniciar();
    }
}
