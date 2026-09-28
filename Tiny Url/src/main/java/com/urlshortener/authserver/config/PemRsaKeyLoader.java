package com.urlshortener.authserver.config;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Component
public class PemRsaKeyLoader {

    public RSAPrivateKey loadPrivateKey(String privateKeyPath) {
        try {
            byte[] keyBytes = decodePem(
                    Files.readString(Path.of(privateKeyPath)),
                    "PRIVATE KEY"
            );

            KeyFactory keyFactory = KeyFactory.getInstance("RSA");

            return (RSAPrivateKey) keyFactory.generatePrivate(
                    new PKCS8EncodedKeySpec(keyBytes)
            );
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to read RSA private key from " + privateKeyPath,
                    exception
            );
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to parse RSA private key from " + privateKeyPath,
                    exception
            );
        }
    }

    public RSAPublicKey loadPublicKey(String publicKeyPath) {
        try {
            byte[] keyBytes = decodePem(
                    Files.readString(Path.of(publicKeyPath)),
                    "PUBLIC KEY"
            );

            KeyFactory keyFactory = KeyFactory.getInstance("RSA");

            return (RSAPublicKey) keyFactory.generatePublic(
                    new X509EncodedKeySpec(keyBytes)
            );
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to read RSA public key from " + publicKeyPath,
                    exception
            );
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to parse RSA public key from " + publicKeyPath,
                    exception
            );
        }
    }

    private byte[] decodePem(String pem, String keyType) {
        String header = "-----BEGIN " + keyType + "-----";
        String footer = "-----END " + keyType + "-----";

        if (!pem.contains(header) || !pem.contains(footer)) {
            throw new IllegalArgumentException(
                    "PEM does not contain a valid " + keyType + " header and footer"
            );
        }

        String base64 = pem
                .replace(header, "")
                .replace(footer, "")
                .replaceAll("\\s", "");

        return Base64.getDecoder().decode(base64);
    }
}
