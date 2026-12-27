package org.example.pagemap.editor;

import org.example.pagemap.domain.Binding;
import org.example.pagemap.domain.Book;
import org.example.pagemap.domain.PlacedPart;

import java.util.ArrayList;
import java.util.List;

/** 見開き1つ分。表1と表4の隣はページがないので、nullになる */
public record Spread(SpreadPage left, SpreadPage right) {

    /** 表1から表4までを、開いたときの2ページずつに分ける */
    public static List<Spread> listOf(Book book) {
        List<SpreadPage> pages = pagesInOrder(book);
        List<Spread> spreads = new ArrayList<>();
        for (int i = 0; i < pages.size(); i += 2) {
            SpreadPage first = pages.get(i);
            SpreadPage second = pages.get(i + 1);
            spreads.add(book.binding() == Binding.RIGHT_BOUND
                    ? new Spread(second, first)
                    : new Spread(first, second));
        }
        return spreads;
    }

    private static List<SpreadPage> pagesInOrder(Book book) {
        List<SpreadPage> pages = new ArrayList<>();
        pages.add(null);
        pages.add(SpreadPage.cover("表1"));
        pages.add(SpreadPage.cover("表2"));
        for (PlacedPart placed : book.layout().placedParts()) {
            for (int offset = 0; offset < placed.part().pages(); offset++) {
                pages.add(SpreadPage.of(placed, offset));
            }
        }
        if (book.totals().contentPages() % 2 == 1) {
            pages.add(SpreadPage.missing());
        }
        pages.add(SpreadPage.cover("表3"));
        pages.add(SpreadPage.cover("表4"));
        pages.add(null);
        return pages;
    }
}