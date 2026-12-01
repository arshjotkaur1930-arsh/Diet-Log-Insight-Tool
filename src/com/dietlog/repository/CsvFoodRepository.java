package com.dietlog.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dietlog.model.FoodItem;

/**
 * CSV-based implementation of FoodRepository.
 *
 * Manages persistent storage of food catalogue records.
 */
public class CsvFoodRepository implements FoodRepository {

    private static final String HEADER =
            "foodId,name,calories,protein,carbohydrates,fat";

    private final Path filePath;

    public CsvFoodRepository(Path filePath) {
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
                    "Unable to initialize food storage.",
                    exception
            );
        }
    }

    @Override
    public void save(FoodItem food) {
    	if (food == null) {
    	    throw new IllegalArgumentException(
    	            "Food item cannot be null."
    	    );
    	}

        if (existsById(food.getFoodId())) {
            throw new IllegalArgumentException(
                    "Food ID already exists: " + food.getFoodId()
            );
        }

        String record = String.join(",",
                food.getFoodId(),
                escapeCsv(food.getName()),
                String.valueOf(food.getCaloriesPer100g()),
                String.valueOf(food.getProteinPer100g()),
                String.valueOf(food.getCarbohydratesPer100g()),
                String.valueOf(food.getFatPer100g())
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
                    "Unable to save food item.",
                    exception
            );
        }
    }

    @Override
    public Optional<FoodItem> findById(String foodId) {
        return findAll().stream()
                .filter(food -> food.getFoodId().equals(foodId))
                .findFirst();
    }

    @Override
    public List<FoodItem> findAll() {
        List<FoodItem> foods = new ArrayList<>();

        try {
            List<String> records = Files.readAllLines(
                    filePath,
                    StandardCharsets.UTF_8
            );

            for (int index = 1; index < records.size(); index++) {

                try {
                    String[] fields = parseCsvLine(records.get(index));

                    if (fields.length != 6) {
                        throw new IllegalArgumentException(
                                "Expected 6 fields but found " + fields.length
                        );
                    }

                    FoodItem food = new FoodItem(
                            fields[0],
                            fields[1],
                            Double.parseDouble(fields[2]),
                            Double.parseDouble(fields[3]),
                            Double.parseDouble(fields[4]),
                            Double.parseDouble(fields[5])
                    );

                    foods.add(food);

                } catch (RuntimeException exception) {
                    throw new IllegalStateException(
                            "Invalid food record at line " + (index + 1)
                                    + ": " + exception.getMessage(),
                            exception
                    );
                }
            }

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to read food catalogue.",
                    exception
            );
        }

        return foods;
    }
   
    @Override
    public boolean existsById(String foodId) {
        return findById(foodId).isPresent();
    }

    @Override
    public void deleteById(String foodId) {

        List<FoodItem> foods = findAll();

        boolean removed = foods.removeIf(
                food -> food.getFoodId().equals(foodId)
        );

        if (!removed) {
            return;
        }

        List<String> records = new ArrayList<>();
        records.add(HEADER);

        for (FoodItem food : foods) {
            records.add(String.join(",",
                    food.getFoodId(),
                    escapeCsv(food.getName()),
                    String.valueOf(food.getCaloriesPer100g()),
                    String.valueOf(food.getProteinPer100g()),
                    String.valueOf(food.getCarbohydratesPer100g()),
                    String.valueOf(food.getFatPer100g())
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
                    "Unable to delete food item.",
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
