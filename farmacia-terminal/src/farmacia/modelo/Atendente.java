package farmacia.modelo;

import java.util.Set;

public class Atendente extends Usuario {
    public Atendente(int id, String nome, String login, String senha) {
        super(id, nome, login, senha);
    }

    @Override
    public String getPerfil() { return "Atendente"; }

    @Override
    public Set<Permissao> getPermissoes() {
        return Set.of(Permissao.CONSULTAR_MEDICAMENTOS,
                Permissao.REGISTRAR_VENDAS, Permissao.CONSULTAR_VENDAS);
    }
}
