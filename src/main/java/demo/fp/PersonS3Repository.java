package demo.fp;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class PersonS3Repository {

    private final S3Client s3Client;
    private final ObjectMapper objectMapper;
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Value("${aws.s3.bucket.name}")
    private String bucketName;

    @Value("${aws.s3.file.key}")
    private String fileKey;

    public PersonS3Repository(S3Client s3Client, ObjectMapper objectMapper) {
        this.s3Client = s3Client;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        createBucketIfNotExists();
        initializeWithSampleData();
    }

    private void createBucketIfNotExists() {
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
        } catch (NoSuchBucketException e) {
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
            System.out.println("Created S3 bucket: " + bucketName);
        }
    }

    private void initializeWithSampleData() {
        List<PersonData> persons = findAll();
        if (persons.isEmpty()) {
            List<PersonData> initialData = List.of(
                    new PersonData(idGenerator.getAndIncrement(), "John", 25, List.of("developer", "java")),
                    new PersonData(idGenerator.getAndIncrement(), "Maria", 30, List.of("tester", "qa")),
                    new PersonData(idGenerator.getAndIncrement(), "Peter", 40, List.of("developer", "python"))
            );
            saveAll(initialData);
            idGenerator.set(initialData.size() + 1);
        } else {
            // Set ID generator to max ID + 1
            long maxId = persons.stream().mapToLong(PersonData::id).max().orElse(0);
            idGenerator.set(maxId + 1);
        }
    }

    public List<PersonData> findAll() {
        try {
            String json = s3Client.getObjectAsBytes(
                    GetObjectRequest.builder()
                            .bucket(bucketName)
                            .key(fileKey)
                            .build()
            ).asUtf8String();

            return objectMapper.readValue(json, new TypeReference<List<PersonData>>() {});
        } catch (NoSuchKeyException e) {
            return new ArrayList<>();
        } catch (IOException e) {
            throw new RuntimeException("Error reading persons from S3", e);
        }
    }

    public PersonData save(PersonData person) {
        List<PersonData> persons = findAll();

        if (person.id() == null) {
            // New person
            PersonData newPerson = new PersonData(
                    idGenerator.getAndIncrement(),
                    person.name(),
                    person.age(),
                    person.tags()
            );
            persons.add(newPerson);
            saveAll(persons);
            return newPerson;
        } else {
            // Update existing
            persons = persons.stream()
                    .map(p -> p.id().equals(person.id()) ? person : p)
                    .collect(Collectors.toList());
            saveAll(persons);
            return person;
        }
    }

    public PersonData findById(Long id) {
        return findAll().stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .orElse(null);
    }

    public boolean deleteById(Long id) {
        List<PersonData> persons = findAll();
        boolean removed = persons.removeIf(p -> p.id().equals(id));
        if (removed) {
            saveAll(persons);
        }
        return removed;
    }

    public List<PersonData> findByName(String name) {
        return findAll().stream()
                .filter(p -> p.name().equals(name))
                .collect(Collectors.toList());
    }

    public List<PersonData> findAdults() {
        return findAll().stream()
                .filter(p -> p.age() >= 18)
                .collect(Collectors.toList());
    }

    private void saveAll(List<PersonData> persons) {
        try {
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(persons);
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(fileKey)
                            .contentType("application/json")
                            .build(),
                    RequestBody.fromString(json)
            );
        } catch (Exception e) {
            throw new RuntimeException("Error writing persons to S3", e);
        }
    }

    // Inner class to represent person data in S3
    public record PersonData(Long id, String name, int age, List<String> tags) {}
}

