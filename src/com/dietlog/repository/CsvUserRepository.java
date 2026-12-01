package com.dietlog.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import com.dietlog.model.UserProfile;

/**
 * CSV-based implementation of UserRepository.
 *
 * Responsible for persistent storage and retrieval
 * of user profile information.
 */
public class CsvUserRepository implements UserRepository {

    private final Path filePath;

    public CsvUserRepository(Path filePath) {
        this.filePath = filePath;
        initializeFile();
    }

    private void initializeFile() {
        try {
            Path parent = filePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            if (Files.notExists(filePath)) {
                Files.writeString(
                        filePath,
                        "userId,name,age,calories,protein,carbohydrates,fat,createdDate\n",
                        StandardCharsets.UTF_8
                );
            }

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to initialize user storage.",
                    exception
            );
        }
    }

    @Override
    public void save(UserProfile user) {
    	if (user == null) {
    	    throw new IllegalArgumentException(
    	            "User profile cannot be null."
    	    );
    	}
        if (existsById(user.getUserId())) {
            throw new IllegalArgumentException(
                    "User ID already exists: " + user.getUserId()
            );
        }

        String record = String.join(",",
                user.getUserId(),
                escapeCsv(user.getName()),
                String.valueOf(user.getAge()),
                String.valueOf(user.getDailyCalorieTarget()),
                String.valueOf(user.getProteinTarget()),
                String.valueOf(user.getCarbohydrateTarget()),
                String.valueOf(user.getFatTarget()),
                user.getCreatedDate().toString()
        );

        try {
            Files.writeString(
                    filePath,
                    record + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.APPEND
            );

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to save user profile.",
                    exception
            );
        }
    }

    @Override
    public Optional<UserProfile> findById(String userId) {
        return findAll().stream()
                .filter(user -> user.getUserId().equals(userId))
                .findFirst();
    }

    @Override
    public List<UserProfile> findAll() {
        List<UserProfile> users = new ArrayList<>();

        try {
            List<String> records = Files.readAllLines(
                    filePath,
                    StandardCharsets.UTF_8
            );

            for (int index = 1; index < records.size(); index++) {

                String[] fields;

                try {
                    fields = parseCsvLine(records.get(index));

                    if (fields.length != 8) {
                        throw new IllegalArgumentException(
                                "Expected 8 fields but found " + fields.length
                        );
                    }

                    UserProfile user = new UserProfile(
                            fields[0],
                            fields[1],
                            Integer.parseInt(fields[2]),
                            Double.parseDouble(fields[3]),
                            Double.parseDouble(fields[4]),
                            Double.parseDouble(fields[5]),
                            Double.parseDouble(fields[6]),
                            LocalDate.parse(fields[7])
                    );

                    users.add(user);

                } catch (RuntimeException exception) {
                    throw new IllegalStateException(
                            "Invalid user record at line " + (index + 1)
                                    + ": " + exception.getMessage(),
                            exception
                    );
                }
            }

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to read user profiles.",
                    exception
            );
        }

        return users;
    }
 
    @Override
    public boolean existsById(String userId) {
        return findById(userId).isPresent();
    }

    @Override
    public void deleteById(String userId) {
        List<UserProfile> users = findAll();

        boolean removed = users.removeIf(
                user -> user.getUserId().equals(userId)
        );

        if (!removed) {
            return;
        }

        List<String> records = new ArrayList<>();

        records.add(
                "userId,name,age,calories,protein,carbohydrates,fat,createdDate"
        );

        for (UserProfile user : users) {
            records.add(String.join(",",
                    user.getUserId(),
                    escapeCsv(user.getName()),
                    String.valueOf(user.getAge()),
                    String.valueOf(user.getDailyCalorieTarget()),
                    String.valueOf(user.getProteinTarget()),
                    String.valueOf(user.getCarbohydrateTarget()),
                    String.valueOf(user.getFatTarget()),
                    user.getCreatedDate().toString()
            ));
        }

        try {
            Files.write(
                    filePath,
                    records,
                    StandardCharsets.UTF_8
            );

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to delete user profile.",
                    exception
            );
        }
    }

    private static String escapeCsv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;

        for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);

            if (character == '"') {
                if (insideQuotes
                        && index + 1 < line.length()
                        && line.charAt(index + 1) == '"') {
                    field.append('"');
                    index++;
                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (character == ',' && !insideQuotes) {
                fields.add(field.toString());
                field.setLength(0);

            } else {
                field.append(character);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException(
                    "Malformed CSV record."
            );
        }

        fields.add(field.toString());

        return fields.toArray(new String[0]);
    }
}
