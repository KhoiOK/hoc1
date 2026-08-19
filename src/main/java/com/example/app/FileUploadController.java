package com.example.app;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Controller
public class FileUploadController {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @GetMapping("/")
    public String index(Model model, Authentication authentication,
                        @RequestParam(value = "search", required = false) String search) {
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
        }
        loadUploadedImages(model, search);
        model.addAttribute("search", search == null ? "" : search.trim());
        return "index";
    }

    @PostMapping("/upload")
    public String handleFileUpload(@RequestParam("file") MultipartFile file, Model model) {
        if (file.isEmpty()) {
            model.addAttribute("message", "Vui lòng chọn ảnh để upload!");
            model.addAttribute("messageType", "warning");
            loadUploadedImages(model, "");
            return "index";
        }

        try {
            File uploadFolder = new File(uploadDir);
            if (!uploadFolder.exists()) {
                uploadFolder.mkdirs();
            }

            String originalFilename = Objects.requireNonNull(file.getOriginalFilename());
            String filename = System.currentTimeMillis() + "_" + originalFilename;
            Path filepath = Paths.get(uploadDir, filename);
            Files.write(filepath, file.getBytes());

            model.addAttribute("message", "Upload thành công: " + filename);
            model.addAttribute("messageType", "success");
        } catch (IOException e) {
            model.addAttribute("message", "Lỗi upload: " + e.getMessage());
            model.addAttribute("messageType", "error");
        }

        loadUploadedImages(model, "");
        return "index";
    }

    private void loadUploadedImages(Model model, String search) {
        List<String> images = new ArrayList<>();
        String keyword = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);

        try {
            File uploadFolder = new File(uploadDir);
            if (uploadFolder.exists() && uploadFolder.isDirectory()) {
                File[] files = uploadFolder.listFiles();
                if (files != null) {
                    List<File> sortedFiles = new ArrayList<>();
                    for (File file : files) {
                        if (file.isFile() && isImageFile(file.getName())) {
                            sortedFiles.add(file);
                        }
                    }
                    sortedFiles.sort(Comparator.comparing(File::getName));

                    for (File file : sortedFiles) {
                        if (keyword.isEmpty() || file.getName().toLowerCase(Locale.ROOT).contains(keyword)) {
                            images.add(file.getName());
                        }
                    }
                }
            }
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi tải danh sách ảnh: " + e.getMessage());
        }

        model.addAttribute("images", images);
    }

    @GetMapping("/download/{filename}")
    public ResponseEntity<byte[]> downloadImage(@PathVariable String filename) {
        try {
            String decodedFilename = URLDecoder.decode(filename, StandardCharsets.UTF_8);
            Path filepath = Paths.get(uploadDir, decodedFilename);
            if (Files.exists(filepath) && Files.isRegularFile(filepath)) {
                byte[] fileContent = Files.readAllBytes(filepath);
                String contentType = getMediaType(decodedFilename);

                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + decodedFilename + "\"")
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(fileContent);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/download-selected")
    public ResponseEntity<byte[]> downloadSelectedImages(@RequestParam("files") List<String> files) {
        if (files == null || files.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            try (ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream)) {
                for (String fileName : files) {
                    String decodedFilename = URLDecoder.decode(fileName, StandardCharsets.UTF_8);
                    Path filepath = Paths.get(uploadDir, decodedFilename);
                    if (!Files.exists(filepath) || !Files.isRegularFile(filepath) || !isImageFile(decodedFilename)) {
                        continue;
                    }

                    zipOutputStream.putNextEntry(new ZipEntry(decodedFilename));
                    zipOutputStream.write(Files.readAllBytes(filepath));
                    zipOutputStream.closeEntry();
                }
            }

            if (byteArrayOutputStream.size() == 0) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"images.zip\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(byteArrayOutputStream.toByteArray());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/rename/{filename}")
    public String renameImage(@PathVariable String filename,
                              @RequestParam("newName") String newName,
                              RedirectAttributes redirectAttributes) {
        try {
            String decodedFilename = URLDecoder.decode(filename, StandardCharsets.UTF_8);
            String cleanedName = newName == null ? "" : newName.trim();
            if (cleanedName.isEmpty()) {
                redirectAttributes.addFlashAttribute("message", "Tên ảnh không được để trống!");
                redirectAttributes.addFlashAttribute("messageType", "warning");
                return "redirect:/";
            }

            String extension = getExtension(decodedFilename);
            String finalName = cleanedName;
            if (!finalName.toLowerCase(Locale.ROOT).endsWith(extension.toLowerCase(Locale.ROOT))) {
                finalName = finalName + extension;
            }

            Path source = Paths.get(uploadDir, decodedFilename);
            Path target = Paths.get(uploadDir, finalName);
            if (!Files.exists(source)) {
                redirectAttributes.addFlashAttribute("message", "Ảnh không tồn tại!");
                redirectAttributes.addFlashAttribute("messageType", "error");
                return "redirect:/";
            }

            if (source.equals(target)) {
                redirectAttributes.addFlashAttribute("message", "Tên ảnh mới giống tên cũ!");
                redirectAttributes.addFlashAttribute("messageType", "warning");
                return "redirect:/";
            }

            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
            redirectAttributes.addFlashAttribute("message", "Đổi tên ảnh thành công: " + finalName);
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "Lỗi khi đổi tên ảnh: " + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }

        return "redirect:/";
    }

    @PostMapping("/delete/{filename}")
    public String deleteImage(@PathVariable String filename, RedirectAttributes redirectAttributes) {
        try {
            String decodedFilename = URLDecoder.decode(filename, StandardCharsets.UTF_8);
            Path filepath = Paths.get(uploadDir, decodedFilename);
            Files.deleteIfExists(filepath);
            redirectAttributes.addFlashAttribute("message", "Xóa ảnh thành công!");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("message", "Lỗi khi xóa ảnh: " + e.getMessage());
            redirectAttributes.addFlashAttribute("messageType", "error");
        }

        return "redirect:/";
    }

    @GetMapping("/uploads/{filename}")
    public ResponseEntity<?> getImage(@PathVariable String filename) {
        try {
            String decodedFilename = URLDecoder.decode(filename, StandardCharsets.UTF_8);
            Path filepath = Paths.get(uploadDir, decodedFilename);
            if (Files.exists(filepath)) {
                byte[] fileContent = Files.readAllBytes(filepath);
                String contentType = getMediaType(decodedFilename);
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(fileContent);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ResponseEntity.notFound().build();
    }

    private boolean isImageFile(String filename) {
        String lowercase = filename.toLowerCase();
        return lowercase.endsWith(".jpg") || lowercase.endsWith(".jpeg") ||
               lowercase.endsWith(".png") || lowercase.endsWith(".gif") ||
               lowercase.endsWith(".webp");
    }

    private String getExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot >= 0 && lastDot < filename.length() - 1) {
            return filename.substring(lastDot);
        }
        return ".jpg";
    }

    private String getMediaType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".webp")) return "image/webp";
        return "application/octet-stream";
    }
}
