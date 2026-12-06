package com.github.zrdj.java.primitives.bytes.encrypted;


import com.github.zrdj.java.primitives.bytes.Bytes;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;

public class AESEncryptedBytes extends Bytes.AbstractBytes {

    static final String TRANSFORMATION = "AES/GCM/NoPadding";
    static final int KEY_DERIVATION_ITERATIONS = 600_000;
    static final int KEY_LENGTH_BITS = 256;
    static final int IV_LENGTH_BYTES = 12;
    static final int TAG_LENGTH_BITS = 128;

    private static final SecureRandom RANDOM = new SecureRandom();

    public AESEncryptedBytes(
            final Bytes value,
            final Bytes key,
            final Bytes salt
    ) {
        super(encrypt(value, key, salt));
    }

    static SecretKey derivedKey(final Bytes key, final Bytes salt) throws GeneralSecurityException {
        final PBEKeySpec spec = new PBEKeySpec(
                key.asString().toCharArray(),
                salt.bytes(),
                KEY_DERIVATION_ITERATIONS,
                KEY_LENGTH_BITS
        );
        try {
            final SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
        } finally {
            spec.clearPassword();
        }
    }

    private static byte[] encrypt(
            final Bytes value,
            final Bytes key,
            final Bytes salt
    ) {
        try {
            final byte[] iv = new byte[IV_LENGTH_BYTES];
            RANDOM.nextBytes(iv);
            final Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    derivedKey(key, salt),
                    new GCMParameterSpec(TAG_LENGTH_BITS, iv)
            );
            final byte[] ciphertextAndTag = cipher.doFinal(value.bytes());
            final byte[] result = new byte[iv.length + ciphertextAndTag.length];
            System.arraycopy(iv, 0, result, 0, iv.length);
            System.arraycopy(
                    ciphertextAndTag,
                    0,
                    result,
                    iv.length,
                    ciphertextAndTag.length
            );
            return result;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
