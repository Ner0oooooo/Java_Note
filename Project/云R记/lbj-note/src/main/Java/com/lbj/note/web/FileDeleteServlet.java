package com.lbj.note.web;

import com.alibaba.fastjson.JSONObject;
import com.lbj.note.po.Attachment;
import com.lbj.note.service.AttachmentService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(name = "FileDeleteServlet", urlPatterns = "/file/delete")
public class FileDeleteServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=utf-8");
        PrintWriter out = response.getWriter();
        JSONObject result = new JSONObject();

        // 获取附件ID
        String attachmentIdStr = request.getParameter("attachmentId");
        if (attachmentIdStr == null || attachmentIdStr.isEmpty()) {
            result.put("success", false);
            result.put("message", "附件ID不能为空");
            out.write(result.toJSONString());
            out.close();
            return;
        }

        try {
            int attachmentId = Integer.parseInt(attachmentIdStr);
            AttachmentService attachmentService = new AttachmentService();
            Attachment attachment = attachmentService.findAttachmentById(attachmentId);

            if (attachment == null) {
                result.put("success", false);
                result.put("message", "附件不存在");
                out.write(result.toJSONString());
                out.close();
                return;
            }

            // 删除文件系统中的文件
            String filePath = getServletContext().getRealPath("/") + attachment.getFilePath();
            File file = new File(filePath);
            if (file.exists()) {
                file.delete();
            }

            // 从数据库中删除附件记录
            int row = attachmentService.deleteAttachmentById(attachmentId);
            if (row > 0) {
                result.put("success", true);
                result.put("message", "文件删除成功");
            } else {
                result.put("success", false);
                result.put("message", "文件删除失败");
            }

            out.write(result.toJSONString());
            out.close();
        } catch (NumberFormatException e) {
            result.put("success", false);
            result.put("message", "无效的附件ID");
            out.write(result.toJSONString());
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "文件删除失败: " + e.getMessage());
            out.write(result.toJSONString());
            out.close();
        }
    }
}