package com.lbj.note.web;

import com.alibaba.fastjson.JSON;
import com.lbj.note.po.Attachment;
import com.lbj.note.service.AttachmentService;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@WebServlet(name = "FileUploadServlet", urlPatterns = "/file/upload")
public class FileUploadServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String UPLOAD_DIRECTORY = "WEB-INF/uploads";
    private static final int MEMORY_THRESHOLD   = 1024 * 1024 * 3;  // 3MB
    private static final int MAX_FILE_SIZE      = 1024 * 1024 * 10; // 10MB
    private static final int MAX_REQUEST_SIZE   = 1024 * 1024 * 20; // 20MB

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=utf-8");
        PrintWriter out = response.getWriter();
        Map<String, Object> result = new HashMap<>();

        // 检查是否为multipart/form-data类型的请求
        if (!ServletFileUpload.isMultipartContent(request)) {
            result.put("success", false);
            result.put("message", "表单必须包含enctype=multipart/form-data");
            out.write(JSON.toJSONString(result));
            out.close();
            return;
        }

        // 配置上传参数
        DiskFileItemFactory factory = new DiskFileItemFactory();
        // 设置内存临界值 - 超过后将产生临时文件并存储于临时目录中
        factory.setSizeThreshold(MEMORY_THRESHOLD);
        // 设置临时存储目录
        factory.setRepository(new File(System.getProperty("java.io.tmpdir")));

        ServletFileUpload upload = new ServletFileUpload(factory);
        // 设置最大文件上传值
        upload.setFileSizeMax(MAX_FILE_SIZE);
        // 设置最大请求值 (包含文件和表单数据)
        upload.setSizeMax(MAX_REQUEST_SIZE);
        // 中文处理
        upload.setHeaderEncoding("UTF-8");

        // 构造临时路径来存储上传的文件
        // 这个路径相对当前应用的目录
        String uploadPath = getServletContext().getRealPath("/") + UPLOAD_DIRECTORY;

        // 如果目录不存在则创建
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        try {
            // 解析请求的内容提取文件数据
            List<FileItem> formItems = upload.parseRequest(request);

            if (formItems != null && formItems.size() > 0) {
                // 迭代表单数据
                for (FileItem item : formItems) {
                    // 处理不在表单中的字段
                    if (!item.isFormField()) {
                        String fileName = new File(item.getName()).getName();
                        String fileType = item.getContentType();
                        long fileSize = item.getSize();

                        // 验证文件类型
                        if (!isValidFileType(fileType)) {
                            result.put("success", false);
                            result.put("message", "只允许上传图片和PDF文件");
                            out.write(JSON.toJSONString(result));
                            out.close();
                            return;
                        }

                        // 生成唯一的文件名
                        String uniqueFileName = UUID.randomUUID().toString() + "_" + fileName;
                        String filePath = uploadPath + File.separator + uniqueFileName;
                        File storeFile = new File(filePath);

                        // 在控制台输出文件的上传路径
                        System.out.println("文件上传路径: " + filePath);

                        // 保存文件到硬盘
                        item.write(storeFile);

                        // 获取笔记ID
                        String noteIdStr = request.getParameter("noteId");
                        Integer noteId = null;
                        
                        // 如果noteId为空，则作为临时文件上传
                        if (noteIdStr != null && !noteIdStr.isEmpty() && !noteIdStr.equals("null")) {
                            try {
                                noteId = Integer.parseInt(noteIdStr);
                            } catch (NumberFormatException e) {
                                result.put("success", false);
                                result.put("message", "笔记ID格式错误");
                                out.write(JSON.toJSONString(result));
                                out.close();
                                return;
                            }
                        }

                        // 如果有noteId，保存附件信息到数据库；否则只上传文件
                        if (noteId != null) {
                            // 保存附件信息到数据库
                            Attachment attachment = new Attachment();
                            attachment.setNoteId(noteId);
                            attachment.setFileName(fileName);
                            attachment.setFilePath(UPLOAD_DIRECTORY + File.separator + uniqueFileName);
                            attachment.setFileType(fileType.startsWith("image/") ? "image" : "pdf");
                            attachment.setFileSize(fileSize);

                            AttachmentService attachmentService = new AttachmentService();
                            int row = attachmentService.addAttachment(attachment);

                            if (row > 0) {
                                result.put("success", true);
                                result.put("message", "文件上传成功");
                                result.put("attachmentId", attachment.getAttachmentId());
                                result.put("fileName", fileName);
                                result.put("filePath", attachment.getFilePath());
                                result.put("fileType", attachment.getFileType());
                                result.put("fileSize", fileSize);
                            } else {
                                result.put("success", false);
                                result.put("message", "文件上传失败，保存到数据库失败");
                            }
                        } else {
                            // 临时文件上传，不保存到数据库
                            result.put("success", true);
                            result.put("message", "文件临时上传成功，请保存笔记后文件才会正式关联");
                            result.put("fileName", fileName);
                            result.put("filePath", UPLOAD_DIRECTORY + File.separator + uniqueFileName);
                            result.put("fileType", fileType.startsWith("image/") ? "image" : "pdf");
                            result.put("fileSize", fileSize);
                            result.put("isTemporary", true);
                        }

                        out.write(JSON.toJSONString(result));
                        out.close();
                        return;
                    }
                }
            }
        } catch (Exception ex) {
            result.put("success", false);
            result.put("message", "文件上传失败: " + ex.getMessage());
            out.write(JSON.toJSONString(result));
            out.close();
            ex.printStackTrace();
        }
    }

    /**
     * 验证文件类型是否为图片或PDF
     * @param fileType
     * @return
     */
    private boolean isValidFileType(String fileType) {
        if (fileType == null) {
            return false;
        }
        // 图片类型
        if (fileType.startsWith("image/")) {
            return true;
        }
        // PDF类型
        if ("application/pdf".equals(fileType)) {
            return true;
        }
        return false;
    }
}