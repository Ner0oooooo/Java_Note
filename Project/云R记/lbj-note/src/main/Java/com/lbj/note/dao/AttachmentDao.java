package com.lbj.note.dao;

import com.lbj.note.po.Attachment;
import com.lbj.note.po.Note;

import java.util.ArrayList;
import java.util.List;

public class AttachmentDao {
    /**
     * 添加附件
     * @param attachment
     * @return
     */
    public int addAttachment(Attachment attachment) {
        // 定义SQL语句
        String sql = "insert into tb_note_attachment (noteId, fileName, filePath, fileType, fileSize, uploadTime) values (?, ?, ?, ?, ?, now())";

        // 设置参数
        List<Object> params = new ArrayList<>();
        params.add(attachment.getNoteId());
        params.add(attachment.getFileName());
        params.add(attachment.getFilePath());
        params.add(attachment.getFileType());
        params.add(attachment.getFileSize());

        // 调用BaseDao的更新方法
        int row = BaseDao.executeUpdate(sql, params);
        return row;
    }

    /**
     * 根据笔记ID查询附件列表
     * @param noteId
     * @return
     */
    public List<Attachment> findAttachmentsByNoteId(Integer noteId) {
        // 定义SQL语句
        String sql = "select attachmentId, noteId, fileName, filePath, fileType, fileSize, uploadTime from tb_note_attachment where noteId = ?";

        // 设置参数
        List<Object> params = new ArrayList<>();
        params.add(noteId);

        // 调用BaseDao的查询方法
        List<Attachment> attachments = BaseDao.queryRows(sql, params, Attachment.class);
        return attachments;
    }

    /**
     * 根据附件ID查询附件
     * @param attachmentId
     * @return
     */
    public Attachment findAttachmentById(Integer attachmentId) {
        // 定义SQL语句
        String sql = "select attachmentId, noteId, fileName, filePath, fileType, fileSize, uploadTime from tb_note_attachment where attachmentId = ?";

        // 设置参数
        List<Object> params = new ArrayList<>();
        params.add(attachmentId);

        // 调用BaseDao的查询方法
        Attachment attachment = (Attachment) BaseDao.queryRow(sql, params, Attachment.class);
        return attachment;
    }

    /**
     * 根据附件ID删除附件
     * @param attachmentId
     * @return
     */
    public int deleteAttachmentById(Integer attachmentId) {
        // 定义SQL语句
        String sql = "delete from tb_note_attachment where attachmentId = ?";

        // 设置参数
        List<Object> params = new ArrayList<>();
        params.add(attachmentId);

        // 调用BaseDao的更新方法
        int row = BaseDao.executeUpdate(sql, params);
        return row;
    }

    /**
     * 根据笔记ID删除所有附件
     * @param noteId
     * @return
     */
    public int deleteAttachmentsByNoteId(Integer noteId) {
        // 定义SQL语句
        String sql = "delete from tb_note_attachment where noteId = ?";

        // 设置参数
        List<Object> params = new ArrayList<>();
        params.add(noteId);

        // 调用BaseDao的更新方法
        int row = BaseDao.executeUpdate(sql, params);
        return row;
    }
}