package org.example.pagemap.domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TotalsTest {

    /** 仕様書10-1の基準の例。1話の本文のページ数だけを変えられる */
    private List<Part> sampleParts(int firstStoryPages) {
        List<Part> parts = new ArrayList<>();
        parts.add(PartType.TITLE_PAGE.newPart("本扉"));
        parts.add(PartType.CONTENTS.newPart("目次"));
        parts.add(PartType.CHAPTER_TITLE.newPart("1話の章扉"));
        parts.add(PartType.BODY.newPart("1話").withPages(firstStoryPages));
        parts.add(PartType.CHAPTER_TITLE.newPart("2話の章扉"));
        parts.add(PartType.BODY.newPart("2話").withPages(8));
        parts.add(PartType.COLOPHON.newPart("奥付"));
        return parts;
    }

    @Test
    void 基準の例の集計() {
        assertEquals(new Totals(22, 26, 17, 2), Totals.of(sampleParts(9), 4));
    }

    @Test
    void 本文が1ページ減ったときの集計() {
        assertEquals(new Totals(21, 25, 16, 3), Totals.of(sampleParts(8), 4));
    }

    @Test
    void そろえる単位が2のときの集計() {
        assertEquals(new Totals(21, 25, 16, 1), Totals.of(sampleParts(8), 2));
    }

    @Test
    void ちょうど4の倍数なら不足は0() {
        List<Part> parts = sampleParts(9);
        parts.add(PartType.BLANK.newPart("白ページ").withPages(2));

        assertEquals(new Totals(24, 28, 17, 0), Totals.of(parts, 4));
    }

    @Test
    void 部品がないときの集計() {
        assertEquals(new Totals(0, 4, 0, 0), Totals.of(List.of(), 4));
    }
}