
package achadosperdidos.demo.security;

import achadosperdidos.demo.entity.Usuario;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class TokenService {

    private final SecretKey chave;

    // Tempo de validade do token: 2 horas.
    private static final long TEMPO_EXPIRACAO = 2 * 60 * 60 * 1000;

    // Carrega a chave secreta configurada no application.yaml.
    public TokenService(@Value("${api.security.token.secret}") String secret) {
        this.chave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    // Gera um token para o usuário.
    public String gerarToken(Usuario usuario) {

        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + TEMPO_EXPIRACAO);

        return Jwts.builder()
                .subject(usuario.getEmail())
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(chave)
                .compact();
    }

    // Recupera o e-mail armazenado no token e verifica sua validade.
    public String getSubject(String token) {

        return Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}
