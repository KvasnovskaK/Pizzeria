package sk.ukf.udemy.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final String IMAGE_DIR = "uploads/images/pizza/";
    private static final String PROFILE_IMAGE_DIR = "uploads/images/profile/";

    // ===== MAX ROZMERY =====
    private static final int MAX_PIZZA_WIDTH = 1200;
    private static final int MAX_PIZZA_HEIGHT = 1200;

    private static final int MAX_PROFILE_WIDTH = 300;
    private static final int MAX_PROFILE_HEIGHT = 400;

    private BufferedImage resizeIfNeeded(
            BufferedImage original,
            int maxWidth,
            int maxHeight
    ) {
        int width = original.getWidth();
        int height = original.getHeight();

        if (width <= maxWidth && height <= maxHeight) {
            return original;
        }

        double scale = Math.min(
                (double) maxWidth / width,
                (double) maxHeight / height
        );

        int newWidth = (int) (width * scale);
        int newHeight = (int) (height * scale);

        BufferedImage resized =
                new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);

        resized.getGraphics().drawImage(
                original, 0, 0, newWidth, newHeight, null
        );

        return resized;
    }


    @Override
    public String storePizzaImage(MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("Súbor je prázdny");
        }

        BufferedImage image = ImageIO.read(file.getInputStream());
        if (image == null) {
            throw new IllegalArgumentException("Súbor nie je platný obrázok");
        }

        image = resizeIfNeeded(image, 1200, 1200);

        String originalFilename = file.getOriginalFilename();
        String extension =
                originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();

        if (!extension.matches("(png|jpg|jpeg|webp)")) {
            throw new IllegalArgumentException("Nepodporovaný typ obrázka");
        }

        String filename = UUID.randomUUID() + "." + extension;

        Path uploadPath = Paths.get(IMAGE_DIR);
        Files.createDirectories(uploadPath);

        Path filePath = uploadPath.resolve(filename);

        ImageIO.write(image, extension.equals("jpg") ? "jpeg" : extension, filePath.toFile());

        return filename;
    }





    @Override
    public String storeProfileImage(MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("Súbor je prázdny");
        }

        BufferedImage image = ImageIO.read(file.getInputStream());
        if (image == null) {
            throw new IllegalArgumentException("Súbor nie je platný obrázok");
        }

        image = resizeIfNeeded(image, 500, 500);

        String originalFilename = file.getOriginalFilename();
        String extension =
                originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();

        if (!extension.matches("(png|jpg|jpeg|webp)")) {
            throw new IllegalArgumentException("Nepodporovaný typ obrázka");
        }

        String filename = UUID.randomUUID() + "." + extension;

        Path uploadPath = Paths.get(PROFILE_IMAGE_DIR);
        Files.createDirectories(uploadPath);

        ImageIO.write(
                image,
                extension.equals("jpg") ? "jpeg" : extension,
                uploadPath.resolve(filename).toFile()
        );

        return filename;
    }




}