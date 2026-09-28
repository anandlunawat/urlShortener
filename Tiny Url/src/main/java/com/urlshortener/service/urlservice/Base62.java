package com.urlshortener.service.urlservice;

public class Base62 {

    private static final String CHARACTERS =
            "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    public static String encode(long number) {

        if (number == 0) {
            return "0";
        }

        StringBuilder result = new StringBuilder();

        while (number > 0) {
            int remainder = (int) (number % 62);
            result.append(CHARACTERS.charAt(remainder));
            number /= 62;
        }

        return result.reverse().toString();
    }

    public static long decode(String value) {

        long result = 0;

        for (char c : value.toCharArray()) {

            int index = CHARACTERS.indexOf(c);

            if (index == -1) {
                throw new IllegalArgumentException(
                        "Invalid Base62 character: " + c
                );
            }

            result = result * 62 + index;
        }

        return result;
    }
    
}
