package org.example.pagemap.domain;

import java.util.ArrayList;
import java.util.List;

/** 部品を順に並べた結果 */
public record Layout(List<PlacedPart> placedParts) {

    public static Layout of(List<Part> parts, Binding binding, Numbering numbering) {
        List<PlacedPart> placed = new ArrayList<>();
        int first = 1;
        for (Part part : parts) {
            int last = first + part.pages() - 1;
            placed.add(new PlacedPart(part, first, last, binding.sideOf(first),
                    numbering.numberAt(first), numbering.numberAt(last)));
            first = last + 1;
        }
        return new Layout(List.copyOf(placed));
    }

    /** 始まる位置が指定と違う部品の知らせを、前から順に返す */
    public List<SideNotice> notices() {
        List<SideNotice> notices = new ArrayList<>();
        for (int i = 0; i < placedParts.size(); i++) {
            PlacedPart target = placedParts.get(i);
            if (target.isMisplaced()) {
                boolean afterBlank = i > 0 && placedParts.get(i - 1).part().type() == PartType.BLANK;
                notices.add(new SideNotice(target, afterBlank ? BlankFix.REMOVE : BlankFix.ADD));
            }
        }
        return notices;
    }
}