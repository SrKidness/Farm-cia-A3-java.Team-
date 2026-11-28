package farmacia.modelo;

import java.util.Set;

public class Administrador extends Usuario {
    public Administrador(int id, String nome, String login, String senha) {
        super(id, nome, login, senha);
    }

    @Override
    public String getPerfil() { return "Administrador"; }

    @Override
    public Set<Permissao> getPermissoes() { return Set.of(Permissao.values()); }
}
