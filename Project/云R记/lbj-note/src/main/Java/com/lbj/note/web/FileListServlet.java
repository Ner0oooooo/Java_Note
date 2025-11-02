package com.lbj.note.web;

import com.alibaba.fastjson.JSONObject;
import com.lbj.note.po.Attachment;
import com.lbj.note.service.AttachmentService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet(name = "FileListServlet", urlPatterns = "/file/list")
public class FileListServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=utf-8");
        PrintWriter out = response.getWriter();
        JSONObject result = new JSONObject();

        // 获取笔记ID
        String noteIdStr = request.getParameter("noteId");
        if (noteIdStr == null || noteIdStr.isEmpty()) {
            result.put("success", false);
            result.put("message", "笔记ID不能为空");
            out.write(result.toJSONString());
            out.close();
            return;
        }

        try {
            int noteId = Integer.parseInt(noteIdStr);
            AttachmentService attachmentService = new AttachmentService();
            List<Attachment> attachments = attachmentService.findAttachmentsByNoteId(noteId);

            result.put("success", true);
            result.put("attachments", attachments);

            out.write(result.toJSONString());
            out.close();
        } catch (NumberFormatException e) {
            result.put("success", false);
            result.put("message", "无效的笔记ID");
            out.write(result.toJSONString());
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取附件列表失败: " + e.getMessage());
            out.write(result.toJSONString());
            out.close();
        }
    }
}