package com.example.uabonentlist;

import com.example.uabonent.TRec;
import com.example.uabonent.TAbonent;

import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class TAbonentList implements AutoCloseable {
    private final List<TAbonent> list;

    private static final Collator RU;
    private static final Collator EN;
    private static final Collator ROOT;

    static {
        RU = Collator.getInstance(new Locale("ru", "RU"));
        RU.setStrength(Collator.PRIMARY);

        EN = Collator.getInstance(Locale.ENGLISH);
        EN.setStrength(Collator.PRIMARY);

        ROOT = Collator.getInstance(Locale.ROOT);
        ROOT.setStrength(Collator.PRIMARY);
    }

    public TAbonentList() {
        this.list = new ArrayList<>();
    }

    public TAbonent readRecord(int i) {
        return list.get(i);
    }

    public int recordsCount() {
        return list.size();
    }

    public void addRecord(TAbonent r) {
        Objects.requireNonNull(r);
        list.add(new TAbonent(r.read()));
        ensureSorted();
    }

    public int findRecord(TAbonent r) {
        Objects.requireNonNull(r);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equal(r.read())) return i;
        }
        return -1;
    }

    public void deleteRecord(TAbonent r) {
        int idx = findRecord(r);
        if (idx >= 0) {
            list.remove(idx);
            ensureSorted();
        }
    }

    public void deleteSelectedRecord(int i) {
        list.remove(i);
        ensureSorted();
    }

    public void clearList() {
        list.clear();
    }

    private void ensureSorted() {
        list.sort((a, b) -> compare(a.read(), b.read()));
    }

    private static int compare(TRec x, TRec y) {
        String nx = x.name() == null ? "" : x.name();
        String ny = y.name() == null ? "" : y.name();

        int rx = scriptRank(nx);
        int ry = scriptRank(ny);
        if (rx != ry) return Integer.compare(rx, ry);

        Collator c = switch (rx) {
            case 0 -> EN;
            case 1 -> RU;
            default -> ROOT;
        };

        int r = c.compare(nx, ny);
        if (r != 0) return r;

        String px = x.number() == null ? "" : x.number();
        String py = y.number() == null ? "" : y.number();
        return px.compareToIgnoreCase(py);
    }

    private static int scriptRank(String s) {
        int i = 0;
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        if (i >= s.length()) return 2;
        char ch = s.charAt(i);
        Character.UnicodeScript sc = Character.UnicodeScript.of(ch);
        if (sc == Character.UnicodeScript.LATIN) return 0;
        if (sc == Character.UnicodeScript.CYRILLIC) return 1;
        return 2;
    }

    @Override
    public void close() {
        clearList();
    }
}