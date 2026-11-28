package farmacia.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Utiliza somente recursos do JDK para evitar guardar senhas em texto puro. */
public final class Senhas {
    private Senhas() { }

    public static byte[] criarSal() {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        return sal;
    }

    public static byte[] resumir(String senha, byte[] sal) {
        PBEKeySpec especificacao = new PBEKeySpec(senha.toCharArray(), sal, 65536, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacao).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Recurso de seguranca indisponivel.", e);
        } finally {
            especificacao.clearPassword();
        }
    }

    public static boolean conferir(String senha, byte[] sal, byte[] resumo) {
        return MessageDigest.isEqual(resumir(senha, sal), resumo);
    }
}
