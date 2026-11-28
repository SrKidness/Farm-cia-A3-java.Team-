package farmacia.modelo;

import java.util.Set;

public class Estoquista extends Usuario {
    public Estoquista(int id, String nome, String login, String senha) {
        super(id, nome, login, senha);
    }

    @Override
    public String getPerfil() { return "Estoquista"; }

    @Override
    public Set<Permissao> getPermissoes() {
        return Set.of(Permissao.CONSULTAR_MEDICAMENTOS, Permissao.GERENCIAR_ESTOQUE);
    }
}
