package com.example.uabonent;

import java.util.Objects;

public final class TAbonent implements AutoCloseable {
    private TRec rec;

    public TAbonent() {
        this.rec = new TRec("", "");
    }

    public TAbonent(TRec r) {
        this.rec = Objects.requireNonNull(r);
    }

    public TRec read() {
        return rec;
    }

    public void write(TRec r) {
        this.rec = Objects.requireNonNull(r);
    }

    public int less(TRec a) {
        Objects.requireNonNull(a);
        int c = compare(rec, a);
        if (c < 0) return -1;
        if (c > 0) return 1;
        return 0;
    }

    public boolean equal(TRec a) {
        Objects.requireNonNull(a);
        return compare(rec, a) == 0;
    }

    private static int compare(TRec x, TRec y) {
        int c1 = x.name().compareToIgnoreCase(y.name());
        if (c1 != 0) return c1;
        return x.number().compareToIgnoreCase(y.number());
    }

    @Override
    public void close() {
        rec = new TRec("", "");
    }
}