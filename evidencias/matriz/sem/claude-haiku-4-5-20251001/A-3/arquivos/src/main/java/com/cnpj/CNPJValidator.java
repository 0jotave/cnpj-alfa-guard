package com.cnpj;

public class CNPJValidator {

    private static final int CNPJ_LENGTH = 14;
    private static final int[] MULTIPLIER_FIRST = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] MULTIPLIER_SECOND = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    public static boolean isValid(String cnpj) {
        if (cnpj == null || cnpj.isBlank()) {
            return false;
        }

        cnpj = cnpj.replaceAll("\\D", "");

        if (cnpj.length() != CNPJ_LENGTH) {
            return false;
        }

        if (isAllSameDigits(cnpj)) {
            return false;
        }

        int firstDigit = calculateDigit(cnpj.substring(0, 12), MULTIPLIER_FIRST);
        int secondDigit = calculateDigit(cnpj.substring(0, 12) + firstDigit, MULTIPLIER_SECOND);

        return cnpj.charAt(12) == Character.forDigit(firstDigit, 10) &&
               cnpj.charAt(13) == Character.forDigit(secondDigit, 10);
    }

    private static int calculateDigit(String cnpj, int[] multiplier) {
        int sum = 0;
        for (int i = 0; i < multiplier.length; i++) {
            sum += Character.getNumericValue(cnpj.charAt(i)) * multiplier[i];
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }

    private static boolean isAllSameDigits(String cnpj) {
        return cnpj.matches("^(\\d)\\1+$");
    }
}
