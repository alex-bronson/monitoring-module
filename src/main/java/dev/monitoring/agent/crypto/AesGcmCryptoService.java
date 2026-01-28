package dev.monitoring.agent.crypto;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.ByteBuffer;
import java.security.SecureRandom;

@Service
public class AesGcmCryptoService implements CryptoService {

    private static final int IV_LENGTH = 12;
    private static final int TAG_BITS = 128;

    private final SecretKey key;
    private final SecureRandom secureRandom = new SecureRandom();

    public AesGcmCryptoService(KeyFileService keyFileService) {
        this.key = keyFileService.loadOrCreateKey();
    }

    /**
     * Выполняет encrypt.
     */
    @Override
    public byte[] encrypt(byte[] plain) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] ct = cipher.doFinal(plain);
            return ByteBuffer.allocate(1 + iv.length + ct.length)
                    .put((byte) 1)
                    .put(iv)
                    .put(ct)
                    .array();
        } catch (Exception e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    /**
     * Выполняет decrypt.
     */
    @Override
    public byte[] decrypt(byte[] cipherBytes) {
        try {
            ByteBuffer buf = ByteBuffer.wrap(cipherBytes);
            byte version = buf.get();
            if (version != 1) {
                throw new IllegalArgumentException("Unsupported cipher version: " + version);
            }
            byte[] iv = new byte[IV_LENGTH];
            buf.get(iv);
            byte[] ct = new byte[buf.remaining()];
            buf.get(ct);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            return cipher.doFinal(ct);
        } catch (Exception e) {
            throw new IllegalStateException("Decryption failed", e);
        }
    }
}
