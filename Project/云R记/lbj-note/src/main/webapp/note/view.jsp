
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="col-md-9">
    <div class="data_list">
        <div class="data_list_title">
            <span class="glyphicon glyphicon-cloud-upload">
            </span>&nbsp;
            <c:if test="${empty noteInfo}">
                发布云记
            </c:if>
            <c:if test="${!empty noteInfo}">
                修改云记
            </c:if>
        </div>
        <div class="container-fluid">
            <div class="container-fluid">
                <div class="row" style="padding-top: 20px;">
                    <div class="col-md-12">
                        <%-- 判断类型列表是否为空 若为空 提示用户先添加类型 --%>
                        <c:if test="${empty typeList}">
                            <h2>暂未查询到云记类型！</h2>
                            <h4><a href="type?actionName=list">添加类型</a> </h4>
                        </c:if>
                        <c:if test="${!empty typeList}">
                            <form class="form-horizontal" method="post" action="note">
                                    <%-- 设置隐藏域：存放用户行为--%>
                                <input type="hidden" name="actionName" value="addOrUpdate">
                                    <%-- 设置隐藏域：用来存放noteId--%>
                                <input type="hidden" name="noteId" value="${noteInfo.noteId}">
                                    <%-- 设置隐藏域：用来存放用户发布云记时所在地区的经纬度 --%>
                                    <%-- 经度 --%>
                                <input type="hidden" name="lon" id="lon">
                                    <%-- 纬度 --%>
                                <input type="hidden" name="lat" id="lat">
                                <div class="form-group">
                                    <label for="typeId" class="col-sm-2 control-label">类别:</label>
                                    <div class="col-sm-8">
                                        <select id="typeId" class="form-control" name="typeId">
                                            <option value="">请选择云记类别...</option>
                                            <c:forEach var="item" items="${typeList}">
                                                <c:choose>
                                                    <c:when test="${!empty resultInfo}">
                                                        <option <c:if test="${resultInfo.result.typeId == item.typeId}">selected</c:if> value="${item.typeId}">${item.typeName}</option>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <option <c:if test="${noteInfo.typeId == item.typeId}">selected</c:if> value="${item.typeId}">${item.typeName}</option>
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:forEach>
                                        </select>
                                    </div>
                                </div>
                                <div class="form-group">
                                    <label for="title" class="col-sm-2 control-label">标题:</label>
                                    <div class="col-sm-8">
                                        <c:choose>
                                            <c:when test="${!empty resultInfo}">
                                                <input class="form-control" name="title" id="title" placeholder="云记标题" value="${resultInfo.result.title}">
                                            </c:when>
                                            <c:otherwise>
                                                <input class="form-control" name="title" id="title" placeholder="云记标题" value="${noteInfo.title}">
                                            </c:otherwise>
                                        </c:choose>

                                    </div>
                                </div>

                                <div class="form-group">
                                    <label for="title" class="col-sm-2 control-label">内容:</label>
                                    <div class="col-sm-8">
                                        <c:choose>
                                            <c:when test="${!empty resultInfo}">
                                                <%-- 准备容器，加载富文本编辑器--%>
                                                <textarea id="content" name="content">${resultInfo.result.content}</textarea>
                                            </c:when>
                                            <c:otherwise>
                                                <%-- 准备容器，加载富文本编辑器--%>
                                                <textarea id="content" name="content">${noteInfo.content}</textarea>
                                            </c:otherwise>
                                        </c:choose>

                                    </div>
                                </div>
                                <div class="form-group">
                                    <label for="title" class="col-sm-2 control-label">附件:</label>
                                    <div class="col-sm-8">
                                        <input type="file" id="fileInput" name="file" multiple accept="image/*,.pdf">
                                        <button type="button" class="btn btn-info" onclick="uploadFiles()">上传文件</button>
                                        <span id="uploadProgress" style="font-size: 12px;margin-left: 10px;"></span>
                                        <c:if test="${empty noteInfo.noteId}">
                                            <br><small class="text-warning">提示：新建笔记请先保存后再上传文件</small>
                                        </c:if>
                                    </div>
                                </div>

                                <div class="form-group">
                                    <label for="title" class="col-sm-2 control-label">已上传文件:</label>
                                    <div class="col-sm-8">
                                        <div id="uploadedFiles">
                                            <!-- 已上传文件列表将动态添加到这里 -->
                                        </div>
                                    </div>
                                </div>

                                <div class="form-group">
                                    <div class="col-sm-offset-4 col-sm-4">
                                        <input type="submit" class="btn btn-primary" onclick="return checkForm()" value="保存">
                                        &nbsp;<span id="msg" style="font-size: 12px;color: red">${resultInfo.msg}</span>
                                    </div>
                                </div>
                            </form>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script type="text/javascript">
        var ue;
        $(function () {
            // 加载富文本编辑器 UE.getEditor('容器ID')
            ue = UE.getEditor('content');
        });

        /**
         * 表单校验
         1. 获取表单元素的值
         获取下拉框选中的选项 .val()
         获取文本框的值 .val()
         获取富文本编辑器的内容 ue.getContent()
         2. 参数的非空判断
         如果为空，提示用户，并return fasle
         3. 如果参数不为空，则return true，提交表单
         * @returns {boolean}
         */
        function checkForm() {
            /* 1. 获取表单元素的值 */
            // 获取下拉框选中的选项 .val()
            var typeId = $("#typeId").val();
            // 获取文本框的值 .val()
            var title = $("#title").val();
            // 获取富文本编辑器的内容 ue.getContent()
            var content = ue.getContent();
            // 2. 参数的非空判断
            if (isEmpty(typeId)) {
                $("#msg").html("请选择云记类型！");
                return false;
            }
            if (isEmpty(title)) {
                $("#msg").html("云记标题不能为空！");
                return false;
            }
            if (isEmpty(content)) {
                $("#msg").html("云记内容不能为空！");
                return false;
            }
            // 3. 如果参数不为空，则return true，提交表单
            return true;
        }
    </script>

    <script type="text/javascript">
        // 文件上传功能
        function uploadFiles() {
            var files = $('#fileInput')[0].files;
            if (files.length === 0) {
                alert('请选择要上传的文件');
                return;
            }

            // 检查笔记ID是否存在
            var noteId = '${noteInfo.noteId}';
            if (!noteId || noteId === '' || noteId === 'null') {
                alert('请先保存笔记后再上传文件');
                return;
            }

            var formData = new FormData();
            formData.append('noteId', noteId);
            for (var i = 0; i < files.length; i++) {
                formData.append('file', files[i]);
            }

            $('#uploadProgress').html('正在上传...');

            $.ajax({
                url: '${pageContext.request.contextPath}/file/upload',
                type: 'POST',
                data: formData,
                processData: false,
                contentType: false,
                success: function(response) {
                    if (response.success) {
                        $('#uploadProgress').html('上传成功');
                        addFileToList(response);
                        // 清空文件选择框
                        $('#fileInput').val('');
                    } else {
                        $('#uploadProgress').html('上传失败: ' + response.message);
                    }
                },
                error: function() {
                    $('#uploadProgress').html('上传失败');
                }
            });
        }

        // 将上传的文件添加到列表
        function addFileToList(fileData) {
            var fileList = $('#uploadedFiles');
            var fileItem = $('<div class="file-item" style="margin-bottom: 5px;"></div>');
            
            if (fileData.fileType === 'image') {
                // 图片文件显示预览
                var imgPreview = $('<img src="${pageContext.request.contextPath}/' + fileData.filePath + '" style="width: 100px; height: 100px; margin-right: 10px; cursor: pointer;" onclick="previewImage(this)">');
                fileItem.append(imgPreview);
            } else {
                // PDF文件显示图标
                var pdfIcon = $('<span class="glyphicon glyphicon-file" style="font-size: 24px; color: #ff0000; margin-right: 10px;"></span>');
                fileItem.append(pdfIcon);
            }

            var fileName = $('<span>' + fileData.fileName + '</span>');
            var deleteBtn = $('<button type="button" class="btn btn-danger btn-xs" style="margin-left: 10px;" onclick="deleteFile(' + fileData.attachmentId + ', this)">删除</button>');
            var fileIdInput = $('<input type="hidden" name="attachmentIds" value="' + fileData.attachmentId + '">');

            fileItem.append(fileName);
            fileItem.append(deleteBtn);
            fileItem.append(fileIdInput);
            fileList.append(fileItem);
        }

        // 删除文件
        function deleteFile(attachmentId, btn) {
            if (confirm('确定要删除该文件吗？')) {
                $.ajax({
                    url: '${pageContext.request.contextPath}/file/delete',
                    type: 'POST',
                    data: {attachmentId: attachmentId},
                    success: function(response) {
                        if (response.success) {
                            $(btn).parent().remove();
                        } else {
                            alert('删除失败: ' + response.message);
                        }
                    },
                    error: function() {
                        alert('删除失败');
                    }
                });
            }
        }

        // 图片预览
        function previewImage(img) {
            var previewModal = $('#imagePreviewModal');
            var previewImg = $('#previewImage');
            previewImg.attr('src', img.src);
            previewModal.modal('show');
        }

        // 页面加载时加载已上传的文件
        $(document).ready(function() {
            var noteId = '${noteInfo.noteId}';
            if (noteId) {
                $.ajax({
                    url: '${pageContext.request.contextPath}/file/list',
                    type: 'GET',
                    data: {noteId: noteId},
                    success: function(response) {
                        if (response.success) {
                            $.each(response.attachments, function(index, attachment) {
                                addFileToList(attachment);
                            });
                        }
                    }
                });
            }
        });
    </script>

    <!-- 图片预览模态框 -->
    <div class="modal fade" id="imagePreviewModal" tabindex="-1" role="dialog" aria-labelledby="imagePreviewModalLabel">
        <div class="modal-dialog modal-lg" role="document">
            <div class="modal-content">
                <div class="modal-header">
                    <button type="button" class="close" data-dismiss="modal" aria-label="Close"><span aria-hidden="true">&times;</span></button>
                    <h4 class="modal-title" id="imagePreviewModalLabel">图片预览</h4>
                </div>
                <div class="modal-body" style="text-align: center;">
                    <img id="previewImage" style="max-width: 100%; max-height: 80vh;">
                </div>
            </div>
        </div>
    </div>

    <%-- 引用百度地图API文件，需要申请百度地图对应ak密钥--%>
    <script type="text/javascript" src="http://api.map.baidu.com/api?v=2.0&ak=yrxymYTyuefnxNtXbZcMU8phABXtu6TG"></script>
    <script type="text/javascript">
        /* 百度地图获取当前位置经纬度 */
        var geolocation = new BMap.Geolocation();
        geolocation.getCurrentPosition(function (r) {
            // 判断是否获取到
            if (this.getStatus() == BMAP_STATUS_SUCCESS) {
                console.log("您的位置:" + r.point.lng + "," + r.point.lat);
                // 将获取到坐标设置给隐藏域
                $("#lon").val(r.point.lng);
                $("#lat").val(r.point.lat);

            } else {
                console.log("failed:" + thi.getStatus());
            }
        });
    </script>


