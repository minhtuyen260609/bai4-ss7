package org.example.bai4ss7.service;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.example.bai4ss7.dto.FoodForm;
import org.example.bai4ss7.model.Food;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FoodService {
    public static final String STORAGE_DIRECTORY = "C:/RikkeiFood_Temp";

    private final Map<Long, Food> temporaryFoods = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong();

    public Food save(FoodForm foodForm) throws IOException {
        validate(foodForm);

        Path storageDirectory = Paths.get(STORAGE_DIRECTORY);
        Files.createDirectories(storageDirectory);

        MultipartFile image = foodForm.getImage();
        String originalFileName = extractOriginalFileName(image);
        String storedFileName = generateUniqueFileName(storageDirectory, originalFileName);
        Path targetPath = storageDirectory.resolve(storedFileName);

        try (InputStream inputStream = image.getInputStream()) {
            Files.copy(inputStream, targetPath);
        }

        Food food = new Food();
        food.setId(idGenerator.incrementAndGet());
        food.setName(foodForm.getName().trim());
        food.setDescription(foodForm.getDescription().trim());
        food.setPrice(foodForm.getPrice());
        food.setOriginalFileName(originalFileName);
        food.setStoredFileName(storedFileName);
        food.setPhysicalPath(targetPath.toAbsolutePath().toString());
        food.setImageUrl("/uploads/" + storedFileName);

        temporaryFoods.put(food.getId(), food);
        return food;
    }

    public Optional<Food> findById(Long id) {
        return Optional.ofNullable(temporaryFoods.get(id));
    }

    private void validate(FoodForm foodForm) {
        if (!StringUtils.hasText(foodForm.getName())) {
            throw new IllegalArgumentException("Ten mon an khong duoc de trong.");
        }
        if (!StringUtils.hasText(foodForm.getDescription())) {
            throw new IllegalArgumentException("Mo ta khong duoc de trong.");
        }
        if (foodForm.getPrice() == null || foodForm.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Gia mon an phai lon hon 0.");
        }
        if (foodForm.getImage() == null || foodForm.getImage().isEmpty()) {
            throw new IllegalArgumentException("Vui long chon anh cho mon an.");
        }
    }

    private String extractOriginalFileName(MultipartFile image) {
        String candidate = image.getOriginalFilename();
        if (!StringUtils.hasText(candidate)) {
            return "upload.bin";
        }

        String cleanName = Paths.get(candidate).getFileName().toString();
        String sanitized = cleanName.replaceAll("[^a-zA-Z0-9._-]", "_");
        return StringUtils.hasText(sanitized) ? sanitized : "upload.bin";
    }

    private String generateUniqueFileName(Path storageDirectory, String originalFileName) {
        String fileName = System.currentTimeMillis() + "_" + originalFileName;
        Path candidate = storageDirectory.resolve(fileName);
        int duplicateCounter = 1;

        while (Files.exists(candidate)) {
            fileName = System.currentTimeMillis() + "_" + duplicateCounter + "_" + originalFileName;
            candidate = storageDirectory.resolve(fileName);
            duplicateCounter++;
        }

        return fileName;
    }
}
