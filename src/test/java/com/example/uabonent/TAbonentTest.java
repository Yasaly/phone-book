package com.example.uabonent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

class TAbonentTest {
    @Test
    void shouldCreateEmptyRecordByDefaultConstructor() {
        TAbonent abonent = new TAbonent();

        TRec actual = abonent.read();

        assertEquals("", actual.name());
        assertEquals("", actual.number());
    }

    @Test
    void shouldStoreRecordFromConstructor() {
        TRec record = new TRec("Anna", "123");

        TAbonent abonent = new TAbonent(record);

        TRec actual = abonent.read();

        assertEquals("Anna", actual.name());
        assertEquals("123", actual.number());
    }

    @Test
    void shouldThrowWhenConstructorArgumentIsNull() {
        Executable action = () -> new TAbonent(null);

        assertThrows(NullPointerException.class, action);
    }

    @Test
    void shouldReturnStoredRecord() {
        TAbonent abonent = new TAbonent(new TRec("Anna", "123"));

        TRec actual = abonent.read();

        assertEquals("Anna", actual.name());
        assertEquals("123", actual.number());
    }

    @Test
    void shouldReplaceStoredRecord() {
        TAbonent abonent = new TAbonent(new TRec("Anna", "123"));
        TRec newRecord = new TRec("Boris", "456");

        abonent.write(newRecord);

        TRec actual = abonent.read();

        assertEquals("Boris", actual.name());
        assertEquals("456", actual.number());
    }

    @Test
    void shouldThrowWhenWriteArgumentIsNull() {
        TAbonent abonent = new TAbonent(new TRec("Anna", "123"));

        Executable action = () -> abonent.write(null);

        assertThrows(NullPointerException.class, action);
    }

    @Test
    void shouldReturnMinusOneWhenCurrentRecordIsLess() {
        TAbonent abonent = new TAbonent(new TRec("Anna", "123"));
        TRec other = new TRec("Boris", "111");

        int actual = abonent.less(other);

        assertEquals(-1, actual);
    }

    @Test
    void shouldReturnOneWhenCurrentRecordIsGreater() {
        TAbonent abonent = new TAbonent(new TRec("Boris", "123"));
        TRec other = new TRec("Anna", "111");

        int actual = abonent.less(other);

        assertEquals(1, actual);
    }

    @Test
    void shouldReturnZeroWhenRecordsAreEqualInLess() {
        TAbonent abonent = new TAbonent(new TRec("Anna", "123"));
        TRec other = new TRec("Anna", "123");

        int actual = abonent.less(other);

        assertEquals(0, actual);
    }

    @Test
    void shouldCompareIgnoringCaseInLess() {
        TAbonent abonent = new TAbonent(new TRec("anna", "123"));
        TRec other = new TRec("Anna", "123");

        int actual = abonent.less(other);

        assertEquals(0, actual);
    }

    @Test
    void shouldThrowWhenLessArgumentIsNull() {
        TAbonent abonent = new TAbonent(new TRec("Anna", "123"));

        Executable action = () -> abonent.less(null);

        assertThrows(NullPointerException.class, action);
    }

    @Test
    void shouldReturnTrueWhenRecordsAreEqual() {
        TAbonent abonent = new TAbonent(new TRec("Anna", "123"));
        TRec other = new TRec("Anna", "123");

        boolean actual = abonent.equal(other);

        assertTrue(actual);
    }

    @Test
    void shouldReturnFalseWhenRecordsAreDifferent() {
        TAbonent abonent = new TAbonent(new TRec("Anna", "123"));
        TRec other = new TRec("Anna", "999");

        boolean actual = abonent.equal(other);

        assertFalse(actual);
    }

    @Test
    void shouldThrowWhenEqualArgumentIsNull() {
        TAbonent abonent = new TAbonent(new TRec("Anna", "123"));

        Executable action = () -> abonent.equal(null);

        assertThrows(NullPointerException.class, action);
    }

    @Test
    void shouldResetRecordOnClose() {
        TAbonent abonent = new TAbonent(new TRec("Anna", "123"));

        abonent.close();

        TRec actual = abonent.read();

        assertEquals("", actual.name());
        assertEquals("", actual.number());
    }
}