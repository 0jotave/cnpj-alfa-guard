package com.cnpj;

import org.junit.Test;
import static org.junit.Assert.*;

public class CNPJValidatorTest {

    @Test
    public void testValidCNPJ() {
        assertTrue(CNPJValidator.isValid("11222333000181"));
    }

    @Test
    public void testValidCNPJWithFormatting() {
        assertTrue(CNPJValidator.isValid("11.222.333/0001-81"));
    }

    @Test
    public void testValidCNPJ2() {
        assertTrue(CNPJValidator.isValid("11444777000161"));
    }

    @Test
    public void testValidCNPJ2WithFormatting() {
        assertTrue(CNPJValidator.isValid("11.444.777/0001-61"));
    }

    @Test
    public void testInvalidCNPJWrongLength() {
        assertFalse(CNPJValidator.isValid("112223330001"));
    }

    @Test
    public void testInvalidCNPJWrongDigit() {
        assertFalse(CNPJValidator.isValid("11222333000182"));
    }

    @Test
    public void testInvalidCNPJAllZeros() {
        assertFalse(CNPJValidator.isValid("00000000000000"));
    }

    @Test
    public void testInvalidCNPJAllOnes() {
        assertFalse(CNPJValidator.isValid("11111111111111"));
    }

    @Test
    public void testInvalidCNPJAllTwos() {
        assertFalse(CNPJValidator.isValid("22222222222222"));
    }

    @Test
    public void testInvalidCNPJAllNines() {
        assertFalse(CNPJValidator.isValid("99999999999999"));
    }

    @Test
    public void testInvalidCNPJNull() {
        assertFalse(CNPJValidator.isValid(null));
    }

    @Test
    public void testInvalidCNPJEmpty() {
        assertFalse(CNPJValidator.isValid(""));
    }

    @Test
    public void testInvalidCNPJBlank() {
        assertFalse(CNPJValidator.isValid("   "));
    }

    @Test
    public void testInvalidCNPJOnlyLetters() {
        assertFalse(CNPJValidator.isValid("abcdefghijklmn"));
    }

    @Test
    public void testInvalidCNPJMixedWithLetters() {
        assertFalse(CNPJValidator.isValid("1122233300018A"));
    }

    @Test
    public void testCNPJWithSpecialCharacters() {
        assertTrue(CNPJValidator.isValid("11.222.333/0001-81"));
    }

    @Test
    public void testCNPJWithSpaces() {
        assertFalse(CNPJValidator.isValid("11222333 0001 81"));
    }

    @Test
    public void testInvalidCNPJFirstDigitWrong() {
        assertFalse(CNPJValidator.isValid("11222333000281"));
    }

    @Test
    public void testInvalidCNPJSecondDigitWrong() {
        assertFalse(CNPJValidator.isValid("11222333000182"));
    }
}
