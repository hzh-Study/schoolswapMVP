package edu.campus.schoolswap.listing;

import edu.campus.schoolswap.common.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ImageStorageService {
    private static final Logger log = LoggerFactory.getLogger(ImageStorageService.class);
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private final Path root;

    public ImageStorageService(@Value("${app.upload-dir:./uploads}") String uploadDirectory) {
        this.root = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public List<String> store(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) return List.of();
        List<MultipartFile> nonEmpty = files.stream().filter(file -> !file.isEmpty()).toList();
        if (nonEmpty.size() > 3) throw badImage("商品图片最多上传 3 张");
        List<String> stored = new ArrayList<>();
        try {
            Path imageDirectory = root.resolve("images").normalize();
            if (!imageDirectory.startsWith(root)) throw new IOException("invalid image directory");
            Files.createDirectories(imageDirectory);
            for (MultipartFile file : nonEmpty) {
                if (file.getSize() > MAX_BYTES) throw badImage("单张图片不能超过 5 MB");
                String contentType = file.getContentType();
                String extension = "image/png".equals(contentType) ? ".png"
                        : "image/jpeg".equals(contentType) ? ".jpg" : null;
                if (extension == null) throw badImage("仅支持 PNG 或 JPEG 图片");
                byte[] content = file.getBytes();
                var image = ImageIO.read(new ByteArrayInputStream(content));
                if (image == null || image.getWidth() > 8000 || image.getHeight() > 8000) {
                    throw badImage("图片内容无效或尺寸过大");
                }
                String relativePath = "images/" + UUID.randomUUID() + extension;
                Path target = root.resolve(relativePath).normalize();
                if (!target.startsWith(root)) throw new IOException("invalid image path");
                Files.write(target, content);
                stored.add(relativePath);
            }
            return List.copyOf(stored);
        } catch (ApiException exception) {
            delete(stored);
            throw exception;
        } catch (IOException exception) {
            delete(stored);
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "IMAGE_STORAGE_FAILED", "商品图片保存失败");
        }
    }

    public void delete(List<String> relativePaths) {
        for (String relativePath : relativePaths) {
            Path path = root.resolve(relativePath).normalize();
            if (path.startsWith(root)) {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException exception) {
                    log.warn("Failed to remove an incomplete product image at {}", path, exception);
                }
            }
        }
    }

    public String url(String relativePath) { return "/uploads/" + relativePath; }
    public Path root() { return root; }

    private ApiException badImage(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "INVALID_IMAGE", message);
    }
}
