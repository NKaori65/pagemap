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
                PartType.CHAPTER_TITLE.newPart(name + "の章扉"),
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
}