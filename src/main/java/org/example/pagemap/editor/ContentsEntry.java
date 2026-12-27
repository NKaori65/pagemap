package org.example.pagemap.editor;

import org.example.pagemap.domain.Book;
import org.example.pagemap.domain.PlacedPart;
import org.example.pagemap.domain.Section;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** 目次用の一覧の1行 */
public record ContentsEntry(String name, int number) {

    /** 話は1行にまとめ、話の名前と、目次に載せる最初の部品（ふつうは本文）のノンブルを出す */
    public static List<ContentsEntry> listOf(Book book) {
        List<PlacedPart> placedParts = book.layout().placedParts();
        List<ContentsEntry> entries = new ArrayList<>();
        int from = 0;
        for (Section section : book.sections()) {
            int to = from + section.parts().size();
            placedParts.subList(from, to).stream()
                    .filter(placed -> placed.part().inContents())
                    .findFirst()
                    .ifPresent(placed -> entries.add(new ContentsEntry(
                            section.isStory() ? section.storyName() : placed.part().name(), placed.firstNumber())));
            from = to;
        }
        return entries;
    }

    /** 1行に1件、名前とノンブルをタブで区切った文字にする */
    public static String toText(List<ContentsEntry> entries) {
        return entries.stream()
                .map(entry -> entry.name() + "\t" + entry.number())
                .collect(Collectors.joining("\n"));
    }
}