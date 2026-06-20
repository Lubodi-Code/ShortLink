package com.lubodi.shortlink.util;

/**
 * Base62 encoder/decoder using the alphabet {@code 0-9a-zA-Z}.
 *
 * <p>Codes are derived from the database-generated auto-increment id, which
 * guarantees collision-free short codes without any retry loop.</p>
 */
public final class Base62 {

    private static final String ALPHABET =
            "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = ALPHABET.length();

    private Base62() {
    }

    /**
     * Encodes a non-negative number into a Base62 string.
     *
     * @param value the value to encode (must be {@code >= 0})
     * @return the Base62 representation; {@code "0"} when value is 0
     */
    public static String encode(long value) {
        if (value < 0) {
            throw new IllegalArgumentException("value must be non-negative: " + value);
        }
        if (value == 0) {
            return String.valueOf(ALPHABET.charAt(0));
        }
        StringBuilder sb = new StringBuilder();
        while (value > 0) {
            int remainder = (int) (value % BASE);
            sb.append(ALPHABET.charAt(remainder));
            value /= BASE;
        }
        return sb.reverse().toString();
    }

    /**
     * Decodes a Base62 string back into its numeric value.
     *
     * @param code the Base62 string
     * @return the decoded value
     */
    public static long decode(String code) {
        long value = 0;
        for (int i = 0; i < code.length(); i++) {
            int digit = ALPHABET.indexOf(code.charAt(i));
            if (digit < 0) {
                throw new IllegalArgumentException("Invalid Base62 character: " + code.charAt(i));
            }
            value = value * BASE + digit;
        }
        return value;
    }
}
