package org.example.demo.servlet;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.example.demo.service.StorageService;

import java.io.File;

@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext sc = sce.getServletContext();
        String webappPath = sc.getRealPath("");
        // Thư mục gốc .../demo_war_exploded
        File warRoot = new File(webappPath);

        // Đây là nơi chứa thư mục 'uploads' và 'pom.xml'
        File projectRoot = warRoot.getParentFile().getParentFile();
        File uploadDir = new File(projectRoot, "uploads");

        // khởi tạo biến static ở đây
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
            System.out.println("INFO: Đã tạo thư mục uploads mới tại: " + uploadDir.getAbsolutePath());
        }

        // Set giá trị
        StorageService.ROOT_UPLOAD_PATH = uploadDir.getAbsolutePath();

        // Kiểm tra
        if (StorageService.ROOT_UPLOAD_PATH == null || StorageService.ROOT_UPLOAD_PATH.isEmpty()) {
            System.err.println("FATAL ERROR: ROOT_UPLOAD_PATH vẫn là NULL hoặc RỖNG sau khi khởi tạo.");
        } else {
            System.out.println("SUCCESS: KHỞI TẠO ĐƯỜNG DẪN UPLOAD THÀNH CÔNG.");
            System.out.println("Đường dẫn: " + uploadDir.getAbsolutePath());
        }
    }
}