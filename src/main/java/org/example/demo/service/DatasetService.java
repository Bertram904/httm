package org.example.demo.service;

import org.example.demo.dao.*;
import org.example.demo.model.*;

import java.io.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

public class DatasetService {

    private final TrafficSignDatasetDAO datasetDAO;
    private final TrafficSignSampleDAO sampleDAO;
    private final DetectionResultDAO detectionResultDAO;
    private final TrafficSignLabelDAO labelDAO;
    private final TrafficSignClassificationDAO classificationDAO;

    private final FileService fileService;
    private final StorageService storageService;
    private final ImageProcessor imageProcessor;

    public DatasetService() {
        this.datasetDAO = new TrafficSignDatasetDAO();
        this.sampleDAO = new TrafficSignSampleDAO();
        this.detectionResultDAO = new DetectionResultDAO();
        this.labelDAO = new TrafficSignLabelDAO();
        this.classificationDAO = new TrafficSignClassificationDAO();

        this.fileService = new FileService();
        this.storageService = new StorageService();
        this.imageProcessor = new ImageProcessor();
    }

    public List<TrafficSignDataset> getAllDatasets() throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return datasetDAO.getAll(conn);
        }
    }

    public List<TrafficSignLabel> getAllLabels() throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return labelDAO.getAll(conn);
        }
    }

    public TrafficSignDataset getDatasetById(String id) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return datasetDAO.getById(conn, id);
        }
    }

    public List<TrafficSignClassification> getUnlabeledSamples(String sourceDatasetId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return classificationDAO.getByLabelStatus(conn, sourceDatasetId, false);
        }
    }

    public List<TrafficSignClassification> getLabeledSamples(String sourceDatasetId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return classificationDAO.getByLabelStatus(conn, sourceDatasetId, true);
        }
    }

    public TrafficSignLabel getLabelById(String labelId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return labelDAO.getById(conn, labelId);
        }
    }

    /**
     * Giai đoạn 1: Upload ZIP, giải nén, và lưu thông tin Detection.
     * (GIỮ NGUYÊN NHƯ CODE GỐC CỦA BẠN)
     */
    public String processDetectionUpload(File zipFile, String datasetName) throws Exception {
        File extractFolder = null;
        String tempDir = System.getProperty("java.io.tmpdir") + File.separator + "unzip_" + System.nanoTime();
        String datasetId;
        Connection conn = null;

        try {
            // Giải nén và thu thập file
            extractFolder = fileService.unzipFile(zipFile, tempDir);
            Map<String, File> imageMap = new HashMap<>();
            Map<String, File> labelMap = new HashMap<>();
            fileService.collectFilesRecursively(extractFolder, imageMap, labelMap);

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Tạo Dataset mới tblTrafficSignDataset
            int nextDatasetIdInt = datasetDAO.getNextIdNumber(conn, "DTS");
            datasetId = "DTS" + String.format("%03d", nextDatasetIdInt);
            TrafficSignDataset dataset = new TrafficSignDataset();
            dataset.setId(datasetId);
            dataset.setName(datasetName);
            dataset.setCreatedAt(new Date());
            datasetDAO.save(conn, dataset);

            int nextSampleIdInt = sampleDAO.getNextIdNumber(conn, "SMP");
            int nextDetectionIdInt = detectionResultDAO.getNextIdNumber(conn, "DET");
            String subfolder = "detection" + File.separator + datasetId;

            for (String key : imageMap.keySet()) {
                File imgFile = imageMap.get(key);
                File txtFile = labelMap.get(key);

                if (txtFile == null) {
                    System.out.println("Warning: Bỏ qua " + imgFile.getName() + " (không tìm thấy file .txt)");
                    continue;
                }

                //Lưu ảnh gốc vào thư mục /uploads
                String relativePath;
                try (InputStream is = new FileInputStream(imgFile)) {
                    relativePath = storageService.saveFile(is, subfolder, imgFile.getName());
                }

                String sampleId = "SMP" + String.format("%05d", nextSampleIdInt++);
                TrafficSignSample sample = new TrafficSignSample();
                sample.setId(sampleId);
                sample.setName(imgFile.getName());
                sample.setPath(relativePath);
                sample.setCreatedAt(new Date());
                sample.setTblTrafficSignDatasetId(datasetId);
                sampleDAO.save(conn, sample);
                List<DetectionResult> results = parseYoloLabelFile(txtFile, sampleId);
                for (DetectionResult res : results) {
                    String resultId = "DET" + String.format("%06d", nextDetectionIdInt++);
                    res.setId(resultId);
                    detectionResultDAO.save(conn, res);
                }
            }

            conn.commit();
            return datasetId;

        } catch (Exception e) {
            if (conn != null) conn.rollback();
            e.printStackTrace();
            throw new Exception("Lỗi Giai đoạn 1: " + e.getMessage());
        } finally {
            if (conn != null) conn.close();
            fileService.cleanUpFile(extractFolder);
        }
    }

    /**
     * Giai đoạn 2: Cắt ảnh từ Detection và tạo mẫu Classification.
     * (ĐÃ SỬA LỖI TẠO TRÙNG LẶP)
     */
    public void generateClassificationDataset(String sourceDatasetId) throws Exception {
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            //Lấy tất cả Sample (ảnh gốg) từ Dataset Detection
            List<TrafficSignSample> detectionSamples = sampleDAO.getByDatasetId(conn, sourceDatasetId);
            if (detectionSamples.isEmpty()) {
                throw new Exception("Không tìm thấy ảnh gốc nào trong dataset " + sourceDatasetId);
            }

            int nextClsIdInt = classificationDAO.getNextIdNumber(conn, "CLS");

            //Duyệt qua từng ảnh gốc
            for (TrafficSignSample sample : detectionSamples) {
                File originalImageFile = storageService.getFile(sample.getPath());
                if (originalImageFile == null || !originalImageFile.exists()) {
                    System.err.println("Bỏ qua: Không tìm thấy file " + sample.getPath());
                    continue;
                }
                List<DetectionResult> results = detectionResultDAO.getBySampleId(conn, sample.getId());

                for (DetectionResult res : results) {

                    TrafficSignClassification existingCls = classificationDAO.getByDetectionId(conn, res.getId());
                    if (existingCls != null) {
                        System.out.println("Bỏ qua: Ảnh cắt cho Detection ID " + res.getId() + " đã tồn tại.");
                        continue; // Đã tồn tại, bỏ qua
                    }
                    // =============================================================

                    File croppedImageFile = null;
                    try {
                        croppedImageFile = imageProcessor.cropImage(originalImageFile, res);

                        // Lưu ảnh crop vào thư mục /uploads
                        String cropName = fileService.getBaseName(sample.getName()) + "_crop_" + res.getId() + ".jpg";
                        String subfolder = "classification" + File.separator + sourceDatasetId;
                        String croppedImagePath;
                        try (InputStream is = new FileInputStream(croppedImageFile)) {
                            croppedImagePath = storageService.saveFile(is, subfolder, cropName);
                        }

                        //Lưu vào tblTrafficSignClassification
                        String clsId = "CLS" + String.format("%06d", nextClsIdInt++);
                        TrafficSignClassification cls = new TrafficSignClassification();
                        cls.setId(clsId);
                        cls.setName(cropName);
                        cls.setPath(croppedImagePath);
                        cls.setCreatedAt(new Date());
                        cls.setTblTrafficSignLabelId(null);
                        cls.setDetectionId(res.getId());
                        cls.setSourceSampleId(sample.getId());

                        classificationDAO.save(conn, cls);

                    } catch (Exception e) {
                        System.err.println("Lỗi khi crop ảnh " + sample.getName() + ": " + e.getMessage());
                    } finally {
                        if (croppedImageFile != null) croppedImageFile.delete(); // Xóa file crop tạm
                    }
                }
            }

            conn.commit();

        } catch (Exception e) {
            if (conn != null) conn.rollback();
            e.printStackTrace();
            throw new Exception("Lỗi Giai đoạn 2 (Crop): " + e.getMessage());
        } finally {
            if (conn != null) conn.close();
        }
    }


    public void labelClassificationSample(String classificationId, String labelId) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            classificationDAO.updateLabel(conn, classificationId, labelId);
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                throw new Exception("Lỗi CSDL khi gán nhãn.");
            }
            throw new Exception("Lỗi CSDL: " + e.getMessage());
        }
    }

    public void addLabel(String labelId, String labelName, String labelCode, String description) throws Exception {
        if (labelId == null || labelId.trim().isEmpty() || labelName == null || labelName.trim().isEmpty()) {
            throw new Exception("ID và Tên nhãn không được để trống.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (labelDAO.getById(conn, labelId) != null) {
                throw new Exception("ID nhãn '" + labelId + "' đã tồn tại.");
            }

            TrafficSignLabel label = new TrafficSignLabel();
            label.setId(labelId.trim().toUpperCase());
            label.setName(labelName.trim());
            label.setDescription(description);

            labelDAO.save(conn, label);
        } catch (SQLException e) {
            throw new Exception("Lỗi CSDL khi thêm nhãn: " + e.getMessage());
        }
    }

    private List<DetectionResult> parseYoloLabelFile(File txtFile, String sampleId) throws IOException {
        List<DetectionResult> results = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(txtFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.trim().split("\\s+");
                if (p.length != 5) continue;

                DetectionResult res = new DetectionResult();
                res.setTblTrafficSignSampleId(sampleId);

                res.setLabelName("traffic_sign");

                res.setxCenter(Float.parseFloat(p[1]));
                res.setyCenter(Float.parseFloat(p[2]));
                res.setWidth(Float.parseFloat(p[3]));
                res.setHeight(Float.parseFloat(p[4]));
                results.add(res);
            }
        }
        return results;
    }
}