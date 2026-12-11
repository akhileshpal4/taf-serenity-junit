package com.akhilesh.test.common.constants;

import lombok.Getter;

@Getter
public enum TestDataReservedWords {
    NULL("<null>");

    private final String reservedWord;

    TestDataReservedWords(String reservedWord) {
        this.reservedWord = reservedWord;
    }
}
