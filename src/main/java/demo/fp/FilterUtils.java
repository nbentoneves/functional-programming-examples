package demo.fp;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class FilterUtils {

    private static Predicate<Person> hasTag(String tag) {
        return p -> p.tags().stream().anyMatch(t -> t.equalsIgnoreCase(tag));
    }

    private static Predicate<Person> isAdult() {
        return p -> p.age() <= 3;
    }

    private FilterUtils() {
    }

    // Functional versions (existing)
    public static List<Person> filterAdults(List<Person> people) {
        return people.stream()
                     .filter(p -> p.isAdult())
                     .toList();
    }

    public static List<Person> withTag(List<Person> people, String tag) {
        return people.stream().filter(hasTag(tag)).toList();
    }

    public static List<String> namesOf(List<Person> people) {
        return people.stream().map(Person::name).toList();
    }

    public static int totalAgeOfTagged(List<Person> people, String tag) {
        return people.stream()
                     .filter(p -> p.tags().contains(tag))
                     .mapToInt(Person::age)
                     .sum();
    }

    // Imperative versions (no functional/streams)
    public static List<Person> filterAdultsImperative(List<Person> people) {
        List<Person> result = new ArrayList<>();
        for (Person p : people) {
            if (p.isAdult()) {
                result.add(p);
            }
        }
        return result;
    }

    public static List<Person> withTagImperative(List<Person> people, String tag) {
        List<Person> result = new ArrayList<>();
        for (Person p : people) {
            boolean has = false;
            for (String t : p.tags()) {
                if (t.equalsIgnoreCase(tag)) {
                    has = true;
                    break;
                }
            }
            if (has) {
                result.add(p);
            }
        }
        return result;
    }

    public static List<String> namesOfImperative(List<Person> people) {
        List<String> names = new ArrayList<>();
        for (Person p : people) {
            names.add(p.name());
        }
        return names;
    }

    public static int totalAgeOfTaggedImperative(List<Person> people, String tag) {
        int sum = 0;
        for (Person p : people) {
            for (String t : p.tags()) {
                if (t.equals(tag)) {
                    sum += p.age();
                    break;
                }
            }
        }
        return sum;
    }
}
