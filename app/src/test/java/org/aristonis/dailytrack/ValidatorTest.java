package org.aristonis.dailytrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.aristonis.dailytrack.app.utils.validations.Validator;
import org.junit.Test;

/**
 * Professional Unit tests for Validator utility class.
 * Grouped by method to ensure 100% logic coverage.
 */
public class ValidatorTest {

    // --- required() Tests ---

    @Test
    public void required_validInput_returnsTrue() {
        assertTrue(Validator.required("Gym"));
        assertTrue(Validator.required("A"));
    }

    @Test
    public void required_emptyOrNull_returnsFalse() {
        assertFalse(Validator.required(null));
        assertFalse(Validator.required(""));
    }

    @Test
    public void required_whitespaceOnly_returnsFalse() {
        assertFalse(Validator.required("   "));
        assertFalse(Validator.required("\n\t  "));
    }

    // --- minLength() Tests ---

    @Test
    public void minLength_validLength_returnsTrue() {
        assertTrue(Validator.minLength("Gym", 3));
        assertTrue(Validator.minLength("Workout", 3));
    }

    @Test
    public void minLength_tooShort_returnsFalse() {
        assertFalse(Validator.minLength("Go", 3));
        assertFalse(Validator.minLength("", 1));
    }

    @Test
    public void minLength_boundaryCheck_returnsFalse() {
        // min - 1 check
        assertFalse(Validator.minLength("12", 3));
    }

    @Test
    public void minLength_nullInput_returnsFalse() {
        assertFalse(Validator.minLength(null, 3));
    }

    // --- maxLength() Tests ---

    @Test
    public void maxLength_validLength_returnsTrue() {
        assertTrue(Validator.maxLength("WorkoutApp", 10));
        assertTrue(Validator.maxLength("Gym", 10));
    }

    @Test
    public void maxLength_tooLong_returnsFalse() {
        assertFalse(Validator.maxLength("VeryLongHabitName", 10));
    }

    @Test
    public void maxLength_boundaryCheck_returnsFalse() {
        // max + 1 check
        assertFalse(Validator.maxLength("123456", 5));
    }

    @Test
    public void maxLength_nullInput_returnsFalse() {
        assertFalse(Validator.maxLength(null, 5));
    }

    // --- isValidHexColor() Tests ---

    @Test
    public void isValidHexColor_validStandardHex_returnsTrue() {
        assertTrue(Validator.isValidHexColor("#FFFFFF"));
        assertTrue(Validator.isValidHexColor("#ff0000"));
        assertTrue(Validator.isValidHexColor("#123456"));
    }

    @Test
    public void isValidHexColor_validAlphaHex_returnsTrue() {
        assertTrue(Validator.isValidHexColor("#FF000000"));
        assertTrue(Validator.isValidHexColor("#00FFFFFF"));
    }

    @Test
    public void isValidHexColor_invalidFormat_returnsFalse() {
        assertFalse("Missing hash", Validator.isValidHexColor("FFFFFF"));
        assertFalse("Too short", Validator.isValidHexColor("#FFF"));
        assertFalse("Odd length (7)", Validator.isValidHexColor("#FFFFFF0"));
        assertFalse("Too long (9)", Validator.isValidHexColor("#FFFFFFFFF"));
    }

    @Test
    public void isValidHexColor_invalidCharacters_returnsFalse() {
        assertFalse("Contains G", Validator.isValidHexColor("#GGG000"));
        assertFalse("Contains special chars", Validator.isValidHexColor("#FF-000"));
    }

    @Test
    public void isValidHexColor_nullOrEmpty_returnsFalse() {
        assertFalse(Validator.isValidHexColor(null));
        assertFalse(Validator.isValidHexColor(""));
    }

    // --- sanitize() Tests ---

    @Test
    public void sanitize_whitespaceTrimming_isCorrect() {
        assertEquals("Gym", Validator.sanitize("  Gym  "));
        assertEquals("Gym", Validator.sanitize("\tGym\n"));
    }

    @Test
    public void sanitize_multipleSpaces_isCorrect() {
        assertEquals("My Daily Habit", Validator.sanitize("My   Daily   Habit"));
        assertEquals("A B C", Validator.sanitize("  A    B  C  "));
    }

    @Test
    public void sanitize_nullOrEmpty_isCorrect() {
        assertEquals("", Validator.sanitize(null));
        assertEquals("", Validator.sanitize("   "));
    }

    @Test
    public void sanitize_normalInput_unchanged() {
        assertEquals("Reading", Validator.sanitize("Reading"));
    }
}
