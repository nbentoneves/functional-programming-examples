package demo.fp;

import java.util.List;
import java.util.Objects;

public record Person(String name, int age, List<String> tags) {

    private static final int ADULT_AGE = 18;

    public Person {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(tags, "tags");
    }

    public boolean isAdult() {
        return age >= ADULT_AGE;
    }
}

