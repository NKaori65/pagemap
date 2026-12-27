package org.example.pagemap.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookTest {

    private static final int FIRST_STORY = 2;
    private static final int SECOND_STORY = 3;

    /** 仕様書10-1の基準の例。まとまりは、本扉・目次・1話・2話・奥付の順 */
    static Book sampleBook() {
        Book book = Book.empty()
                .add(Section.single(PartType.TITLE_PAGE.newPart("本扉")))
                .add(Section.single(PartType.CONTENTS.newPart("目次")))
                .add(Section.story("1話"))
                .add(Section.story("2話"))
                .add(Section.single(PartType.COLOPHON.newPart("奥付")));
        return withBodyPages(withBodyPages(book, FIRST_STORY, 9), SECOND_STORY, 8);
    }

    private static Book withBodyPages(Book book, int storyIndex, int pages) {
        Part body = book.sections().get(storyIndex).parts().get(1);
        return book.replacePart(storyIndex, 1, body.withPages(pages));
    }

    private List<String> partNames(Book book) {
        return book.parts().stream().map(Part::name).toList();
    }

    private int noticePosition(Book book) {
        return book.layout().notices().get(0).target().firstPosition();
    }

    @Test
    void 基準の例を本として作れる() {
        assertEquals(TotalsTest.sampleParts(9), sampleBook().parts());
        assertEquals(new Totals(22, 26, 17, 2), sampleBook().totals());
        assertEquals(List.of(), sampleBook().layout().notices());
    }

    @Test
    void 話を動かすと章扉と本文が一緒に動く() {
        Book moved = sampleBook().moveUp(SECOND_STORY);

        assertEquals(List.of("本扉", "目次", "2話の章扉", "2話", "1話の章扉", "1話", "奥付"), partNames(moved));
        assertEquals(12, noticePosition(moved));
    }

    @Test
    void 下へ動かすと上へ動かす前に戻る() {
        Book moved = sampleBook().moveUp(SECOND_STORY);

        assertEquals(sampleBook(), moved.moveDown(FIRST_STORY));
    }

    @Test
    void 先頭を上へと最後を下へは何も変わらない() {
        assertEquals(sampleBook(), sampleBook().moveUp(0));
        assertEquals(sampleBook(), sampleBook().moveDown(4));
    }

    @Test
    void 話を削除すると章扉と本文が消える() {
        Book removed = sampleBook().remove(FIRST_STORY);

        assertEquals(List.of("本扉", "目次", "2話の章扉", "2話", "奥付"), partNames(removed));
    }

    @Test
    void 章扉だけを削除できる() {
        Book removed = sampleBook().removePart(FIRST_STORY, 0);

        assertEquals(List.of("本扉", "目次", "1話", "2話の章扉", "2話", "奥付"), partNames(removed));
        assertEquals(true, removed.sections().get(FIRST_STORY).isStory());
    }

    @Test
    void 単独の部品を削除するとまとまりも消える() {
        Book removed = sampleBook().removePart(1, 0);

        assertEquals(4, removed.sections().size());
    }

    @Test
    void 白ページを入れると章扉が左に来る() {
        Book shorter = withBodyPages(sampleBook(), FIRST_STORY, 8);
        assertEquals(12, noticePosition(shorter));

        Book fixed = shorter.fixFirstNotice();

        assertEquals(List.of("本扉", "目次", "1話の章扉", "1話", "白ページ", "2話の章扉", "2話", "奥付"), partNames(fixed));
        assertEquals(List.of(), fixed.layout().notices());
        assertEquals(22, fixed.totals().contentPages());
    }

    @Test
    void いらなくなった白ページを外すと元に戻る() {
        Book withBlank = withBodyPages(sampleBook(), FIRST_STORY, 8).fixFirstNotice();
        Book longer = withBodyPages(withBlank, FIRST_STORY, 9);
        assertEquals(14, noticePosition(longer));

        assertEquals(sampleBook(), longer.fixFirstNotice());
    }

    @Test
    void 白ページが2ページあれば1ページだけ外す() {
        Part blanks = PartType.BLANK.newPart("白ページ").withPages(2);
        Book book = withBodyPages(sampleBook(), FIRST_STORY, 8).insert(SECOND_STORY, Section.single(blanks));

        Book fixed = book.fixFirstNotice();

        assertEquals(blanks.withPages(1), fixed.sections().get(SECOND_STORY).parts().get(0));
        assertEquals(List.of(), fixed.layout().notices());
    }

    @Test
    void 話の中の本文の前にも白ページを入れられる() {
        Part body = new Part("1話", PartType.BODY, 9, true, StartSide.LEFT, true);
        Book fixed = sampleBook().replacePart(FIRST_STORY, 1, body).fixFirstNotice();

        assertEquals(List.of("1話の章扉", "白ページ", "1話"),
                fixed.sections().get(FIRST_STORY).parts().stream().map(Part::name).toList());
    }

    @Test
    void 知らせがなければ何も変わらない() {
        assertEquals(sampleBook(), sampleBook().fixFirstNotice());
    }
}