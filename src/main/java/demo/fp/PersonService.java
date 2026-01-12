package demo.fp;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PersonService {

    private final PersonS3Repository personS3Repository;

    public PersonService(PersonS3Repository personS3Repository) {
        this.personS3Repository = personS3Repository;
    }

    public List<Person> getAllPersons() {
        return personS3Repository.findAll()
                .stream()
                .map(data -> new Person(data.name(), data.age(), data.tags()))
                .collect(Collectors.toList());
    }

    public Optional<Person> getPersonById(Long id) {
        PersonS3Repository.PersonData data = personS3Repository.findById(id);
        if (data == null) {
            return Optional.empty();
        }
        return Optional.of(new Person(data.name(), data.age(), data.tags()));
    }

    public Person createPerson(Person person) {
        PersonS3Repository.PersonData data = new PersonS3Repository.PersonData(
                null, person.name(), person.age(), person.tags()
        );
        PersonS3Repository.PersonData saved = personS3Repository.save(data);
        return new Person(saved.name(), saved.age(), saved.tags());
    }

    public Optional<Person> updatePerson(Long id, Person person) {
        PersonS3Repository.PersonData existing = personS3Repository.findById(id);
        if (existing == null) {
            return Optional.empty();
        }

        PersonS3Repository.PersonData updated = new PersonS3Repository.PersonData(
                id, person.name(), person.age(), person.tags()
        );
        PersonS3Repository.PersonData saved = personS3Repository.save(updated);
        return Optional.of(new Person(saved.name(), saved.age(), saved.tags()));
    }

    public boolean deletePerson(Long id) {
        return personS3Repository.deleteById(id);
    }

    public List<Person> getAdults() {
        return personS3Repository.findAdults()
                .stream()
                .map(data -> new Person(data.name(), data.age(), data.tags()))
                .collect(Collectors.toList());
    }

    public List<Person> getPersonsByName(String name) {
        return personS3Repository.findByName(name)
                .stream()
                .map(data -> new Person(data.name(), data.age(), data.tags()))
                .collect(Collectors.toList());
    }
}

