package com.example.ucontrol;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TControlTest {
    private TControl control;

    @BeforeEach
    void setUp() {
        control = new TControl();
    }

    @Test
    void shouldCreateEmptyBook() {
        int actual = control.recordsInBook();

        assertEquals(0, actual);
    }

    @Test
    void shouldReturnFormattedRecord() {
        control.addRecord("Anna", "100");

        String actual = control.readRecord(0);

        assertEquals("Anna — 100", actual);
    }

    @Test
    void shouldReturnFieldName() {
        control.addRecord("Anna", "100");

        String actual = control.readFieldName(0);

        assertEquals("Anna", actual);
    }

    @Test
    void shouldReturnFieldNumber() {
        control.addRecord("Anna", "100");

        String actual = control.readFieldNumber(0);

        assertEquals("100", actual);
    }

    @Test
    void shouldAddRecord() {
        control.addRecord("Anna", "100");

        int actual = control.recordsInBook();

        assertEquals(1, actual);
    }

    @Test
    void shouldTrimValuesWhenAddingRecord() {
        control.addRecord("  Anna  ", "  100  ");

        String actualName = control.readFieldName(0);
        String actualNumber = control.readFieldNumber(0);

        assertEquals("Anna", actualName);
        assertEquals("100", actualNumber);
    }

    @Test
    void shouldIgnoreAddWhenNameIsBlank() {
        control.addRecord("   ", "100");

        int actual = control.recordsInBook();

        assertEquals(0, actual);
    }

    @Test
    void shouldIgnoreAddWhenNumberIsBlank() {
        control.addRecord("Anna", "   ");

        int actual = control.recordsInBook();

        assertEquals(0, actual);
    }

    @Test
    void shouldSortRecordsAfterAdd() {
        control.addRecord("Boris", "200");
        control.addRecord("Anna", "100");

        String first = control.readFieldName(0);
        String second = control.readFieldName(1);

        assertEquals("Anna", first);
        assertEquals("Boris", second);
    }

    @Test
    void shouldEditRecordAndReturnNewIndex() {
        control.addRecord("Boris", "200");
        control.addRecord("Charlie", "300");

        int actual = control.editRecord(1, "Anna", "100");

        assertEquals(0, actual);
        assertEquals("Anna", control.readFieldName(0));
        assertEquals("100", control.readFieldNumber(0));
        assertEquals("Boris", control.readFieldName(1));
    }

    @Test
    void shouldReturnMinusOneWhenEditIndexIsInvalid() {
        int actual = control.editRecord(0, "Anna", "100");

        assertEquals(-1, actual);
    }

    @Test
    void shouldReturnMinusOneWhenEditNameIsBlank() {
        control.addRecord("Anna", "100");

        int actual = control.editRecord(0, "   ", "200");

        assertEquals(-1, actual);
        assertEquals("Anna", control.readFieldName(0));
    }

    @Test
    void shouldReturnMinusOneWhenEditNumberIsBlank() {
        control.addRecord("Anna", "100");

        int actual = control.editRecord(0, "Boris", "   ");

        assertEquals(-1, actual);
        assertEquals("Anna", control.readFieldName(0));
    }

    @Test
    void shouldDeleteRecordByValue() {
        control.addRecord("Anna", "100");
        control.addRecord("Boris", "200");

        control.deleteRecord("Anna", "100");

        assertEquals(1, control.recordsInBook());
        assertEquals("Boris", control.readFieldName(0));
    }

    @Test
    void shouldIgnoreDeleteByValueWhenNameIsBlank() {
        control.addRecord("Anna", "100");

        control.deleteRecord("   ", "100");

        assertEquals(1, control.recordsInBook());
    }

    @Test
    void shouldIgnoreDeleteByValueWhenNumberIsBlank() {
        control.addRecord("Anna", "100");

        control.deleteRecord("Anna", "   ");

        assertEquals(1, control.recordsInBook());
    }

    @Test
    void shouldDeleteSelectedRecordByIndex() {
        control.addRecord("Anna", "100");
        control.addRecord("Boris", "200");

        control.deleteSelectedRecord(0);

        assertEquals(1, control.recordsInBook());
        assertEquals("Boris", control.readFieldName(0));
    }

    @Test
    void shouldClearBook() {
        control.addRecord("Anna", "100");
        control.addRecord("Boris", "200");

        control.clearBook();

        assertEquals(0, control.recordsInBook());
    }

    @Test
    void shouldFindRecordByName() {
        control.addRecord("Anna", "100");
        control.addRecord("Boris", "200");

        int actual = control.findRecord("Boris", "");

        assertEquals(1, actual);
    }

    @Test
    void shouldFindRecordByNumber() {
        control.addRecord("Anna", "100");
        control.addRecord("Boris", "200");

        int actual = control.findRecord("", "200");

        assertEquals(1, actual);
    }

    @Test
    void shouldFindRecordByFullMatchIgnoringCase() {
        control.addRecord("Anna", "100");

        int actual = control.findRecord("anna", "100");

        assertEquals(0, actual);
    }

    @Test
    void shouldReturnMinusOneWhenRecordIsNotFound() {
        control.addRecord("Anna", "100");

        int actual = control.findRecord("Boris", "200");

        assertEquals(-1, actual);
    }

    @Test
    void shouldCreateFile() throws Exception {
        Path dir = Files.createTempDirectory("ptfbook-test");
        Path file = dir.resolve("book.pb");

        control.createFile(file.toString());

        assertTrue(Files.exists(file));
    }

    @Test
    void shouldSaveBookToFile() throws Exception {
        Path dir = Files.createTempDirectory("ptfbook-test");
        Path file = dir.resolve("book.pb");
        control.createFile(file.toString());
        control.addRecord("Anna", "100");
        control.addRecord("Boris", "200");

        control.saveBookToFile();

        List<String> lines = Files.readAllLines(file);

        assertEquals(2, lines.size());
        assertTrue(lines.contains("Anna;100"));
        assertTrue(lines.contains("Boris;200"));
    }

    @Test
    void shouldThrowWhenSavingWithoutSelectedFile() {
        Executable action = control::saveBookToFile;

        assertThrows(IllegalStateException.class, action);
    }

    @Test
    void shouldCopyBookFromFile() throws Exception {
        Path dir = Files.createTempDirectory("ptfbook-test");
        Path file = dir.resolve("book.pb");
        Files.write(file, List.of("Anna;100", "Boris;200"));
        control.createFile(file.toString());

        control.copyBookFromFile();

        assertEquals(2, control.recordsInBook());
        assertEquals("Anna", control.readFieldName(0));
        assertEquals("100", control.readFieldNumber(0));
        assertEquals("Boris", control.readFieldName(1));
        assertEquals("200", control.readFieldNumber(1));
    }

    @Test
    void shouldReplaceCurrentBookWhenCopyingFromFile() throws Exception {
        Path dir = Files.createTempDirectory("ptfbook-test");
        Path file = dir.resolve("book.pb");
        Files.write(file, List.of("Anna;100"));
        control.addRecord("Old", "999");
        control.createFile(file.toString());

        control.copyBookFromFile();

        assertEquals(1, control.recordsInBook());
        assertEquals("Anna", control.readFieldName(0));
    }

    @Test
    void shouldIgnoreBlankLinesWhenCopyingFromFile() throws Exception {
        Path dir = Files.createTempDirectory("ptfbook-test");
        Path file = dir.resolve("book.pb");
        Files.write(file, List.of("", "Anna;100", "   ", "Boris;200"));
        control.createFile(file.toString());

        control.copyBookFromFile();

        assertEquals(2, control.recordsInBook());
    }

    @Test
    void shouldRestoreEscapedValuesWhenCopyingFromFile() throws Exception {
        Path dir = Files.createTempDirectory("ptfbook-test");
        Path file = dir.resolve("book.pb");
        control.createFile(file.toString());
        control.addRecord("Ann;a", "12\\3");

        control.saveBookToFile();
        control.clearBook();
        control.copyBookFromFile();

        assertEquals(1, control.recordsInBook());
        assertEquals("Ann;a", control.readFieldName(0));
        assertEquals("12\\3", control.readFieldNumber(0));
    }

    @Test
    void shouldThrowWhenCopyingWithoutSelectedFile() {
        Executable action = control::copyBookFromFile;

        assertThrows(IllegalStateException.class, action);
    }

    @Test
    void shouldClearStateOnClose() {
        control.addRecord("Anna", "100");
        control.close();

        assertEquals(0, control.recordsInBook());
    }
}