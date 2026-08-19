package com.example.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@TestPropertySource(properties = "file.upload-dir=${java.io.tmpdir}image-upload-app-test/")
class FileUploadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private Path uploadDir;

    @BeforeEach
    void setUp() throws IOException {
        uploadDir = Paths.get(System.getProperty("java.io.tmpdir"), "image-upload-app-test");
        Files.createDirectories(uploadDir);
        Files.writeString(uploadDir.resolve("old-photo.png"), "fake image content");
        Files.writeString(uploadDir.resolve("second-photo.jpg"), "another fake image");
    }

    @Test
    void renameImage_shouldRenameFile() throws Exception {
        mockMvc.perform(post("/rename/old-photo.png").param("newName", "new-photo.png"))
                .andExpect(status().is3xxRedirection());

        assertThat(Files.exists(uploadDir.resolve("new-photo.png"))).isTrue();
        assertThat(Files.exists(uploadDir.resolve("old-photo.png"))).isFalse();
    }

    @Test
    void downloadSelected_shouldReturnZip() throws Exception {
        mockMvc.perform(get("/download-selected")
                        .param("files", "old-photo.png")
                        .param("files", "second-photo.jpg"))
                .andExpect(status().isOk());
    }
}
