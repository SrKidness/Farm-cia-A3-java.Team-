package farmacia.servico;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import farmacia.modelo.*;

public class UsuarioService {
    private final List<Usuario> usuarios = new ArrayList<>();
    private int proximoId = 1;

    public UsuarioService() {
        // Contas didaticas para demonstrar os tres perfis na banca.
        usuarios.add(criar("Administrador", "admin", "admin123", 1));
        usuarios.add(criar("Responsavel pelo estoque", "estoque", "estoque123", 2));
        usuarios.add(criar("Atendente", "atendente", "atendente123", 3));
    }

    private Usuario criar(String nome, String login, String senha, int perfil) {
        Usuario usuario;
        switch (perfil) {
            case 1: usuario = new Administrador(proximoId, nome, login, senha); break;
            case 2: usuario = new Estoquista(proximoId, nome, login, senha); break;
            case 3: usuario = new Atendente(proximoId, nome, login, senha); break;
            default: throw new IllegalArgumentException("Perfil inexistente.");
        }
        proximoId++;
        return usuario;
    }

    private String normalizarLogin(String login) {
        return login == null ? "" : login.trim().toLowerCase(Locale.ROOT);
    }

    public Usuario autenticar(String login, String senha) {
        String normalizado = normalizarLogin(login);
        for (Usuario usuario : usuarios) {
            if (usuario.getLogin().equals(normalizado) && usuario.autenticar(senha)) return usuario;
        }
        throw new IllegalArgumentException("Login ou senha invalidos, ou usuario inativo.");
    }

    public Usuario cadastrar(Usuario responsavel, String nome, String login, String senha, int perfil) {
        ControleAcesso.exigir(responsavel, Permissao.GERENCIAR_USUARIOS);
        String normalizado = normalizarLogin(login);
        for (Usuario usuario : usuarios) {
            if (usuario.getLogin().equals(normalizado)) {
                throw new IllegalArgumentException("Login ja cadastrado, inclusive entre inativos.");
            }
        }
        Usuario novo = criar(nome, normalizado, senha, perfil);
        usuarios.add(novo);
        return novo;
    }

    public List<Usuario> listar(Usuario responsavel) {
        ControleAcesso.exigir(responsavel, Permissao.GERENCIAR_USUARIOS);
        return List.copyOf(usuarios);
    }

    public void desativar(Usuario responsavel, int id) {
        ControleAcesso.exigir(responsavel, Permissao.GERENCIAR_USUARIOS);
        if (responsavel.getId() == id) throw new IllegalArgumentException("Nao desative seu proprio acesso.");
        for (Usuario usuario : usuarios) {
            if (usuario.getId() == id) {
                if (!usuario.isAtivo()) throw new IllegalArgumentException("Usuario ja esta inativo.");
                usuario.desativar();
                return;
            }
        }
        throw new IllegalArgumentException("Usuario nao encontrado.");
    }
}
