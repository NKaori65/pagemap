package org.example.pagemap.editor;

/** 一覧の1行。話の見出しの行は、partIndexがSTORY_HEADERになる */
public record EditorRow(int sectionIndex, int partIndex, boolean inStory,
                        String name, String type, int pages) {

    public static final int STORY_HEADER = -1;

    public boolean isStoryHeader() {
        return partIndex == STORY_HEADER;
    }
}