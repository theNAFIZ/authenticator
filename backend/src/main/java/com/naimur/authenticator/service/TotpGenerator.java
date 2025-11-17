package com.naimur.authenticator.service;

import org.apache.commons.codec.binary.Base32;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public class TotpGenerator {
    public static final int TOTP_DIGITS = 6;
    public static final int TOTP_INTERVAL = 30;

    public static String generate(String secret) {
        try {
            Base32 base32 = new Base32();
            byte[] bytes = base32.decode(secret);
            long timeCounter = System.currentTimeMillis() / 1000 / TOTP_INTERVAL;

            return generate(bytes, timeCounter);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String generate(byte[] secret, long timeCounter) throws NoSuchAlgorithmException, InvalidKeyException {
        byte[] data = ByteBuffer.allocate(8).putLong(timeCounter).array();

        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec(secret, "HmacSHA1"));
        byte[] hash = mac.doFinal(data);

        int offset = hash[hash.length - 1] & 0x0f;
        int binary = ((hash[offset] & 0x7F) << 24) |
                ((hash[offset + 1] & 0xFF) << 16) |
                ((hash[offset + 2] & 0xFF) << 8) |
                (hash[offset + 3] & 0xFF);

        int otp = binary % (int) Math.pow(10, TOTP_DIGITS);
        return String.format("%0" + TOTP_DIGITS + "d", otp);
    }

    public static int getRemainingSeconds() {
        return TOTP_INTERVAL - (int)((System.currentTimeMillis() / 1000) % TOTP_INTERVAL);
    }
}
