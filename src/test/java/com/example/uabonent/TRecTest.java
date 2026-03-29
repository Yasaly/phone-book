package com.example.uabonent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class TRecTest {
    @Test
    void shouldReturnName() {
        TRec record = new TRec("Anna", "123");

        String actual = record.name();

        assertEquals("Anna", actual);
    }

    @Test
    void shouldReturnNumber() {
        TRec record = new TRec("Anna", "123");

        String actual = record.number();

        assertEquals("123", actual);
    }

    @Test
    void shouldBeEqualWhenValuesAreSame() {
        TRec left = new TRec("Anna", "123");
        TRec right = new TRec("Anna", "123");

        boolean actual = left.equals(right);

        assertTrue(actual);
    }

    @Test
    void shouldHaveSameHashCodeWhenValuesAreSame() {
        TRec left = new TRec("Anna", "123");
        TRec right = new TRec("Anna", "123");

        int leftHash = left.hashCode();
        int rightHash = right.hashCode();

        assertEquals(leftHash, rightHash);
    }

    @Test
    void shouldReturnRecordString() {
        TRec record = new TRec("Anna", "123");

        String actual = record.toString();

        assertTrue(actual.contains("Anna"));
        assertTrue(actual.contains("123"));
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowWhenNameIsNull(String name) {
        Executable action = () -> new TRec(name, "123");

        assertThrows(NullPointerException.class, action);
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowWhenNumberIsNull(String number) {
        Executable action = () -> new TRec("Anna", number);

        assertThrows(NullPointerException.class, action);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void shouldAllowBlankName(String name) {
        TRec actual = new TRec(name, "123");

        assertEquals(name, actual.name());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void shouldAllowBlankNumber(String number) {
        TRec actual = new TRec("Anna", number);

        assertEquals(number, actual.number());
    }
}