package org.example.demo.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import org.example.demo.model.Admin;
import org.example.demo.model.TrafficSignSample;
import org.example.demo.service.CloudService;
import org.example.demo.service.FileService;
import org.example.demo.service.SampleService;

import java.io.File;
import java.io.IOException;
import java.util.List;

@WebServlet({
        "/sign-sample",
        "/add-sample",
        "/save"
})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2,
        maxFileSize = 1024 * 1024 * 50,
        maxRequestSize = 1024 * 1024 * 100
)
public class TrafficSignSampleServlet extends HttpServlet {
    private SampleService sampleService;
    private FileService fileService;

    @Override
    public void init() throws ServletException {
        super.init();
        this.sampleService = new SampleService();
        this.fileService = new FileService();
    }

    private static final String manageJSP = "/view/manageSample.jsp";
    private static final String addJSP = "/view/addSample.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getServletPath();
        try {
            switch (action) {
                case "/sign-sample":
                    List<TrafficSignSample> samples = sampleService.getSamples();
                    request.setAttribute("samples", samples);
                    request.getRequestDispatcher(manageJSP).forward(request, response);
                    break;
                case "/add-sample":
                    request.getRequestDispatcher(addJSP).forward(request, response);
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/view/home.jsp");
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/view/home.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getServletPath();
        if (!action.equals("/save")) {
            return;
        }

        File zipFile = null;
        File extractFolder = null;
        String tempDir = System.getProperty("java.io.tmpdir");

        try {
            Part filePart = request.getPart("zipFile");
            Admin adminUpload = (Admin) request.getSession().getAttribute("admin");
            if (filePart == null || filePart.getSize() == 0) {
                request.setAttribute("error", "Vui lòng chọn một file .zip để upload.");
                request.getRequestDispatcher(addJSP).forward(request, response);
                return;
            }
            if (adminUpload == null) {
                request.setAttribute("error", "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.");
                request.getRequestDispatcher("/view/login.jsp").forward(request, response);
                return;
            }
            String datasetId = "DTS01";
            String datasetName = "Traffic Sign Dataset";

            //Luu tam
            String fileName = filePart.getSubmittedFileName();
            zipFile = new File(tempDir, fileName);
            filePart.write(zipFile.getAbsolutePath());
            System.out.println("File tạm đã được lưu tại: " + zipFile.getAbsolutePath());
            extractFolder = new File(tempDir, fileName.replace(".zip", ""));
            sampleService.processUpload(zipFile, datasetId, datasetName, adminUpload);
            response.sendRedirect(request.getContextPath() + "/sign-sample");

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Upload thất bại: " + e.getMessage());
            request.getRequestDispatcher(addJSP).forward(request, response);
        } finally {
            if (fileService != null) {
                System.out.println("Đang dọn dẹp file tạm...");
                fileService.cleanUpFile(zipFile);
                fileService.cleanUpFile(extractFolder);
            }
        }
    }
}