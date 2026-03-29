package com.example.uabonent;

import java.util.Objects;

public record TRec(String name, String number) {
    public TRec {
        Objects.requireNonNull(name);
        Objects.requireNonNull(number);
    }
}