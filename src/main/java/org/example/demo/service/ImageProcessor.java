
package org.example.demo.service;

import org.example.demo.model.PositionSignLabel;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageProcessor {
    public static File cropImage(File originalImageFile, PositionSignLabel label, String outputBaseName, int cropIndex) throws IOException {
        BufferedImage originalImage = ImageIO.read(originalImageFile);
        int imgWidth = originalImage.getWidth();
        int imgHeight = originalImage.getHeight();

        float xC = label.getxCenter();
        float yC = label.getyCenter();
        float w = label.getWidth();
        float h = label.getHeight();

        // Tính toán pixel
        int cropWidth = (int) (w * imgWidth);
        int cropHeight = (int) (h * imgHeight);
        int cropX = (int) ((xC * imgWidth) - (cropWidth / 2.0));
        int cropY = (int) ((yC * imgHeight) - (cropHeight / 2.0));

        // 2. Đảm bảo tọa độ cắt không vượt ra ngoài ảnh gốc
        cropX = Math.max(0, cropX);
        cropY = Math.max(0, cropY);
        if (cropX + cropWidth > imgWidth) {
            cropWidth = imgWidth - cropX;
        }
        if (cropY + cropHeight > imgHeight) {
            cropHeight = imgHeight - cropY;
        }

        BufferedImage croppedImage = originalImage.getSubimage(cropX, cropY, cropWidth, cropHeight);

        String outputFileName = outputBaseName + "_crop" + cropIndex + ".jpg";
        File outputFile = new File(System.getProperty("java.io.tmpdir"), outputFileName);

        ImageIO.write(croppedImage, "jpg", outputFile);

        return outputFile;
    }
}