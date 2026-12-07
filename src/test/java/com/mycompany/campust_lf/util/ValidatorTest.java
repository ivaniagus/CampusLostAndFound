package com.mycompany.campust_lf.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {
    @Test void acceptsValidPhone() { assertDoesNotThrow(() -> Validator.validatePhone("081234567890")); }
    @Test void rejectsPhoneWithLetters() { assertThrows(IllegalArgumentException.class, () -> Validator.validatePhone("08123abc")); }
    @Test void acceptsValidEmail() { assertDoesNotThrow(() -> Validator.validateEmail("user@example.com")); }
    @Test void rejectsInvalidEmail() { assertThrows(IllegalArgumentException.class, () -> Validator.validateEmail("userexample.com")); }
    @Test void rejectsNullRequiredText() { assertThrows(IllegalArgumentException.class, () -> Validator.requireText(null, "Nama")); }
}
