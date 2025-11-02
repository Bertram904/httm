package org.example.demo.service;

import org.example.demo.dao.*;
import org.example.demo.model.*;

import java.io.*;
import java.nio.file.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

public class SampleService {
    private final SampleDAO sampleDAO;
    private final LabelDAO labelDAO;
    private final DatasetDAO datasetDAO;
    private final FileService fileService;
    private final CloudService cloudService;

    public SampleService() {
        this.sampleDAO = new SampleDAO();
        this.labelDAO = new LabelDAO();
        this.datasetDAO = new DatasetDAO();
        this.fileService = new FileService();
        this.cloudService = new CloudService();
    }

    public void processUpload(File zipFile, String datasetId, String datasetName, Admin adminUpload) throws Exception {
        fileService.unzipFile(zipFile);
        File extractFolder = new File(System.getProperty("java.io.tmpdir"), zipFile.getName().replace(".zip", ""));

        // 1. Upload toàn bộ folder
        String cloudBasePath = cloudService.uploadFile(extractFolder.getAbsolutePath(), datasetId);
        Map<String, String> uploadedUrls = cloudService.getUploadedUrlsMap();
        System.out.println("Upload dataset to Cloudinary: " + cloudBasePath);

        // 2.Phân loại file ảnh/label bằng phương pháp ĐỆ QUY
        Map<String, File> imageMap = new HashMap<>();
        Map<String, File> labelMap = new HashMap<>();
        collectFilesRecursively(extractFolder, imageMap, labelMap);

        System.out.println("[INFO] Tìm thấy " + imageMap.size() + " ảnh và " + labelMap.size() + " file nhãn.");

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            int nextSampleId = sampleDAO.getNextId(conn);

            for (String key : imageMap.keySet()) {
                File imgFile = imageMap.get(key);
                File txtFile = labelMap.get(key);

                if (txtFile == null) {
                    System.out.println(imgFile.getName() + "not search same .txt");
                    continue;
                }

                String newSampleId = String.format("SMP%03d", nextSampleId++);
                TrafficSignSample sample = new TrafficSignSample();
                sample.setId(newSampleId);
                sample.setName(imgFile.getName());
                sample.setPath(uploadedUrls.get(imgFile.getName()));
                sample.setCreatedAt(new Date());
                sample.setAdmin(adminUpload);

                List<PositionSignLabel> labels = parseLabelFile(txtFile.getAbsolutePath());
                sample.setpLabels(labels);

                sampleDAO.saveSample(conn, sample, datasetId);
            }

            TrafficSignDataset dataset = new TrafficSignDataset();
            dataset.setId(datasetId);
            dataset.setName(datasetName);
            dataset.setCloudPath(cloudBasePath);
            dataset.setIsUpdated(true);
            datasetDAO.updateDataset(conn, dataset); // Giả sử bạn có hàm này

            conn.commit();
            System.out.println("[SUCCESS] ✅ Lưu toàn bộ sample + link ảnh thành công!");
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void collectFilesRecursively(File dir, Map<String, File> imageMap, Map<String, File> labelMap) {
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

    // get sample
    public List<TrafficSignSample> getSamples() throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return sampleDAO.getSamples(conn);
        }
    }
    private List<PositionSignLabel> parseLabelFile(String filePath) throws IOException {
        List<PositionSignLabel> labels = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.trim().split("\\s+");
                if (p.length != 5) continue;
                PositionSignLabel l = new PositionSignLabel();
                TrafficSignLabel lbl = new TrafficSignLabel();
                lbl.setId(p[0]); // p[0] là class_id (ví dụ "0")
                l.setLabel(lbl);
                l.setxCenter(Float.parseFloat(p[1]));
                l.setyCenter(Float.parseFloat(p[2]));
                l.setWidth(Float.parseFloat(p[3]));
                l.setHeight(Float.parseFloat(p[4]));
                labels.add(l);
            }
        }
        return labels;
    }

    private String getBaseName(String name) {
        int dot = name.lastIndexOf('.');
        return (dot > 0) ? name.substring(0, dot) : name;
    }
}