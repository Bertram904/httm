package org.example.demo.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.cloudinary.utils.ObjectUtils;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
public class CloudService {
    private final Cloudinary cloudinary;
    private final Map<String, String> uploadedUrls = new HashMap<>();

    public CloudService() {
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "dnmtlq9ak",
                "api_key", "328669687845215",
                "api_secret", "G60Js-1xkDvghBlzqDohfPLIBus",
                "secure", true
        ));
    }

    public String uploadSingleFile(File fileToUpload, String publicId) throws IOException {
        if (fileToUpload == null || !fileToUpload.exists()) {
            throw new IOException("File does not exist or is null: " + fileToUpload);
        }

        Map uploadOptions = ObjectUtils.asMap(
                "public_id", publicId,
                "overwrite", true,
                "resource_type", getResourceType(fileToUpload.getName()) // Tự động phát hiện "image" hoặc "raw"
        );

        Map result = cloudinary.uploader().upload(fileToUpload, uploadOptions);

        String url = (String) result.get("secure_url");
        if (url == null) {
            throw new IOException("Cloudinary upload failed, secure_url is null.");
        }

        uploadedUrls.put(fileToUpload.getName(), url);
        System.out.println("Uploaded single file: " + url);

        return url;
    }

    public String uploadFile(String localPath, String datasetId) throws IOException {
        File folder = new File(localPath);
        if (!folder.exists()) throw new IOException("Folder not exist! " + localPath);

        String basePath = datasetId + "/" + folder.getName();
        uploadDirectory(folder, basePath, folder.toPath());
        return basePath;
    }

    private void uploadDirectory(File dir, String basePath, Path root) throws IOException {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File f : files) {
            if (f.isDirectory()) uploadDirectory(f, basePath, root);
            else {
                String relative = root.relativize(f.toPath()).toString().replace("\\", "/");
                String publicId = basePath + "/" + removeExtension(relative);
                Map result = cloudinary.uploader().upload(f, ObjectUtils.asMap(
                        "public_id", publicId,
                        "overwrite", true,
                        "resource_type", getResourceType(f.getName())
                ));
                String url = (String) result.get("secure_url");
                uploadedUrls.put(f.getName(), url);
                System.out.println("Uploaded" + url);
            }
        }
    }

    public Map<String, String> getUploadedUrlsMap() {
        return uploadedUrls;
    }

    private String removeExtension(String name) {
        int dot = name.lastIndexOf('.');
        return (dot > 0) ? name.substring(0, dot) : name;
    }

    private String getResourceType(String fileName) {
        String ext = "";
        int dot = fileName.lastIndexOf('.');
        if (dot > 0) ext = fileName.substring(dot + 1).toLowerCase();
        if (ext.matches("jpe?g|png|gif|webp|bmp|svg")) return "image";
        return "raw";
    }
}
