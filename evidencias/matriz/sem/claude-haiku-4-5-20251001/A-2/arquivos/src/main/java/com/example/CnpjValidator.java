package com.example;

public class CnpjValidator {

    private static final int CNPJ_LENGTH = 14;

    public static boolean isValid(String cnpj) {
        if (cnpj == null) {
            return false;
        }

        String cleanCnpj = cnpj.replaceAll("[^0-9]", "");

        if (cleanCnpj.length() != CNPJ_LENGTH) {
            return false;
        }

        if (isAllDigitsSame(cleanCnpj)) {
            return false;
        }

        int firstDigit = calculateDigit(cleanCnpj, 0);
        int secondDigit = calculateDigit(cleanCnpj, 1);

        return firstDigit == Integer.parseInt(String.valueOf(cleanCnpj.charAt(12))) &&
               secondDigit == Integer.parseInt(String.valueOf(cleanCnpj.charAt(13)));
    }

    private static boolean isAllDigitsSame(String cnpj) {
        return cnpj.matches("(\\d)\\1{13}");
    }

    private static int calculateDigit(String cnpj, int position) {
        int[] multipliers = position == 0
                ? new int[]{5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2}
                : new int[]{6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3};

        int sum = 0;
        for (int i = 0; i < multipliers.length; i++) {
            sum += Integer.parseInt(String.valueOf(cnpj.charAt(i))) * multipliers[i];
        }

        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
