package org.example.pagemap.domain;

import java.util.ArrayList;
import java.util.List;

/** 一緒に動くまとまり。話か、単独の部品。単独の部品のときはstoryNameがnull */
public record Section(String storyName, List<Part> parts) {

    public Section {
        parts = List.copyOf(parts);
    }

    /** 章扉と本文を組にした話を作る */
    public static Section story(String name) {
        return new Section(name, List.of(
                PartType.CHAPTER_TITLE.newPart(chapterTitleOf(name)),
                PartType.BODY.newPart(name)));
    }

    /** 単独の部品のまとまりを作る */
    public static Section single(Part part) {
        return new Section(null, List.of(part));
    }

    public boolean isStory() {
        return storyName != null;
    }

    public Section insertPart(int index, Part part) {
        List<Part> changed = new ArrayList<>(parts);
        changed.add(index, part);
        return new Section(storyName, changed);
    }

    public Section replacePart(int index, Part part) {
        List<Part> changed = new ArrayList<>(parts);
        changed.set(index, part);
        return new Section(storyName, changed);
    }

    public Section removePart(int index) {
        List<Part> changed = new ArrayList<>(parts);
        changed.remove(index);
        return new Section(storyName, changed);
    }

    /** 中の部品すべての、始まる位置の左と右を入れ替える */
    public Section mirrored() {
        return new Section(storyName, parts.stream().map(Part::mirrored).toList());
    }

    /** 話の名前を変える。元の話の名前からつけた部品の名前も合わせて変える */
    public Section renameStory(String newName) {
        return new Section(newName, parts.stream().map(part -> renamed(part, newName)).toList());
    }

    private Part renamed(Part part, String newName) {
        if (part.name().equals(storyName)) {
            return part.withName(newName);
        }
        if (part.name().equals(chapterTitleOf(storyName))) {
            return part.withName(chapterTitleOf(newName));
        }
        return part;
    }

    private static String chapterTitleOf(String name) {
        return name + "の章扉";
    }
}