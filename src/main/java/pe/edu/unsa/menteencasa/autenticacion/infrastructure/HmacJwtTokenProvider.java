package pe.edu.unsa.menteencasa.autenticacion.infrastructure;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import pe.edu.unsa.menteencasa.autenticacion.application.JwtClaims;
import pe.edu.unsa.menteencasa.autenticacion.application.JwtTokenPort;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class HmacJwtTokenProvider implements JwtTokenPort {
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    private final byte[] secretKeyBytes;
    private final long expirationSeconds;
    private final Clock clock;
    private final ObjectMapper objectMapper;
    private final Map<UUID, Long> tokensRevocados = new ConcurrentHashMap<>();

    public HmacJwtTokenProvider(String secretKey, long expirationSeconds) {
        this(secretKey, expirationSeconds, Clock.systemUTC());
    }

    public HmacJwtTokenProvider(String secretKey, long expirationSeconds, Clock clock) {
        if (secretKey == null || secretKey.trim().length() < 32) {
            throw new IllegalArgumentException("La clave secreta JWT debe tener al menos 32 caracteres.");
        }
        if (expirationSeconds <= 0) {
            throw new IllegalArgumentException("El tiempo de expiración JWT debe ser positivo.");
        }
        this.secretKeyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = expirationSeconds;
        this.clock = Objects.requireNonNull(clock, "clock es obligatorio");
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String generarToken(UUID estudianteId, String codigoUniversitario, String rol) {
        Objects.requireNonNull(estudianteId, "estudianteId es obligatorio");
        if (codigoUniversitario == null || codigoUniversitario.isBlank()) {
            throw new IllegalArgumentException("codigoUniversitario es obligatorio");
        }
        if (rol == null || rol.isBlank()) {
            throw new IllegalArgumentException("rol es obligatorio");
        }
        long now = Instant.now(clock).getEpochSecond();
        long exp = now + expirationSeconds;
        UUID tokenId = UUID.randomUUID();

        Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", codigoUniversitario.trim());
        payload.put("estudianteId", estudianteId.toString());
        payload.put("rol", rol.trim());
        payload.put("jti", tokenId.toString());
        payload.put("iat", now);
        payload.put("exp", exp);

        try {
            String h = URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(header));
            String p = URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(payload));
            String input = h + "." + p;
            return input + "." + firmar(input);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el token JWT.", e);
        }
    }

    @Override
    public Optional<JwtClaims> validarToken(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        String[] parts = token.trim().split("\\.");
        if (parts.length != 3) return Optional.empty();
        try {
            String input = parts[0] + "." + parts[1];
            if (!MessageDigest.isEqual(firmar(input).getBytes(StandardCharsets.UTF_8), parts[2].getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }
            Map<String, Object> header = objectMapper.readValue(URL_DECODER.decode(parts[0]), new TypeReference<>() {});
            if (!"HS256".equals(header.get("alg"))) return Optional.empty();

            Map<String, Object> payload = objectMapper.readValue(URL_DECODER.decode(parts[1]), new TypeReference<>() {});
            String sub = Objects.toString(payload.get("sub"), null);
            String estStr = Objects.toString(payload.get("estudianteId"), null);
            String rol = Objects.toString(payload.get("rol"), null);
            String jtiStr = Objects.toString(payload.get("jti"), null);
            Number iatNum = (Number) payload.get("iat");
            Number expNum = (Number) payload.get("exp");
            if (sub == null || estStr == null || rol == null || rol.isBlank() || jtiStr == null || iatNum == null || expNum == null) {
                return Optional.empty();
            }

            long now = Instant.now(clock).getEpochSecond();
            long exp = expNum.longValue();
            if (now >= exp) return Optional.empty();

            UUID tokenId = UUID.fromString(jtiStr);
            tokensRevocados.entrySet().removeIf(entry -> entry.getValue() <= now);
            if (tokensRevocados.containsKey(tokenId)) return Optional.empty();

            return Optional.of(new JwtClaims(tokenId, UUID.fromString(estStr), sub, rol, iatNum.longValue(), exp));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public void revocarToken(String token) {
        validarToken(token).ifPresent(c -> tokensRevocados.put(c.tokenId(), c.expiresAtEpochSeconds()));
    }

    @Override
    public long getExpirationSeconds() { return expirationSeconds; }

    private String firmar(String data) throws GeneralSecurityException {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(new SecretKeySpec(secretKeyBytes, HMAC_ALGORITHM));
        return URL_ENCODER.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }
}
