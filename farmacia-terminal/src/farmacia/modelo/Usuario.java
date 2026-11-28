package farmacia.modelo;

import java.util.Set;
import farmacia.util.Senhas;

public abstract class Usuario {
    private final int id;
    private final String nome;
    private final String login;
    private final byte[] sal;
    private final byte[] resumoSenha;
    private boolean ativo = true;

    protected Usuario(int id, String nome, String login, String senha) {
        if (id <= 0 || nome == null || nome.trim().isEmpty()
                || login == null || !login.matches("[a-z0-9._-]{3,30}")
                || senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("Dados de usuario invalidos; senha exige 6 caracteres.");
        }
        this.id = id;
        this.nome = nome.trim();
        this.login = login;
        sal = Senhas.criarSal();
        resumoSenha = Senhas.resumir(senha, sal);
    }

    public abstract String getPerfil();
    public abstract Set<Permissao> getPermissoes();

    public boolean possuiPermissao(Permissao permissao) {
        return ativo && getPermissoes().contains(permissao);
    }

    public boolean autenticar(String senha) {
        return ativo && senha != null && Senhas.conferir(senha, sal, resumoSenha);
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getLogin() { return login; }
    public boolean isAtivo() { return ativo; }
    public void desativar() { ativo = false; }

    @Override
    public String toString() {
        return id + " | " + nome + " | " + login + " | " + getPerfil()
                + " | " + (ativo ? "Ativo" : "Inativo");
    }
}
