package com.dietlog.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.dietlog.model.UserProfile;

class CsvUserRepositoryTest {

    @TempDir
    Path tempDir;

    private CsvUserRepository repository;
    private Path filePath;

    private final LocalDate CREATED_DATE =
            LocalDate.of(2026, 11, 18);

    @BeforeEach
    void setUp() {
        filePath = tempDir.resolve("users.csv");
        repository = new CsvUserRepository(filePath);
    }

    @Test
    void shouldCreateCsvFileWithHeader() throws IOException {

        assertTrue(Files.exists(filePath));

        String content = Files.readString(filePath);

        assertTrue(content.contains(
                "userId,name,age,calories,protein,carbohydrates,fat,createdDate"
        ));
    }

    @Test
    void shouldSaveAndRetrieveUser() {

        UserProfile user = createUser(
                "USR-101", "Test User"
        );

        repository.save(user);

        Optional<UserProfile> result =
                repository.findById("USR-101");

        assertTrue(result.isPresent());
        assertEquals("Test User", result.get().getName());
        assertEquals(20, result.get().getAge());
    }

    @Test
    void shouldRejectNullUser() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(null)
        );
    }

    @Test
    void shouldRejectDuplicateUserId() {

        UserProfile user = createUser(
                "USR-101", "Test User"
        );

        repository.save(user);

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(user)
        );
    }

    @Test
    void shouldReturnAllSavedUsers() {

        repository.save(createUser(
                "USR-101", "User One"
        ));

        repository.save(createUser(
                "USR-102", "User Two"
        ));

        List<UserProfile> users = repository.findAll();

        assertEquals(2, users.size());
    }

    @Test
    void shouldCheckWhetherUserExists() {

        repository.save(createUser(
                "USR-101", "Test User"
        ));

        assertTrue(repository.existsById("USR-101"));
        assertFalse(repository.existsById("USR-999"));
    }

    @Test
    void shouldDeleteUserSuccessfully() {

        repository.save(createUser(
                "USR-101", "Test User"
        ));

        repository.deleteById("USR-101");

        assertFalse(repository.existsById("USR-101"));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldPreserveCreatedDateAfterSaving() {

        repository.save(createUser(
                "USR-101", "Test User"
        ));

        UserProfile result =
                repository.findById("USR-101").orElseThrow();

        assertEquals(CREATED_DATE, result.getCreatedDate());
    }

    @Test
    void shouldPreserveCommasAndQuotesInUserName() {

        String name = "John, \"Smith\"";

        repository.save(createUser(
                "USR-101", name
        ));

        UserProfile result =
                repository.findById("USR-101").orElseThrow();

        assertEquals(name, result.getName());
    }

    private UserProfile createUser(String userId, String name) {

        return new UserProfile(
                userId,
                name,
                20,
                2000,
                100,
                250,
                70,
                CREATED_DATE
        );
    }
}