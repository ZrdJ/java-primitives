package com.github.zrdj.java.primitives.bytes.encrypted;


import com.github.zrdj.java.primitives.bytes.Bytes;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;

import static com.github.zrdj.java.primitives.bytes.encrypted.AESEncryptedBytes.IV_LENGTH_BYTES;
import static com.github.zrdj.java.primitives.bytes.encrypted.AESEncryptedBytes.TAG_LENGTH_BITS;
import static com.github.zrdj.java.primitives.bytes.encrypted.AESEncryptedBytes.TRANSFORMATION;
import static com.github.zrdj.java.primitives.bytes.encrypted.AESEncryptedBytes.derivedKey;

public class AESDecryptedBytes extends Bytes.AbstractBytes {

    public AESDecryptedBytes(
            final Bytes value,
            final Bytes key,
            final Bytes salt
    ) {
        super(decrypt(value, key, salt));
    }

    private static byte[] decrypt(
            final Bytes value,
            final Bytes key,
            final Bytes salt
    ) {
        try {
            final byte[] bytes = value.bytes();
            final Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(
                    Cipher.DECRYPT_MODE,
                    derivedKey(key, salt),
                    new GCMParameterSpec(
                            TAG_LENGTH_BITS,
                            bytes,
                            0,
                            IV_LENGTH_BYTES
                    )
            );
            return cipher.doFinal(
                    bytes,
                    IV_LENGTH_BYTES,
                    bytes.length - IV_LENGTH_BYTES
            );
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
