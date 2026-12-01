import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CNPJ Validator Tests")
class CNPJValidatorTest {

    @Test
    @DisplayName("Should validate a valid CNPJ without formatting")
    void shouldValidateValidCNPJWithoutFormatting() {
        assertTrue(CNPJValidator.isValid("11222333000181"));
    }

    @Test
    @DisplayName("Should validate a valid CNPJ with formatting")
    void shouldValidateValidCNPJWithFormatting() {
        assertTrue(CNPJValidator.isValid("11.222.333/0001-81"));
    }

    @Test
    @DisplayName("Should validate another valid CNPJ")
    void shouldValidateAnotherValidCNPJ() {
        assertTrue(CNPJValidator.isValid("34.028.316/0001-86"));
    }

    @Test
    @DisplayName("Should reject null CNPJ")
    void shouldRejectNullCNPJ() {
        assertFalse(CNPJValidator.isValid(null));
    }

    @Test
    @DisplayName("Should reject empty CNPJ")
    void shouldRejectEmptyCNPJ() {
        assertFalse(CNPJValidator.isValid(""));
    }

    @Test
    @DisplayName("Should reject CNPJ with less than 14 digits")
    void shouldRejectCNPJWithLessThan14Digits() {
        assertFalse(CNPJValidator.isValid("1122233300018"));
    }

    @Test
    @DisplayName("Should reject CNPJ with more than 14 digits")
    void shouldRejectCNPJWithMoreThan14Digits() {
        assertFalse(CNPJValidator.isValid("112223330001811"));
    }

    @Test
    @DisplayName("Should reject CNPJ with all same digits")
    void shouldRejectCNPJWithAllSameDigits() {
        assertFalse(CNPJValidator.isValid("11111111111111"));
        assertFalse(CNPJValidator.isValid("00000000000000"));
        assertFalse(CNPJValidator.isValid("99999999999999"));
    }

    @Test
    @DisplayName("Should reject CNPJ with invalid first check digit")
    void shouldRejectCNPJWithInvalidFirstCheckDigit() {
        assertFalse(CNPJValidator.isValid("11222333000182"));
    }

    @Test
    @DisplayName("Should reject CNPJ with invalid second check digit")
    void shouldRejectCNPJWithInvalidSecondCheckDigit() {
        assertFalse(CNPJValidator.isValid("11222333000180"));
    }

    @Test
    @DisplayName("Should reject CNPJ with letters")
    void shouldRejectCNPJWithLetters() {
        assertFalse(CNPJValidator.isValid("1122233300018A"));
    }

    @Test
    @DisplayName("Should reject CNPJ with special characters only")
    void shouldRejectCNPJWithSpecialCharactersOnly() {
        assertFalse(CNPJValidator.isValid(".-/-"));
    }

    @Test
    @DisplayName("Should format a valid CNPJ without formatting")
    void shouldFormatValidCNPJWithoutFormatting() {
        String formatted = CNPJValidator.format("11222333000181");
        assertEquals("11.222.333/0001-81", formatted);
    }

    @Test
    @DisplayName("Should format a valid CNPJ with formatting")
    void shouldFormatValidCNPJWithFormatting() {
        String formatted = CNPJValidator.format("11.222.333/0001-81");
        assertEquals("11.222.333/0001-81", formatted);
    }

    @Test
    @DisplayName("Should return null when formatting null CNPJ")
    void shouldReturnNullWhenFormattingNullCNPJ() {
        assertNull(CNPJValidator.format(null));
    }

    @Test
    @DisplayName("Should return null when formatting CNPJ with invalid length")
    void shouldReturnNullWhenFormattingCNPJWithInvalidLength() {
        assertNull(CNPJValidator.format("1122233300018"));
        assertNull(CNPJValidator.format("112223330001811"));
    }

    @Test
    @DisplayName("Should format CNPJ even if not valid")
    void shouldFormatCNPJEvenIfNotValid() {
        String formatted = CNPJValidator.format("11222333000182");
        assertEquals("11.222.333/0001-82", formatted);
    }

    @Test
    @DisplayName("Should handle CNPJ with mixed formatting")
    void shouldHandleCNPJWithMixedFormatting() {
        assertTrue(CNPJValidator.isValid("11-222-333-0001-81"));
        assertTrue(CNPJValidator.isValid("11 222 333 0001 81"));
    }
}
