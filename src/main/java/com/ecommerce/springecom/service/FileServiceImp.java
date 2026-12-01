package com.ecommerce.springecom.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileServiceImp implements FileService {

    @Override
    public String uploadImage(MultipartFile file, String path) throws IOException {
        String originalFileName = file.getOriginalFilename();

        String randomId = UUID.randomUUID().toString();

        String fileName = randomId.concat(originalFileName.substring(originalFileName.lastIndexOf('.')));

        Path uploadDirectory = Paths.get(path).toAbsolutePath().normalize();
        Files.createDirectories(uploadDirectory);
        Path destination = uploadDirectory.resolve(fileName);
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, destination);
        }
        return fileName;
    }
}
