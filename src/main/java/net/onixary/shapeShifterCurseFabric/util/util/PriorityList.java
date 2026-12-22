package net.onixary.shapeShifterCurseFabric.util.util;

import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public class PriorityList<T> {
    public record Entry<T>(T value, int priority, Identifier id) {
    }

    private final List<Entry<T>> entries = new ArrayList<>();

    public void add(T value, int priority, Identifier id) {
        entries.add(new Entry<>(value, priority, id));
    }

    public boolean removeIf(Predicate<Entry<T>> predicate) {
        return entries.removeIf(predicate);
    }

    public void removeById(Identifier id) {
        entries.removeIf(e -> e.id().equals(id));
    }

    public boolean removeFirstById(Identifier id) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).id().equals(id)) {
                entries.remove(i);
                return true;
            }
        }
        return false;
    }

    public void clear() {
        entries.clear();
    }

    public int size() {
        return entries.size();
    }

    public List<T> calc() {
        List<Entry<T>> sorted = new ArrayList<>(entries);
        sorted.sort(Comparator
                .comparingInt(Entry<T>::priority)
                .thenComparing(e -> e.id().getPath())
                .thenComparing(e -> e.id().getNamespace()));
        List<T> result = new ArrayList<>(sorted.size());
        for (Entry<T> entry : sorted) {
            result.add(entry.value());
        }
        return result;
    }
}