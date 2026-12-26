package com.tereeza.storage;

import com.tereeza.config.TereezaProperties;
import com.tereeza.exception.FieldValidationException;
import com.tereeza.model.ImageType;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class PhotoValidator {
    private static final String REPORT_FIELD = "photos";

    private final long maxBytes;
    private final int maxCount;

    PhotoValidator(TereezaProperties properties) {
        this.maxBytes = properties.storage().maxPhotoBytes();
        this.maxCount = properties.storage().maxPhotosPerReport();
    }

    public List<ValidatedPhoto> validateAll(List<MultipartFile> files) {
        if (files == null) {
            return List.of();
        }
        List<MultipartFile> provided = files.stream().filter(f -> !f.isEmpty()).toList();
        if (provided.size() > maxCount) {
            throw new FieldValidationException(REPORT_FIELD, "You can add up to " + maxCount + " photos");
        }
        List<ValidatedPhoto> valid = new ArrayList<>(provided.size());
        for (MultipartFile file : provided) {
            valid.add(validate(file, REPORT_FIELD));
        }
        return valid;
    }

    public ValidatedPhoto validateRequired(MultipartFile file, String field) {
        if (file == null || file.isEmpty()) {
            throw new FieldValidationException(field, "A photo is required");
        }
        return validate(file, field);
    }

    private ValidatedPhoto validate(MultipartFile file, String field) {
        if (file.getSize() > maxBytes) {
            throw new FieldValidationException(field, "Each photo must be smaller than " + maxBytes / (1024 * 1024) + " MB");
        }
        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the uploaded photo", e);
        }
        ImageType type = ImageType.detect(content)
                .orElseThrow(() -> new FieldValidationException(field, "Photos must be JPEG, PNG or WebP images"));
        return new ValidatedPhoto(content, type);
    }
}
