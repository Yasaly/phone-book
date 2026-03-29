package com.example.uabonentlist;

import com.example.uabonent.TAbonent;
import com.example.uabonent.TRec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

class TAbonentListTest {
    private TAbonentList list;

    @BeforeEach
    void setUp() {
        list = new TAbonentList();
    }

    @Test
    void shouldCreateEmptyList() {
        int actual = list.recordsCount();

        assertEquals(0, actual);
    }

    @Test
    void shouldReturnRecordCount() {
        list.addRecord(new TAbonent(new TRec("Anna", "100")));
        list.addRecord(new TAbonent(new TRec("Boris", "200")));

        int actual = list.recordsCount();

        assertEquals(2, actual);
    }

    @Test
    void shouldReadRecordByIndex() {
        list.addRecord(new TAbonent(new TRec("Anna", "100")));

        TAbonent actual = list.readRecord(0);

        assertEquals("Anna", actual.read().name());
        assertEquals("100", actual.read().number());
    }

    @Test
    void shouldThrowWhenReadIndexIsInvalid() {
        Executable action = () -> list.readRecord(0);

        assertThrows(IndexOutOfBoundsException.class, action);
    }

    @Test
    void shouldAddRecord() {
        list.addRecord(new TAbonent(new TRec("Anna", "100")));

        int actual = list.recordsCount();

        assertEquals(1, actual);
    }

    @Test
    void shouldThrowWhenAddedRecordIsNull() {
        Executable action = () -> list.addRecord(null);

        assertThrows(NullPointerException.class, action);
    }

    @Test
    void shouldStoreCopyOfAddedRecord() {
        TAbonent source = new TAbonent(new TRec("Anna", "100"));

        list.addRecord(source);
        source.write(new TRec("Boris", "200"));

        TAbonent actual = list.readRecord(0);

        assertEquals("Anna", actual.read().name());
        assertEquals("100", actual.read().number());
    }

    @Test
    void shouldSortRecordsAfterAdd() {
        list.addRecord(new TAbonent(new TRec("Boris", "200")));
        list.addRecord(new TAbonent(new TRec("Anna", "100")));

        String first = list.readRecord(0).read().name();
        String second = list.readRecord(1).read().name();

        assertEquals("Anna", first);
        assertEquals("Boris", second);
    }

    @Test
    void shouldSortByNumberWhenNamesAreEqual() {
        list.addRecord(new TAbonent(new TRec("Anna", "200")));
        list.addRecord(new TAbonent(new TRec("Anna", "100")));

        String first = list.readRecord(0).read().number();
        String second = list.readRecord(1).read().number();

        assertEquals("100", first);
        assertEquals("200", second);
    }

    @Test
    void shouldPlaceLatinNamesBeforeCyrillicNames() {
        list.addRecord(new TAbonent(new TRec("Яна", "200")));
        list.addRecord(new TAbonent(new TRec("Anna", "100")));

        String first = list.readRecord(0).read().name();
        String second = list.readRecord(1).read().name();

        assertEquals("Anna", first);
        assertEquals("Яна", second);
    }

    @Test
    void shouldFindRecordIndex() {
        TAbonent target = new TAbonent(new TRec("Anna", "100"));
        list.addRecord(target);
        list.addRecord(new TAbonent(new TRec("Boris", "200")));

        int actual = list.findRecord(new TAbonent(new TRec("Anna", "100")));

        assertEquals(0, actual);
    }

    @Test
    void shouldReturnMinusOneWhenRecordIsNotFound() {
        list.addRecord(new TAbonent(new TRec("Anna", "100")));

        int actual = list.findRecord(new TAbonent(new TRec("Boris", "200")));

        assertEquals(-1, actual);
    }

    @Test
    void shouldThrowWhenFindArgumentIsNull() {
        Executable action = () -> list.findRecord(null);

        assertThrows(NullPointerException.class, action);
    }

    @Test
    void shouldDeleteRecordByValue() {
        list.addRecord(new TAbonent(new TRec("Anna", "100")));
        list.addRecord(new TAbonent(new TRec("Boris", "200")));

        list.deleteRecord(new TAbonent(new TRec("Anna", "100")));

        assertEquals(1, list.recordsCount());
        assertEquals("Boris", list.readRecord(0).read().name());
    }

    @Test
    void shouldKeepListUnchangedWhenDeleteRecordCannotFindValue() {
        list.addRecord(new TAbonent(new TRec("Anna", "100")));

        list.deleteRecord(new TAbonent(new TRec("Boris", "200")));

        assertEquals(1, list.recordsCount());
        assertEquals("Anna", list.readRecord(0).read().name());
    }

    @Test
    void shouldDeleteSelectedRecordByIndex() {
        list.addRecord(new TAbonent(new TRec("Anna", "100")));
        list.addRecord(new TAbonent(new TRec("Boris", "200")));

        list.deleteSelectedRecord(0);

        assertEquals(1, list.recordsCount());
        assertEquals("Boris", list.readRecord(0).read().name());
    }

    @Test
    void shouldThrowWhenDeleteSelectedIndexIsInvalid() {
        Executable action = () -> list.deleteSelectedRecord(0);

        assertThrows(IndexOutOfBoundsException.class, action);
    }

    @Test
    void shouldClearList() {
        list.addRecord(new TAbonent(new TRec("Anna", "100")));
        list.addRecord(new TAbonent(new TRec("Boris", "200")));

        list.clearList();

        assertEquals(0, list.recordsCount());
    }

    @Test
    void shouldClearListOnClose() {
        list.addRecord(new TAbonent(new TRec("Anna", "100")));

        list.close();

        assertEquals(0, list.recordsCount());
    }
}