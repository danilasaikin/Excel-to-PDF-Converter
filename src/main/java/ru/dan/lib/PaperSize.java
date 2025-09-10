package ru.dan.lib;

import static org.apache.poi.ss.usermodel.PrintSetup.*;

public enum PaperSize {
    A3(A3_PAPERSIZE),
    A4(A4_PAPERSIZE),
    A5(A5_PAPERSIZE),
    LETTER(LETTER_PAPERSIZE);

    private final short poiPaperSize;

    PaperSize(short poiPaperSize) {
        this.poiPaperSize = poiPaperSize;
    }

    public short getPoiPaperSize() {
        return poiPaperSize;
    }
}

