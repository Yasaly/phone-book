package com.example.ucontrol;

import com.example.uabonent.TRec;
import com.example.uabonent.TAbonent;
import com.example.uabonentlist.TAbonentList;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class TControl implements AutoCloseable {
    private final TAbonentList fl;
    private File ff;

    public TControl() {
        this.fl = new TAbonentList();
        this.ff = null;
    }

    public int recordsInBook() {
        return fl.recordsCount();
    }

    public String readRecord(int i) {
        TRec r = fl.readRecord(i).read();
        return r.name() + " — " + r.number();
    }

    public String readFieldName(int i) {
        return fl.readRecord(i).read().name();
    }

    public String readFieldNumber(int i) {
        return fl.readRecord(i).read().number();
    }

    public void addRecord(String name, String number) {
        name = Objects.requireNonNull(name).trim();
        number = Objects.requireNonNull(number).trim();
        if (name.isEmpty() || number.isEmpty()) return;
        fl.addRecord(new TAbonent(new TRec(name, number)));
    }

    public int editRecord(int index, String name, String number) {
        if (index < 0 || index >= fl.recordsCount()) return -1;

        name = Objects.requireNonNull(name).trim();
        number = Objects.requireNonNull(number).trim();
        if (name.isEmpty() || number.isEmpty()) return -1;

        fl.deleteSelectedRecord(index);
        fl.addRecord(new TAbonent(new TRec(name, number)));
        return findRecord(name, number);
    }

    public void deleteRecord(String name, String number) {
        name = Objects.requireNonNull(name).trim();
        number = Objects.requireNonNull(number).trim();
        if (name.isEmpty() || number.isEmpty()) return;
        fl.deleteRecord(new TAbonent(new TRec(name, number)));
    }

    public void deleteSelectedRecord(int i) {
        fl.deleteSelectedRecord(i);
    }

    public void clearBook() {
        fl.clearList();
    }

    public int findRecord(String name, String number) {
        name = name == null ? "" : name.trim();
        number = number == null ? "" : number.trim();

        for (int i = 0; i < fl.recordsCount(); i++) {
            TRec r = fl.readRecord(i).read();
            boolean okName = name.isEmpty() || r.name().equalsIgnoreCase(name);
            boolean okNum = number.isEmpty() || r.number().equalsIgnoreCase(number);
            if (okName && okNum) return i;
        }
        return -1;
    }

    public void createFile(String n) {
        n = Objects.requireNonNull(n).trim();
        if (n.isEmpty()) return;
        ff = new File(n);
        try {
            File parent = ff.getParentFile();
            if (parent != null) parent.mkdirs();
            if (!ff.exists()) {
                try (FileOutputStream ignored = new FileOutputStream(ff)) {
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveBookToFile() {
        if (ff == null) throw new IllegalStateException("Файл не выбран");
        try (BufferedWriter w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(ff), StandardCharsets.UTF_8))) {
            for (int i = 0; i < fl.recordsCount(); i++) {
                TRec r = fl.readRecord(i).read();
                w.write(escape(r.name()));
                w.write(";");
                w.write(escape(r.number()));
                w.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void copyBookFromFile() {
        if (ff == null) throw new IllegalStateException("Файл не выбран");
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(ff), StandardCharsets.UTF_8))) {
            fl.clearList();
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = split2(line);
                if (p == null) continue;
                fl.addRecord(new TAbonent(new TRec(unescape(p[0]), unescape(p[1]))));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace(";", "\\;");
    }

    private static String unescape(String s) {
        StringBuilder b = new StringBuilder();
        boolean esc = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (esc) {
                b.append(c);
                esc = false;
            } else if (c == '\\') {
                esc = true;
            } else {
                b.append(c);
            }
        }
        return b.toString();
    }

    private static String[] split2(String line) {
        StringBuilder a = new StringBuilder();
        StringBuilder b = new StringBuilder();
        boolean esc = false;
        boolean second = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (!esc && c == '\\') {
                esc = true;
                if (second) b.append(c); else a.append(c);
                continue;
            }
            if (!esc && !second && c == ';') {
                second = true;
                continue;
            }
            if (second) b.append(c); else a.append(c);
            esc = false;
        }

        if (!second) return null;
        return new String[] { a.toString(), b.toString() };
    }

    @Override
    public void close() {
        fl.clearList();
        ff = null;
    }
}