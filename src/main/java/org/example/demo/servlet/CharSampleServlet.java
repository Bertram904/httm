package org.example.demo.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import org.example.demo.model.Admin;
import org.example.demo.model.CharSample;
import org.example.demo.model.TrafficSignSample;
import org.example.demo.service.CloudService;
import org.example.demo.service.FileService;
import org.example.demo.service.SampleService;

import java.io.File;
import java.io.IOException;
import java.util.List;

@WebServlet({
        "/char-sample",
        "/add-char-samples",
        "/save-char"
})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2,
        maxFileSize = 1024 * 1024 * 50,
        maxRequestSize = 1024 * 1024 * 100
)
public class CharSampleServlet extends HttpServlet {
    private SampleService sampleService;

    @Override
    public void init() throws ServletException {
        super.init();
        this.sampleService = new SampleService();
    }

    private static final String manageJSP = "/view/manageChar.jsp";
    private static final String addJSP = "/view/addChar.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getServletPath();
        try {
            switch (action) {
                case "/char-sample":
                    List<CharSample> samples = sampleService.getCharSamples();
                    request.setAttribute("samples", samples);
                    request.getRequestDispatcher(manageJSP).forward(request, response);
                    break;
                case "/add-char-samples":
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
        if (!action.equals("/save-char")) {
            return;
        }

        File zipFile = null;
        File extractFolder = null;
        String tempDir = System.getProperty("java.io.tmpdir");

        try {
            Part filePart = request.getPart("zipFile");
            Admin adminUpload = (Admin) request.getSession().getAttribute("admin");
            if (filePart == null || filePart.getSize() == 0) {
                request.setAttribute("error", "select zip file");
                request.getRequestDispatcher(addJSP).forward(request, response);
                return;
            }

            //Luu tam
            String fileName = filePart.getSubmittedFileName();
            zipFile = new File(tempDir, fileName);
            filePart.write(zipFile.getAbsolutePath());
            System.out.println("temp save at: " + zipFile.getAbsolutePath());
            extractFolder = new File(tempDir, fileName.replace(".zip", ""));
            sampleService.processCharUpload(zipFile, adminUpload);
            response.sendRedirect(request.getContextPath() + "/char-sample");

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Upload failed: " + e.getMessage());
            request.getRequestDispatcher(addJSP).forward(request, response);
        }
    }
}