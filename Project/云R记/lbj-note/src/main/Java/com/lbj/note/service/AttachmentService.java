package com.lbj.note.service;

import com.lbj.note.dao.AttachmentDao;
import com.lbj.note.po.Attachment;
import com.lbj.note.util.StringUtil;

import java.util.List;

public class AttachmentService {
    private AttachmentDao attachmentDao = new AttachmentDao();

    /**
     * 添加附件
     * @param attachment
     * @return
     */
    public int addAttachment(Attachment attachment) {
        // 验证参数
        if (attachment == null || attachment.getNoteId() == null || StringUtil.isBlank(attachment.getFileName()) || StringUtil.isBlank(attachment.getFilePath()) || StringUtil.isBlank(attachment.getFileType()) || attachment.getFileSize() == null) {
            return 0;
        }

        // 调用Dao层的添加方法
        int row = attachmentDao.addAttachment(attachment);
        return row;
    }

    /**
     * 根据笔记ID查询附件列表
     * @param noteId
     * @return
     */
    public List<Attachment> findAttachmentsByNoteId(Integer noteId) {
        // 验证参数
        if (noteId == null) {
            return null;
        }

        // 调用Dao层的查询方法
        List<Attachment> attachments = attachmentDao.findAttachmentsByNoteId(noteId);
        return attachments;
    }

    /**
     * 根据附件ID查询附件
     * @param attachmentId
     * @return
     */
    public Attachment findAttachmentById(Integer attachmentId) {
        // 验证参数
        if (attachmentId == null) {
            return null;
        }

        // 调用Dao层的查询方法
        Attachment attachment = attachmentDao.findAttachmentById(attachmentId);
        return attachment;
    }

    /**
     * 根据附件ID删除附件
     * @param attachmentId
     * @return
     */
    public int deleteAttachmentById(Integer attachmentId) {
        // 验证参数
        if (attachmentId == null) {
            return 0;
        }

        // 调用Dao层的删除方法
        int row = attachmentDao.deleteAttachmentById(attachmentId);
        return row;
    }

    /**
     * 根据笔记ID删除所有附件
     * @param noteId
     * @return
     */
    public int deleteAttachmentsByNoteId(Integer noteId) {
        // 验证参数
        if (noteId == null) {
            return 0;
        }

        // 调用Dao层的删除方法
        int row = attachmentDao.deleteAttachmentsByNoteId(noteId);
        return row;
    }
}