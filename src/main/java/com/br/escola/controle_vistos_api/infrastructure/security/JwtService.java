package com.br.escola.controle_vistos_api.infrastructure.security;

import com.br.escola.controle_vistos_api.infrastructure.entity.Usuario;
import com.br.escola.controle_vistos_api.infrastructure.enums.PerfilUsuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class JwtService {

    private static final String ALGORITHM = "HmacSHA256";
    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    private final byte[] secretBytes;
    private final long expirationSeconds;

    public JwtService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.expiration-minutes:480}") long expirationMinutes
    ) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET precisa ter pelo menos 32 bytes.");
        }
        if (expirationMinutes <= 0) {
            throw new IllegalStateException("JWT_EXPIRATION_MINUTES precisa ser maior que zero.");
        }
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = expirationMinutes * 60L;
    }

    public TokenGerado gerarToken(Usuario usuario) {
        long agora = Instant.now().getEpochSecond();
        long exp = agora + expirationSeconds;

        String payloadJson = "{"
                + "\"sub\":\"" + escapeJson(usuario.getLogin()) + "\","
                + "\"uid\":" + usuario.getId() + ","
                + "\"role\":\"" + usuario.getPerfil().name() + "\","
                + "\"nome\":\"" + escapeJson(usuario.getNomeCompleto()) + "\","
                + "\"iat\":" + agora + ","
                + "\"exp\":" + exp
                + "}";

        String headerB64 = base64UrlEncode(HEADER_JSON.getBytes(StandardCharsets.UTF_8));
        String payloadB64 = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));
        String signingInput = headerB64 + "." + payloadB64;
        String signatureB64 = base64UrlEncode(assinar(signingInput));

        return new TokenGerado(signingInput + "." + signatureB64, exp);
    }

    public Optional<JwtClaims> validarToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            String[] partes = token.split("\\.");
            if (partes.length != 3) {
                return Optional.empty();
            }

            String signingInput = partes[0] + "." + partes[1];
            byte[] assinaturaRecebida = Base64.getUrlDecoder().decode(partes[2]);
            byte[] assinaturaEsperada = assinar(signingInput);
            if (!MessageDigest.isEqual(assinaturaEsperada, assinaturaRecebida)) {
                return Optional.empty();
            }

            String headerJson = new String(Base64.getUrlDecoder().decode(partes[0]), StandardCharsets.UTF_8);
            Map<String, String> header = new JsonReader(headerJson).readFlatObject();
            if (!"HS256".equals(header.get("alg"))) {
                return Optional.empty();
            }

            String payloadJson = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8);
            Map<String, String> payload = new JsonReader(payloadJson).readFlatObject();

            long exp = Long.parseLong(payload.get("exp"));
            if (exp <= Instant.now().getEpochSecond()) {
                return Optional.empty();
            }

            Long usuarioId = Long.parseLong(payload.get("uid"));
            String login = payload.get("sub");
            String nome = payload.get("nome");
            PerfilUsuario perfil = PerfilUsuario.valueOf(payload.get("role"));

            if (login == null || login.isBlank() || nome == null) {
                return Optional.empty();
            }

            return Optional.of(new JwtClaims(usuarioId, login, nome, perfil, exp));
        } catch (IllegalArgumentException | NullPointerException ex) {
            return Optional.empty();
        }
    }

    private byte[] assinar(String conteudo) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(secretBytes, ALGORITHM));
            return mac.doFinal(conteudo.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Falha ao assinar JWT.", ex);
        }
    }

    private static String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String escapeJson(String texto) {
        StringBuilder sb = new StringBuilder(texto.length());
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    public record TokenGerado(String token, long expiraEmEpochSeconds) {
    }

    public record JwtClaims(Long usuarioId, String login, String nomeCompleto, PerfilUsuario perfil, long exp) {
    }

    private static final class JsonReader {
        private final String src;
        private int pos;

        JsonReader(String src) {
            this.src = src;
        }

        Map<String, String> readFlatObject() {
            Map<String, String> map = new LinkedHashMap<>();
            skipWs();
            expect('{');
            skipWs();
            if (pos < src.length() && src.charAt(pos) == '}') {
                pos++;
                skipWs();
                if (pos != src.length()) {
                    throw new IllegalArgumentException("JSON inválido.");
                }
                return map;
            }
            while (true) {
                skipWs();
                String chave = readString();
                skipWs();
                expect(':');
                skipWs();
                if (pos >= src.length()) {
                    throw new IllegalArgumentException("JSON incompleto.");
                }
                String valor = src.charAt(pos) == '"' ? readString() : readNumber();
                map.put(chave, valor);
                skipWs();
                if (pos >= src.length()) {
                    throw new IllegalArgumentException("JSON incompleto.");
                }
                char sep = src.charAt(pos++);
                if (sep == '}') {
                    break;
                }
                if (sep != ',') {
                    throw new IllegalArgumentException("Separador inválido no JSON.");
                }
            }
            skipWs();
            if (pos != src.length()) {
                throw new IllegalArgumentException("Conteúdo extra após JSON.");
            }
            return map;
        }

        private String readString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < src.length()) {
                char c = src.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c < 0x20) {
                    throw new IllegalArgumentException("Caractere de controle no JSON.");
                }
                if (c == '\\') {
                    if (pos >= src.length()) {
                        throw new IllegalArgumentException("Escape incompleto no JSON.");
                    }
                    char e = src.charAt(pos++);
                    switch (e) {
                        case '"', '\\', '/' -> sb.append(e);
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (pos + 4 > src.length()) {
                                throw new IllegalArgumentException("Unicode inválido no JSON.");
                            }
                            String hex = src.substring(pos, pos + 4);
                            pos += 4;
                            sb.append((char) Integer.parseInt(hex, 16));
                        }
                        default -> throw new IllegalArgumentException("Escape inválido no JSON.");
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("String não fechada no JSON.");
        }

        private String readNumber() {
            int inicio = pos;
            if (pos < src.length() && src.charAt(pos) == '-') {
                pos++;
            }
            int inicioDigitos = pos;
            while (pos < src.length() && src.charAt(pos) >= '0' && src.charAt(pos) <= '9') {
                pos++;
            }
            if (pos == inicioDigitos) {
                throw new IllegalArgumentException("Número inválido no JSON.");
            }
            return src.substring(inicio, pos);
        }

        private void expect(char esperado) {
            if (pos >= src.length() || src.charAt(pos) != esperado) {
                throw new IllegalArgumentException("Caractere esperado: " + esperado);
            }
            pos++;
        }

        private void skipWs() {
            while (pos < src.length()) {
                char c = src.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                    pos++;
                } else {
                    break;
                }
            }
        }
    }
}