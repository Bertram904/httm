package org.example.demo.service;

import org.example.demo.model.MetadataSample;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class FileService {
    private static final String tmp = System.getProperty("java.io.tmpdir");

    public FileService() {
        File file = new File(tmp);
        if (!file.exists()) {
            file.mkdir();
        }
    }

    // Giai nen File Zip
    public void unzipFile(File zipFile) throws IOException {
        File destDir = new File(System.getProperty("java.io.tmpdir"), zipFile.getName().replace(".zip", ""));
        if (!destDir.exists()) {
            destDir.mkdir();
        }

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                File newFile = new File(destDir, entry.getName());
                //ton tai thu muc cha
                if (entry.isDirectory()) {
                    newFile.mkdir();
                } else {
                    // tao thu muc cha
                    File parent = newFile.getParentFile();
                    if (parent != null && !parent.exists()) {
                        parent.mkdirs();
                    }
                    //ghi
                    try (FileOutputStream fos = new FileOutputStream(newFile)) {
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = zis.read(buffer)) != -1) {
                            fos.write(buffer, 0, len);
                        }
                    }
                }
                zis.closeEntry();
            }
        }
    }

    //Don dep File
    public void cleanUpFile(File zipFile) {
        if (!zipFile.exists() || zipFile == null) {
            return;
        }

        try {
            if (zipFile.isDirectory()) {
                //Xoa toan bo
                Files.walkFileTree(zipFile.toPath(), new SimpleFileVisitor<Path>() {
                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes a) throws IOException {
                        Files.deleteIfExists(file);
                        return FileVisitResult.CONTINUE;
                    }
                    @Override
                    public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                        Files.deleteIfExists(dir);
                        return FileVisitResult.CONTINUE;
                    }
                });
            } else {
                Files.deleteIfExists(zipFile.toPath());
            }
            System.out.println("Don dep thanh cong");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
