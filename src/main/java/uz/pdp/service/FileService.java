package uz.pdp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import uz.pdp.exception.InvalidFileException;
import uz.pdp.exception.NotFoundException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

@Service
public class FileService {

    private static final Set<String> ALLOWED = Set.of("pdf", "png", "jpg", "jpeg", "txt", "docx");

    private final Path uploadDir;

    public FileService(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadDir);
    }

    /** Faylni UUID nom bilan saqlaydi va shu nomni qaytaradi. */
    public String save(MultipartFile file) throws IOException {
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (extension == null || !ALLOWED.contains(extension.toLowerCase())) {
            throw new InvalidFileException("error.file.type");
        }
        String name = UUID.randomUUID() + "." + extension.toLowerCase();
        file.transferTo(uploadDir.resolve(name));
        return name;
    }

    public Resource load(String name) {
        Resource resource = new FileSystemResource(uploadDir.resolve(name));
        if (!resource.exists()) {
            throw new NotFoundException("error.file.notFound");
        }
        return resource;
    }

    public void delete(String name) throws IOException {
        if (name != null) {
            Files.deleteIfExists(uploadDir.resolve(name));
        }
    }
}
