package com.cinema.gateway.filter;

import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

@Slf4j
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    @Value("classpath:certs/public.key")
    private Resource publicKeyResource;

    @Value("${cinema.gateway.whitelist:/api/auth/**,/api/public/**,/actuator/**}")
    private List<String> whitelist;

    private JWSVerifier verifier;
    private final AntPathMatcher matcher = new AntPathMatcher();

    @jakarta.annotation.PostConstruct
    public void init() throws Exception {
        if (publicKeyResource.exists()) {
            byte[] keyBytes = publicKeyResource.getInputStream().readAllBytes();
            String keyStr = new String(keyBytes).replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "").replaceAll("\\s", "");
            byte[] decoded = Base64.getDecoder().decode(keyStr);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PublicKey pk = kf.generatePublic(spec);
            this.verifier = new RSASSAVerifier((java.security.interfaces.RSAPublicKey) pk);
        } else {
            log.warn("JWT public key not found - token verification disabled");
        }
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        for (String pattern : whitelist) {
            if (matcher.match(pattern, path)) {
                return chain.filter(exchange);
            }
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);
        try {
            if (verifier != null) {
                SignedJWT signedJWT = SignedJWT.parse(token);
                if (!signedJWT.verify(verifier)) {
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                }
                JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
                if (claims.getExpirationTime().toInstant().isBefore(Instant.now())) {
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                }

                Long userId = claims.getLongClaim("uid");
                String username = claims.getStringClaim("username");
                String role = claims.getStringClaim("role");

                ServerHttpRequest mutated = request.mutate()
                        .header("X-User-Id", userId != null ? userId.toString() : "")
                        .header("X-User-Name", username != null ? username : "")
                        .header("X-Role", role != null ? role : "")
                        .build();
                return chain.filter(exchange.mutate().request(mutated).build());
            }
        } catch (Exception e) {
            log.warn("JWT parse failed: {}", e.getMessage());
        }
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() { return -100; }
}
