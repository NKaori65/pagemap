package org.example.pagemap.editor;

import org.example.pagemap.domain.Book;
import org.example.pagemap.domain.PlacedPart;
import org.example.pagemap.domain.Side;

import java.util.List;

/** 開始ノンブルの一覧の1行 */
public record NumberRow(String name, String type, int first, int last, String side, int pages) {

    public static List<NumberRow> listOf(Book book) {
        return book.layout().placedParts().stream().map(NumberRow::of).toList();
    }

    private static NumberRow of(PlacedPart placed) {
        return new NumberRow(placed.part().name(), placed.part().type().label(),
                placed.firstNumber(), placed.lastNumber(),
                placed.side() == Side.LEFT ? "左" : "右", placed.part().pages());
    }
}