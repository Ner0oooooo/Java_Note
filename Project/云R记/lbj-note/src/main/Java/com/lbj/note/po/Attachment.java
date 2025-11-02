package com.lbj.note.po;

import java.util.Date;

public class Attachment {
    private Integer attachmentId; // 主键，自增
    private Integer noteId; // 外键，关联到tb_note表的noteId
    private String fileName; // 原始文件名
    private String filePath; // 文件存储路径
    private String fileType; // 文件类型（图片或PDF）
    private Long fileSize; // 文件大小
    private Date uploadTime; // 上传时间

    // getter方法
    public Integer getAttachmentId() {
        return attachmentId;
    }

    public Integer getNoteId() {
        return noteId;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public String getFileType() {
        return fileType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public Date getUploadTime() {
        return uploadTime;
    }

    // setter方法
    public void setAttachmentId(Integer attachmentId) {
        this.attachmentId = attachmentId;
    }

    public void setNoteId(Integer noteId) {
        this.noteId = noteId;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public void setUploadTime(Date uploadTime) {
        this.uploadTime = uploadTime;
    }
}