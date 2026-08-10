package be.bstorm.eventservice.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Component
@Slf4j
public class FileUtils {

    private static final Path IMAGES_DIR = Paths.get("./images");

    public String saveImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }

        // Créer le dossier s'il n'existe pas
        Files.createDirectories(IMAGES_DIR);

        // Extraire l'extension
        String extension = getFileExtension(file.getOriginalFilename());

        // Générer un nom unique avec UUID
        String fileName = UUID.randomUUID() + extension;

        // Sauvegarder le fichier
        Path filePath = IMAGES_DIR.resolve(fileName);
        Files.write(filePath, file.getBytes());

        log.info("Image saved: {}", fileName);
        return fileName;
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
}