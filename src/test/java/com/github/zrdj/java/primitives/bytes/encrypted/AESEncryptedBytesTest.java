package com.github.zrdj.java.primitives.bytes.encrypted;

import com.github.zrdj.java.primitives.bytes.Bytes;
import org.junit.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class AESEncryptedBytesTest {

    private static final Bytes SALT = Bytes.of("saltsalt");
    private static final Bytes VALUE = Bytes.of("top secret message");

    // [impl->req~cryptographic-byte-transforms.aes-encrypt-decrypt~2]
    @Test
    public void roundTripReturnsOriginalForAnyKeyLength() {
        for (final String keyText : Arrays.asList("k", "0123456789abcdef", "0123456789".repeat(10))) {
            final Bytes key = Bytes.of(keyText);

            final Bytes decrypted = VALUE.encryptAES(key, SALT).decryptAES(key, SALT);

            assertThat(decrypted).isEqualTo(VALUE);
        }
    }

    // [impl->req~cryptographic-byte-transforms.aes-encrypt-decrypt~2]
    @Test
    public void encryptingTwiceYieldsDifferentBytes() {
        final Bytes key = Bytes.of("0123456789abcdef");

        final Bytes first = VALUE.encryptAES(key, SALT);
        final Bytes second = VALUE.encryptAES(key, SALT);

        assertThat(first).isNotEqualTo(second);
        assertThat(first.bytes().length).isEqualTo(12 + VALUE.bytes().length + 16);
        assertThat(second.bytes().length).isEqualTo(12 + VALUE.bytes().length + 16);
    }

    // [impl->req~cryptographic-byte-transforms.aes-encrypt-decrypt~2]
    @Test
    public void decryptingWithWrongKeyThrows() {
        final Bytes encrypted = VALUE.encryptAES(Bytes.of("0123456789abcdef"), SALT);
        final Bytes otherKey = Bytes.of("fedcba9876543210");

        assertThatThrownBy(() -> encrypted.decryptAES(otherKey, SALT))
                .isInstanceOf(IllegalStateException.class)
                .hasCauseInstanceOf(Exception.class);
    }

    // [impl->req~cryptographic-byte-transforms.aes-encrypt-decrypt~2]
    @Test
    public void decryptingTamperedCiphertextThrows() {
        final Bytes key = Bytes.of("0123456789abcdef");
        final byte[] tampered = VALUE.encryptAES(key, SALT).bytes().clone();
        tampered[tampered.length - 1] ^= 1;

        assertThatThrownBy(() -> Bytes.of(tampered).decryptAES(key, SALT))
                .isInstanceOf(IllegalStateException.class)
                .hasCauseInstanceOf(Exception.class);
    }
}
