package org.example.pagemap.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PartTest {

    @Test
    void 章扉の初期値() {
        Part part = PartType.CHAPTER_TITLE.newPart("1話の章扉");

        assertEquals(new Part("1話の章扉", PartType.CHAPTER_TITLE, 1, false, StartSide.LEFT, false), part);
    }

    @Test
    void 本文の初期値() {
        Part part = PartType.BODY.newPart("1話");

        assertEquals(new Part("1話", PartType.BODY, 1, true, StartSide.ANY, true), part);
    }

    @Test
    void ページ数だけを変えられる() {
        Part part = PartType.BODY.newPart("1話").withPages(9);

        assertEquals(new Part("1話", PartType.BODY, 9, true, StartSide.ANY, true), part);
    }

    @Test
    void ページ数は1と999を使える() {
        Part part = PartType.BODY.newPart("1話");

        assertEquals(1, part.withPages(1).pages());
        assertEquals(999, part.withPages(999).pages());
    }

    @Test
    void ページ数が範囲の外ならエラー() {
        Part part = PartType.BODY.newPart("1話");

        assertThrows(IllegalArgumentException.class, () -> part.withPages(0));
        assertThrows(IllegalArgumentException.class, () -> part.withPages(-1));
        assertThrows(IllegalArgumentException.class, () -> part.withPages(1000));
    }
}