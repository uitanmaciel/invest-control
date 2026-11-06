package br.com.investcontrol.infrastructure.clients.services;

import br.com.investcontrol.domain.clients.services.CpfProtector;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

public class HmacCpfProtector implements CpfProtector {

    private final byte[] key;

    public HmacCpfProtector(String key) {
        this.key = key.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String protect(String cpf) {
        String digitsOnly = cpf.replaceAll("\\D", "");
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(digitsOnly.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC-SHA256 unavailable", e);
        }
    }
}
