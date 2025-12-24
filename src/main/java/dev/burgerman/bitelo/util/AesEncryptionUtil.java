package dev.burgerman.bitelo.util;

import javax.crypto.*;
import javax.crypto.spec.*;

import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.DomainException;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

public abstract class AesEncryptionUtil {
    private static final String AES_ALGO = "AES/GCM/NoPadding";
    private static final int KEY_SIZE = 256;
    private static final int IV_SIZE = 12;
    private static final int SALT_SIZE = 16;
    private static final int TAG_LENGTH = 128;
    private static final int ITERATIONS = 65536;

    private static SecretKey deriveKey(char[] password, byte[] salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_SIZE);
        return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
    }

    public static String encrypt(String privateKey, String password) throws Exception {

        byte[] salt = SecureRandom.getInstanceStrong().generateSeed(SALT_SIZE);
        byte[] iv = SecureRandom.getInstanceStrong().generateSeed(IV_SIZE);

        SecretKey key = deriveKey(password.toCharArray(), salt);

        Cipher cipher = Cipher.getInstance(AES_ALGO);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));

        byte[] cipherText = cipher.doFinal(privateKey.getBytes(StandardCharsets.UTF_8));

        ByteBuffer buffer = ByteBuffer.allocate(salt.length + iv.length + cipherText.length);
        buffer.put(salt);
        buffer.put(iv);
        buffer.put(cipherText);

        return Base64.getEncoder().encodeToString(buffer.array());
    }

    public static String decrypt(String encrypted, String password) {
        try {
            byte[] decoded = Base64.getDecoder().decode(encrypted);
            ByteBuffer buffer = ByteBuffer.wrap(decoded);

            byte[] salt = new byte[SALT_SIZE];
            byte[] iv = new byte[IV_SIZE];
            byte[] cipherText = new byte[buffer.remaining() - SALT_SIZE - IV_SIZE];

            buffer.get(salt);
            buffer.get(iv);
            buffer.get(cipherText);

            SecretKey key = deriveKey(password.toCharArray(), salt);

            Cipher cipher = Cipher.getInstance(AES_ALGO);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));

            return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new DomainException("Failed to decrypt", DomainErrorType.DECRYPT_FAILED);
        }
    }
}
