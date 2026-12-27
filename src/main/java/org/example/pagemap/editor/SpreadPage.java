package org.example.pagemap.editor;

import org.example.pagemap.domain.PartType;
import org.example.pagemap.domain.PlacedPart;

/** 見開きの一覧に出す1ページ。表紙や不足のページは、typeがnullになる */
public record SpreadPage(String name, PartType type, String number, boolean warned) {

    static SpreadPage cover(String name) {
        return new SpreadPage(name, null, "", false);
    }

    static SpreadPage missing() {
        return new SpreadPage("1ページ不足", null, "", true);
    }

    /** 部品の中の1ページ。offsetは、部品の最初のページを0とした順番 */
    static SpreadPage of(PlacedPart placed, int offset) {
        int number = placed.firstNumber() + offset;
        String text = placed.part().showsNumber() ? String.valueOf(number) : "(" + number + ")";
        boolean warned = offset == 0 && placed.isMisplaced();
        return new SpreadPage(placed.part().name(), placed.part().type(), text, warned);
    }
}