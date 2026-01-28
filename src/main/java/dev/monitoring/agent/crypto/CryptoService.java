package dev.monitoring.agent.crypto;

public interface CryptoService {
    /**
     * Выполняет encrypt.
     */
    byte[] encrypt(byte[] plain);
    /**
     * Выполняет decrypt.
     */
    byte[] decrypt(byte[] cipher);
}
