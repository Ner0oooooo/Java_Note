package com.lbj.note.web;

import com.lbj.note.po.Attachment;
import com.lbj.note.service.AttachmentService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;

@WebServlet(name = "FileDownloadServlet", urlPatterns = "/file/download")
public class FileDownloadServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 获取附件ID
        String attachmentIdStr = request.getParameter("attachmentId");
        if (attachmentIdStr == null || attachmentIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "附件ID不能为空");
            return;
        }

        try {
            int attachmentId = Integer.parseInt(attachmentIdStr);
            AttachmentService attachmentService = new AttachmentService();
            Attachment attachment = attachmentService.findAttachmentById(attachmentId);

            if (attachment == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "附件不存在");
                return;
            }

            // 获取文件路径
            String filePath = getServletContext().getRealPath("/") + attachment.getFilePath();
            File file = new File(filePath);

            if (!file.exists()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
                return;
            }

            // 设置响应头
            response.setContentType(getServletContext().getMimeType(file.getName()));
            response.setContentLengthLong(file.length());
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(attachment.getFileName(), "UTF-8"));

            // 读取文件并写入响应流
            try (InputStream inputStream = new FileInputStream(file);
                 OutputStream outputStream = response.getOutputStream()) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush();
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "无效的附件ID");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "文件下载失败");
        }
    }
}