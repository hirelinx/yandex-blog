package ru.hirelinx.blog.unit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import ru.hirelinx.blog.exception.NoSuchFileException;
import ru.hirelinx.blog.service.FilesService;
import ru.hirelinx.blog.service.FilesServiceImpl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FilesServiceTest {
    @TempDir
    Path uploadsDir;

    private FilesService filesService;

    @BeforeEach
    public void setUp() {
        filesService = new FilesServiceImpl(uploadsDir.toString());
    }

    @Test
    public void givenMultipartFile_whenUpload_thenFileSavedAndOriginalNameReturned() throws IOException {
        var content = "hello".getBytes(StandardCharsets.UTF_8);
        var multipartFile = new MockMultipartFile("file", "original.png", "image/png", content);
        var newFileName = "1.png";

        var returnedName = filesService.upload(multipartFile, newFileName);

        var savedFile = uploadsDir.resolve(newFileName);
        assertEquals("original.png", returnedName);
        assertTrue(Files.exists(savedFile));
        assertArrayEquals(content, Files.readAllBytes(savedFile));
    }

    @Test
    public void givenMissingUploadsDir_whenUpload_thenDirectoryCreatedAndFileSaved() throws IOException {
        var nestedDir = uploadsDir.resolve("nested").resolve("uploads");
        filesService = new FilesServiceImpl(nestedDir.toString());

        var content = "data".getBytes(StandardCharsets.UTF_8);
        var multipartFile = new MockMultipartFile("file", "photo.jpg", "image/jpeg", content);

        filesService.upload(multipartFile, "photo.jpg");

        assertTrue(Files.exists(nestedDir));
        assertTrue(Files.exists(nestedDir.resolve("photo.jpg")));
    }

    @Test
    public void givenExistingFile_whenDownload_thenReturnResourceWithContent() throws IOException {
        var filename = "1.png";
        var content = "image-bytes".getBytes(StandardCharsets.UTF_8);
        Files.write(uploadsDir.resolve(filename), content);

        Resource resource = filesService.download(filename);

        assertArrayEquals(content, resource.getContentAsByteArray());
    }

    @Test
    public void givenMissingFile_whenDownload_thenThrowNoSuchFileException() {
        assertThrows(NoSuchFileException.class, () -> filesService.download("missing.png"));
    }
}
