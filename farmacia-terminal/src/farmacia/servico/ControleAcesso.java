package farmacia.servico;

import farmacia.modelo.Permissao;
import farmacia.modelo.Usuario;

public final class ControleAcesso {
    private ControleAcesso() { }

    public static void exigir(Usuario usuario, Permissao permissao) {
        if (usuario == null || !usuario.possuiPermissao(permissao)) {
            throw new SecurityException("Acesso negado para esta operacao.");
        }
    }
}
