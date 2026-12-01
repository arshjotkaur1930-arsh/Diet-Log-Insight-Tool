package com.dietlog.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.dietlog.model.MealEntry;
import com.dietlog.model.MealType;

/**
 * CSV-based implementation of MealRepository.
 *
 * Manages persistent storage of daily meal records.
 */
public class CsvMealRepository implements MealRepository {

    private static final String HEADER =
            "entryId,userId,foodId,mealType,date,quantityInGrams";

    private final Path filePath;

    public CsvMealRepository(Path filePath) {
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
                        HEADER + System.lineSeparator(),
                        StandardCharsets.UTF_8
                );
            }

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to initialize meal storage.",
                    exception
            );
        }
    }

    @Override
    public void save(MealEntry entry) {
    	if (entry == null) {
    	    throw new IllegalArgumentException(
    	            "Meal entry cannot be null."
    	    );
    	}

        if (existsById(entry.getEntryId())) {
            throw new IllegalArgumentException(
                    "Meal entry ID already exists: "
                            + entry.getEntryId()
            );
        }

        String record = String.join(",",
                entry.getEntryId(),
                entry.getUserId(),
                entry.getFoodId(),
                entry.getMealType().name(),
                entry.getDate().toString(),
                String.valueOf(entry.getQuantityInGrams())
        );

        try {
            Files.writeString(
                    filePath,
                    record + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.APPEND
            );

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to save meal entry.",
                    exception
            );
        }
    }

    @Override
    public List<MealEntry> findAll() {
        List<MealEntry> entries = new ArrayList<>();

        try {
            List<String> records = Files.readAllLines(
                    filePath,
                    StandardCharsets.UTF_8
            );

            for (int index = 1; index < records.size(); index++) {

                try {
                    String[] fields = records.get(index).split(",", -1);

                    if (fields.length != 6) {
                        throw new IllegalArgumentException(
                                "Expected 6 fields but found " + fields.length
                        );
                    }

                    MealEntry entry = new MealEntry(
                            fields[0],
                            fields[1],
                            fields[2],
                            MealType.valueOf(fields[3]),
                            LocalDate.parse(fields[4]),
                            Double.parseDouble(fields[5])
                    );

                    entries.add(entry);

                } catch (RuntimeException exception) {
                    throw new IllegalStateException(
                            "Invalid meal record at line " + (index + 1)
                                    + ": " + exception.getMessage(),
                            exception
                    );
                }
            }

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to read meal records.",
                    exception
            );
        }

        return entries;
    }
    

    @Override
    public List<MealEntry> findByUserId(String userId) {

        return findAll().stream()
                .filter(entry ->
                        entry.getUserId().equals(userId))
                .toList();
    }

    @Override
    public List<MealEntry> findByDate(LocalDate date) {

        return findAll().stream()
                .filter(entry ->
                        entry.getDate().equals(date))
                .toList();
    }

    @Override
    public List<MealEntry> findByUserIdAndDate(
            String userId,
            LocalDate date) {

        return findAll().stream()
                .filter(entry ->
                        entry.getUserId().equals(userId)
                        && entry.getDate().equals(date))
                .toList();
    }

    @Override
    public boolean existsById(String entryId) {

        return findAll().stream()
                .anyMatch(entry ->
                        entry.getEntryId().equals(entryId));
    }

    @Override
    public void deleteById(String entryId) {

        List<MealEntry> entries = findAll();

        boolean removed = entries.removeIf(
                entry -> entry.getEntryId().equals(entryId)
        );

        if (!removed) {
            return;
        }

        List<String> records = new ArrayList<>();
        records.add(HEADER);

        for (MealEntry entry : entries) {

            records.add(String.join(",",
                    entry.getEntryId(),
                    entry.getUserId(),
                    entry.getFoodId(),
                    entry.getMealType().name(),
                    entry.getDate().toString(),
                    String.valueOf(entry.getQuantityInGrams())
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
                    "Unable to delete meal entry.",
                    exception
            );
        }
    }
}