// 'src/test/java/demo/fp/FilterUtilsTest.java'
package demo.fp;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class FilterUtilsTest {

    private final List<Person> sample = List.of(
            new Person("Ana", 17, List.of("student", "gamer")),
            new Person("Bob", 22, List.of("dev", "runner")),
            new Person("Cara", 34, List.of("manager")),
            new Person("Dan", 15, List.of("student")),
            new Person("Eve", 28, List.of("dev", "gamer"))
    );

    //FUNCTIONAL PROGRAMMING TESTS
    private ProcessPerson processor;

    @BeforeAll
    static void beforeAll() {

    }

    @BeforeEach
    void setUp() {
        processor = new ProcessPerson(true);
    }

    @Test
    void filtersAdults() {
        var adults = FilterUtils.filterAdults(sample);

        assertEquals(List.of("Bob", "Cara", "Eve"), FilterUtils.namesOf(adults));
        assertThrows(IllegalArgumentException.class, () -> FilterUtils.filterAdults(sample));

    }

    @Test
    void filtersByTag() {
        var devs = FilterUtils.withTag(sample, "dev");
        assertEquals(List.of("Bob", "Eve"), FilterUtils.namesOf(devs));
    }

    @Test
    void totalAgeOfTagged() {
        int total = FilterUtils.totalAgeOfTagged(sample, "student");
        assertEquals(32, total);
    }

    @Test
    void namesOfImperativeMatchesFunctional() {
        assertEquals(FilterUtils.namesOf(sample), FilterUtils.namesOfImperative(sample));
    }

    //IMPERATIVE PROGRAMMING TESTS
    @Test
    void filtersAdultsImperative() {
        var adults = FilterUtils.filterAdultsImperative(sample);
        assertEquals(List.of("Bob", "Cara", "Eve"), FilterUtils.namesOfImperative(adults));
    }

    @Test
    void filtersByTagImperative() {
        var devs = FilterUtils.withTagImperative(sample, "dev");
        assertEquals(List.of("Bob", "Eve"), FilterUtils.namesOfImperative(devs));
    }

    @Test
    void totalAgeOfTaggedImperative() {
        int total = FilterUtils.totalAgeOfTaggedImperative(sample, "student");
        assertEquals(32, total);
    }

}
