package com.bandarusilks.api.media;

import com.bandarusilks.api.common.exception.ApiException;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** Admin image upload (ROLE_ADMIN via /api/admin/**) and public image serving. */
@RestController
@RequiredArgsConstructor
public class ImageController {

    private final StoredImageRepository repository;

    @PostMapping("/api/admin/images")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        String type = file.getContentType();
        if (type == null || !type.startsWith("image/")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only image files are allowed");
        }
        var img = new StoredImage();
        img.setContentType(type);
        img.setData(file.getBytes());
        return Map.of("path", "/api/images/" + repository.save(img).getId());
    }

    @GetMapping("/api/images/{id}")
    public ResponseEntity<byte[]> get(@PathVariable Long id) {
        var img = repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Image not found"));
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(365, TimeUnit.DAYS).cachePublic())
                .contentType(MediaType.parseMediaType(img.getContentType()))
                .body(img.getData());
    }
}
