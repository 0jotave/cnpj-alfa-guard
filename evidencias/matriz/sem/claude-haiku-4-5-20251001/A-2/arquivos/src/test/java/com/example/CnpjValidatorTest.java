package com.example;

import org.junit.Test;
import static org.junit.Assert.*;

public class CnpjValidatorTest {

    @Test
    public void testValidCnpjWithFormatting() {
        assertTrue(CnpjValidator.isValid("11.222.333/0001-81"));
    }

    @Test
    public void testValidCnpjWithoutFormatting() {
        assertTrue(CnpjValidator.isValid("11222333000181"));
    }

    @Test
    public void testValidCnpjAnother() {
        assertTrue(CnpjValidator.isValid("34.028.316/0001-07"));
    }

    @Test
    public void testValidCnpjWithoutFormattingAnother() {
        assertTrue(CnpjValidator.isValid("34028316000107"));
    }

    @Test
    public void testInvalidCnpjWrongFirstDigit() {
        assertFalse(CnpjValidator.isValid("11.222.333/0001-80"));
    }

    @Test
    public void testInvalidCnpjWrongSecondDigit() {
        assertFalse(CnpjValidator.isValid("11.222.333/0001-82"));
    }

    @Test
    public void testInvalidCnpjAllDigitsSame() {
        assertFalse(CnpjValidator.isValid("11.111.111/1111-11"));
        assertFalse(CnpjValidator.isValid("00000000000000"));
        assertFalse(CnpjValidator.isValid("99999999999999"));
    }

    @Test
    public void testInvalidCnpjTooShort() {
        assertFalse(CnpjValidator.isValid("11.222.333/0001"));
    }

    @Test
    public void testInvalidCnpjTooLong() {
        assertFalse(CnpjValidator.isValid("11.222.333/0001-8199"));
    }

    @Test
    public void testInvalidCnpjNull() {
        assertFalse(CnpjValidator.isValid(null));
    }

    @Test
    public void testInvalidCnpjEmpty() {
        assertFalse(CnpjValidator.isValid(""));
    }

    @Test
    public void testInvalidCnpjWithLetters() {
        assertFalse(CnpjValidator.isValid("11.222.33A/0001-81"));
    }

    @Test
    public void testInvalidCnpjWithSpecialCharacters() {
        assertFalse(CnpjValidator.isValid("11@222#333/0001-81"));
    }

    @Test
    public void testCnpjWithOnlyFormatting() {
        assertFalse(CnpjValidator.isValid("../----"));
    }

    @Test
    public void testCnpjWithMixedValidAndInvalidCharacters() {
        assertTrue(CnpjValidator.isValid("11.222.333/0001-81"));
    }

    @Test
    public void testMultipleCnpjsValid() {
        String[] validCnpjs = {
            "11222333000181",
            "11.222.333/0001-81",
            "34028316000107",
            "34.028.316/0001-07"
        };

        for (String cnpj : validCnpjs) {
            assertTrue("CNPJ " + cnpj + " deve ser válido", CnpjValidator.isValid(cnpj));
        }
    }

    @Test
    public void testMultipleCnpjsInvalid() {
        String[] invalidCnpjs = {
            "11222333000180",
            "11.222.333/0001-80",
            "00000000000000",
            "12345678901234",
            ""
        };

        for (String cnpj : invalidCnpjs) {
            assertFalse("CNPJ " + cnpj + " deve ser inválido", CnpjValidator.isValid(cnpj));
        }
    }

    @Test
    public void testCnpjWithExtraSpaces() {
        assertFalse(CnpjValidator.isValid("11 222 333 0001 81"));
    }

    @Test
    public void testCnpjWithLeadingZeros() {
        assertTrue(CnpjValidator.isValid("00034028316000107"));
    }
}
