package com.sanaltemsilcim.gorev2_resource.document.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final int MAX_BYTES = 20 * 1024 * 1024;
    private final Path rootLocation;

    public FileStorageService(@Value("${app.storage.location:uploads}") String storageLocation) {
        this.rootLocation = Paths.get(storageLocation).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.rootLocation);
        } catch (IOException e) {
            throw new IllegalStateException("Dosya saklama dizini oluşturulamadı.", e);
        }
    }

    public static class StoredFile {
        private String name;
        private long size;
        private String checksum;

        public StoredFile() {}

        public StoredFile(String name, long size, String checksum) {
            this.name = name;
            this.size = size;
            this.checksum = checksum;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public long getSize() {
            return size;
        }

        public void setSize(long size) {
            this.size = size;
        }

        public String getChecksum() {
            return checksum;
        }

        public void setChecksum(String checksum) {
            this.checksum = checksum;
        }
    }

    public StoredFile store(InputStream inputStream, String originalFilename) {
        if (inputStream == null) {
            throw new IllegalArgumentException("Kaydedilecek dosya akışı boş olamaz.");
        }

        String extension = extractExtension(originalFilename).toLowerCase(Locale.ROOT);
        String storedFileName = UUID.randomUUID() + extension;
        Path targetPath = resolveSafePath(storedFileName);

        try (inputStream) {
            byte[] data = inputStream.readNBytes(MAX_BYTES + 1);
            if (data.length == 0 || data.length > MAX_BYTES)
                throw new IllegalArgumentException(
                        "Dosya boyutu 1 bayt ile 20 MB arasında olmalıdır.");
            Files.write(targetPath, data, StandardOpenOption.CREATE_NEW);
            return new StoredFile(storedFileName, data.length, calculateSha256(data));
        } catch (IOException e) {
            throw new IllegalStateException("Dosya diske kaydedilirken hata oluştu.", e);
        }
    }

    public byte[] readAllBytes(String storedFileName) {
        Path targetPath = resolveSafePath(storedFileName);
        if (!Files.exists(targetPath)
                || !Files.isRegularFile(targetPath, LinkOption.NOFOLLOW_LINKS)) {
            throw new IllegalArgumentException("Dosya bulunamadı: " + storedFileName);
        }

        try {
            return Files.readAllBytes(targetPath);
        } catch (IOException e) {
            throw new IllegalStateException("Dosya okunurken hata oluştu.", e);
        }
    }

    public boolean delete(String storedFileName) {
        if (storedFileName == null || storedFileName.isBlank()) {
            return false;
        }
        Path targetPath = resolveSafePath(storedFileName);
        try {
            return Files.deleteIfExists(targetPath);
        } catch (IOException e) {
            throw new IllegalStateException("Dosya silinirken hata oluştu.", e);
        }
    }

    public String calculateSha256(byte[] content) {
        if (content == null) {
            throw new IllegalArgumentException("Checksum hesaplanacak içerik boş olamaz.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content);
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algoritması bulunamadı.", e);
        }
    }

    private Path resolveSafePath(String storedFileName) {
        if (storedFileName == null || storedFileName.isBlank()) {
            throw new IllegalArgumentException("Geçersiz dosya adı.");
        }
        if (!storedFileName.matches("[0-9a-fA-F-]{36}\\.[a-z0-9]{1,8}"))
            throw new SecurityException("Geçersiz depolama anahtarı.");
        Path resolved = this.rootLocation.resolve(storedFileName).normalize();
        // Path traversal (../) saldırılarına karşı kök dizin dışına çıkmayı engeller
        if (!resolved.startsWith(this.rootLocation)) {
            throw new SecurityException("Geçersiz dosya yolu erişimi.");
        }
        return resolved;
    }

    public String mediaType(String filename) {
        return switch (extractExtension(filename).toLowerCase(Locale.ROOT)) {
            case ".pdf" -> "application/pdf";
            case ".png" -> "image/png";
            case ".jpg", ".jpeg" -> "image/jpeg";
            case ".docx" ->
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case ".xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case ".pptx" ->
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            case ".txt" -> "text/plain";
            default -> throw new IllegalArgumentException("Desteklenmeyen dosya türü.");
        };
    }

    private String extractExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex);
    }
}
