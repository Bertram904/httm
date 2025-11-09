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
    private final DatasetDAO datasetDAO;
    private final FileService fileService;
    private final CloudService cloudService;

    public SampleService() {
        this.sampleDAO = new SampleDAO();
        this.datasetDAO = new DatasetDAO();
        this.fileService = new FileService();
        this.cloudService = new CloudService();
    }

    public void processUpload(File zipFile, Admin adminUpload) throws Exception {
        fileService.unzipFile(zipFile);

        String datasetId = "DTS01";
        String datasetName = "Traffic Sign Dataset";

        File extractFolder = new File(System.getProperty("java.io.tmpdir"), zipFile.getName().replace(".zip", ""));

        // Thư mục đích để lưu ảnh crop
        File outputFolder = new File("D:/dataset/TrafficSignCrop");
        if (!outputFolder.exists()) outputFolder.mkdirs();

        Map<String, File> imageMap = new HashMap<>();
        Map<String, File> labelMap = new HashMap<>();
        collectFilesRecursively(extractFolder, imageMap, labelMap);

        System.out.println("Find " + imageMap.size() + " images and " + labelMap.size() + " label.");

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            int nextSampleId = sampleDAO.getNextId(conn);

            for (String key : imageMap.keySet()) {
                File imgFile = imageMap.get(key);
                File txtFile = labelMap.get(key);

                if (txtFile == null) {
                    System.out.println("⚠️ Warning: Image " + imgFile.getName() + " has no label file. Skipping.");
                    continue;
                }

                List<PositionSignLabel> labels = parseLabelFile(txtFile.getAbsolutePath());

                int cropIndex = 1;
                for (PositionSignLabel label : labels) {
                    File croppedImage = null;
                    try {
                        String baseName = getBaseName(imgFile.getName());
                        croppedImage = ImageProcessor.cropImage(imgFile, label, baseName, cropIndex);
                        File savedFile = new File(outputFolder, baseName + "_crop" + cropIndex + ".jpg");

                        // Di chuyển hoặc copy file crop vào thư mục đích
                        Files.move(croppedImage.toPath(), savedFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                        // ✅ Lưu sample với đường dẫn local
                        String newSampleId = String.format("TS%03d", nextSampleId++);
                        TrafficSignSample sample = new TrafficSignSample();
                        sample.setId(newSampleId);
                        sample.setName(savedFile.getName());
                        sample.setPath(savedFile.getAbsolutePath()); // đường dẫn local
                        sample.setCreatedAt(new Date());
                        sample.setAdmin(adminUpload);

                        List<PositionSignLabel> singleLabelList = new ArrayList<>();
                        singleLabelList.add(label);
                        sample.setpLabels(singleLabelList);

                        sampleDAO.saveSample(conn, sample, datasetId);
                        cropIndex++;

                    } finally {
                        if (croppedImage != null && croppedImage.exists()) {
                            croppedImage.delete(); // xóa bản tạm
                        }
                    }
                }
            }

            TrafficSignDataset dataset = new TrafficSignDataset();
            dataset.setId(datasetId);
            dataset.setName(datasetName);
            dataset.setCloudPath("LOCAL_STORAGE");
            dataset.setIsUpdated(true);
            datasetDAO.updateDataset(conn, dataset);

            conn.commit();
            System.out.println("✅ Upload done (saved locally at " + outputFolder.getAbsolutePath() + ")");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (fileService != null) {
                System.out.println("🧹 Cleaning temp files...");
                fileService.cleanUpFile(extractFolder);
                fileService.cleanUpFile(zipFile);
            }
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

    // get char samples
    public List<CharSample> getCharSamples() throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return sampleDAO.getCharSamples(conn);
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
                lbl.setId(p[0]);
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

    //Char Manage
    private List<PositionCharLabel> parseCharFile(String filePath) throws IOException {
        List<PositionCharLabel> labels = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.trim().split("\\s+");
                if (p.length != 5) continue;
                PositionCharLabel l = new PositionCharLabel();
                CharLabel lbl = new CharLabel();
                lbl.setId(p[0]);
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

    public void processCharUpload(File zipFile, Admin adminUpload) throws Exception {
        fileService.unzipFile(zipFile);
        String datasetId = "DTC01";
        String datasetName = "Char Dataset";
        File extractFolder = new File(System.getProperty("java.io.tmpdir"), zipFile.getName().replace(".zip", ""));

        String cloudBasePath = cloudService.uploadFile(extractFolder.getAbsolutePath(), datasetId);
        Map<String, String> uploadedUrls = cloudService.getUploadedUrlsMap();
        System.out.println("Upload dataset to Cloudinary: " + cloudBasePath);

        Map<String, File> imageMap = new HashMap<>();
        Map<String, File> labelMap = new HashMap<>();
        collectFilesRecursively(extractFolder, imageMap, labelMap);

        System.out.println("Find " + imageMap.size() + " images and " + labelMap.size() + " label.");

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            int nextSampleId = sampleDAO.getCharId(conn);

            for (String key : imageMap.keySet()) {
                File imgFile = imageMap.get(key);
                File txtFile = labelMap.get(key);

                boolean check = sampleDAO.existsCharName(conn, imgFile.getName());
                if (!check) {
                    String newSampleId = String.format("C%03d", nextSampleId++);
                    CharSample sample = new CharSample();
                    sample.setId(newSampleId);
                    sample.setName(imgFile.getName());
                    sample.setPath(uploadedUrls.get(imgFile.getName()));
                    sample.setCreatedAt(new Date());
                    sample.setAdmin(adminUpload);
                    List<PositionCharLabel> labels = parseCharFile(txtFile.getAbsolutePath());
                    sample.setpLables(labels);
                    sampleDAO.saveCharSample(conn, sample, datasetId);
                } else {
                    System.out.println("Mau da ton tai: " + imgFile.getName());
                }
            }

            CharDataset dataset = new CharDataset();
            dataset.setId(datasetId);
            dataset.setName(datasetName);
            dataset.setCloudPath(cloudBasePath);
            dataset.setUpdated(true);
            datasetDAO.updateCharDataset(conn, dataset);

            conn.commit();
            System.out.println("Upload done");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (fileService != null) {
                System.out.println("Cleaning...");
                fileService.cleanUpFile(extractFolder);
                fileService.cleanUpFile(zipFile);
            }
        }
    }

    private String getBaseName(String name) {
        int dot = name.lastIndexOf('.');
        return (dot > 0) ? name.substring(0, dot) : name;
    }
}