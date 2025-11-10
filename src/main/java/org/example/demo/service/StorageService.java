package org.example.demo.service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class StorageService {
    public static String ROOT_UPLOAD_PATH; // tro den thu muc uploads

    //Lưu file và trả về path
    public String saveFile(InputStream inputStream, String subfolder, String fileName) throws IOException {
        if (ROOT_UPLOAD_PATH == null) {
            throw new IOException("StorageService chưa được khởi tạo (ROOT_UPLOAD_PATH is null).");
        }

        // Tạo đường dẫn tuyệt đối đến thư mục con
        Path fullUploadDir = Paths.get(ROOT_UPLOAD_PATH, subfolder);
        if (!Files.exists(fullUploadDir)) {
            Files.createDirectories(fullUploadDir);
        }

        // Tạo đường dẫn tuyệt đối đến file
        Path fullFilePath = fullUploadDir.resolve(fileName);

        // Lưu file
        Files.copy(inputStream, fullFilePath, StandardCopyOption.REPLACE_EXISTING);

        // Trả về đường dẫn
        return subfolder + File.separator + fileName;
    }

    public File getFile(String relativePath) {
        if (ROOT_UPLOAD_PATH == null || relativePath == null) {
            return null;
        }
        if (relativePath.contains("..")) {
            return null;
        }
        return new File(ROOT_UPLOAD_PATH, relativePath);
    }
}