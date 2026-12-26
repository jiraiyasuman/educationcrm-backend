package com.educationcrm_global.service.impl;

import com.educationcrm_global.exception.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Component
public class CourseImageStorage {
    private final Path directory;
    private final String urlPrefix;
    public CourseImageStorage(@Value("${crm.upload.directory:./uploads}") String directory,
                              @Value("${crm.upload.url-prefix:/uploads/}") String urlPrefix) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
        this.urlPrefix = urlPrefix.endsWith("/") ? urlPrefix : urlPrefix + "/";
    }
    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty() || file.getSize() > 5L * 1024 * 1024)
            throw new ValidationException("A JPEG or PNG image up to 5 MB is required");
        BufferedImage image;
        try (var raw = file.getInputStream(); ImageInputStream stream = ImageIO.createImageInputStream(raw)) {
            if (stream == null) throw new ValidationException("Invalid image");
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new ValidationException("Invalid image");
            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName();
                if (!format.equalsIgnoreCase("JPEG") && !format.equalsIgnoreCase("PNG"))
                    throw new ValidationException("Only JPEG and PNG images are supported");
                reader.setInput(stream);
                if ((long) reader.getWidth(0) * reader.getHeight(0) > 12_000_000L)
                    throw new ValidationException("Image dimensions are too large");
                image = reader.read(0);
            } finally { reader.dispose(); }
        }
        Files.createDirectories(directory);
        String filename = UUID.randomUUID() + ".png";
        Path target = directory.resolve(filename);
        try {
            if (!ImageIO.write(image, "png", target.toFile())) throw new IOException("Image encoding failed");
        } catch (IOException | RuntimeException ex) {
            Files.deleteIfExists(target); throw ex;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) {
                        try { Files.deleteIfExists(target); }
                        catch (IOException ignored) { /* orphan cleanup can retry */ }
                    }
                }
            });
        }
        return urlPrefix + filename;
    }
}
