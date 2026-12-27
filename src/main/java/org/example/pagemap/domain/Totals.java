package org.example.pagemap.domain;

import java.util.List;

/** ページ数の集計 */
public record Totals(int contentPages, int withCover, int numberedPages, int shortage) {

    private static final int COVER_PAGES = 4;

    /** unitは、表紙込みのページ数をそろえる単位 */
    public static Totals of(List<Part> parts, int unit) {
        int content = 0;
        int numbered = 0;
        for (Part part : parts) {
            content += part.pages();
            if (part.showsNumber()) {
                numbered += part.pages();
            }
        }
        int withCover = content + COVER_PAGES;
        int shortage = (unit - withCover % unit) % unit;
        return new Totals(content, withCover, numbered, shortage);
    }
}