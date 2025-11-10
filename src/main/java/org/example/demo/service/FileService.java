package org.example.demo.service;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class FileService {

    public File unzipFile(File zipFile, String destDir) throws IOException {
        File destFolder = new File(destDir);
        if (!destFolder.exists()) {
            destFolder.mkdirs();
        }
        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zipFile)))) {
            ZipEntry zipEntry;
            while ((zipEntry = zis.getNextEntry()) != null) {
                if (!zipEntry.isDirectory()) {
                    File newFile = new File(destFolder, zipEntry.getName());
                    newFile.getParentFile().mkdirs();
                    Files.copy(zis, newFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
                zis.closeEntry();
            }
        }
        return destFolder;
    }

    public void collectFilesRecursively(File dir, Map<String, File> imageMap, Map<String, File> labelMap) {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                collectFilesRecursively(file, imageMap, labelMap);
            } else {
                String base = getBaseName(file.getName());
                if (file.getName().endsWith(".txt")) {
                    labelMap.put(base, file);
                } else if (file.getName().matches(".*\\.(jpg|jpeg|png)$")) {
                    imageMap.put(base, file);
                }
            }
        }
    }

    public String getBaseName(String name) {
        int dot = name.lastIndexOf('.');
        return (dot > 0) ? name.substring(0, dot) : name;
    }

    public void cleanUpFile(File file) {
        if (file == null || !file.exists()) return;
        if (file.isDirectory()) {
            try {
                // Xóa đệ quy thư mục
                Files.walk(file.toPath())
                        .sorted(Comparator.reverseOrder())
                        .map(Path::toFile)
                        .forEach(File::delete);
            } catch (IOException e) {
                System.err.println("Không thể xóa thư mục tạm: " + file.getAbsolutePath());
            }
        } else {
            file.delete();
        }
    }
}