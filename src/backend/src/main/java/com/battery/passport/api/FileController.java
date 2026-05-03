package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final Optional<FileStorageService> fileStorage;

    public FileController(@Autowired(required = false) Optional<FileStorageService> fileStorage) {
        this.fileStorage = fileStorage;
    }

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('OPERATOR','INSPECTOR','TECHNICIAN','ADMIN')")
    public ApiResponse<Map<String, String>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("batteryId") Long batteryId) {
        return fileStorage
                .map(fs -> ApiResponse.ok(Map.of("path", fs.upload(file, batteryId))))
                .orElse(ApiResponse.ok(Map.of("path", "storage-not-configured")));
    }

    @GetMapping("/url")
    public ApiResponse<Map<String, String>> getUrl(@RequestParam String path) {
        return fileStorage
                .map(fs -> ApiResponse.ok(Map.of("url", fs.getPresignedUrl(path))))
                .orElse(ApiResponse.ok(Map.of("url", "")));
    }
}
