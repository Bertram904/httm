package org.example.demo.service;

import org.example.demo.model.DetectionResult;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageProcessor {

    /**
     * Crop ảnh gốc (originalImageFile) dựa trên tọa độ Bounding Box (yoloLabel).
     * Trả về một file TẠM (temp file) chứa ảnh đã crop.
     */
    public File cropImage(File originalImageFile, DetectionResult yoloLabel) throws IOException {
        BufferedImage originalImage = ImageIO.read(originalImageFile);
        int imgWidth = originalImage.getWidth();
        int imgHeight = originalImage.getHeight();

        // Chuyển đổi tọa độ YOLO (tương đối, 0.0-1.0) sang tọa độ pixel (tuyệt đối)
        float x_center_abs = yoloLabel.getxCenter() * imgWidth;
        float y_center_abs = yoloLabel.getyCenter() * imgHeight;
        float width_abs = yoloLabel.getWidth() * imgWidth;
        float height_abs = yoloLabel.getHeight() * imgHeight;

        // Tính tọa độ góc trên bên trái (xmin, ymin)
        int x_min = (int) (x_center_abs - (width_abs / 2));
        int y_min = (int) (y_center_abs - (height_abs / 2));
        int crop_width = (int) width_abs;
        int crop_height = (int) height_abs;

        // Đảm bảo tọa độ crop nằm trong giới hạn của ảnh
        x_min = Math.max(0, x_min);
        y_min = Math.max(0, y_min);
        // Đảm bảo width/height không vượt quá lề
        crop_width = Math.min(imgWidth - x_min, crop_width);
        crop_height = Math.min(imgHeight - y_min, crop_height);

        if (crop_width <= 0 || crop_height <= 0) {
            throw new IOException("Kích thước crop không hợp lệ (Width/Height <= 0).");
        }

        // Thực hiện crop
        BufferedImage croppedImage = originalImage.getSubimage(x_min, y_min, crop_width, crop_height);

        // Lưu ảnh đã crop vào một file tạm
        File tempCroppedFile = File.createTempFile("crop_", ".jpg");
        ImageIO.write(croppedImage, "jpg", tempCroppedFile);

        return tempCroppedFile;
    }
}