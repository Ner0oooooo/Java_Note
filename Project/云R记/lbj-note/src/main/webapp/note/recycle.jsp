<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="col-md-9">
    <div class="data_list">
        <div class="data_list_title">
            <span class="glyphicon glyphicon-trash"></span>&nbsp;
            回收站
        </div>
        <%-- 判断回收站列表是否存在 --%>
        <c:if test="${empty page}">
            <h2>回收站为空！</h2>
        </c:if>
        <c:if test="${!empty page}">
            <%-- 遍历获取回收站列表 --%>
            <div class="note_datas">
                <ul>
                    <c:forEach items="${page.dataList}" var="item">
                        <li>
                            『<fmt:formatDate value="${item.pubTime}" pattern="yyyy-MM-dd"/> 』
                            <a href="note?actionName=detail&noteId=${item.noteId}">${item.title}</a>
                            <button onclick="recoverNote(${item.noteId})" class="btn btn-sm btn-success">恢复</button>
                            <button onclick="deleteNoteForever(${item.noteId})" class="btn btn-sm btn-danger">彻底删除</button>
                        </li>
                    </c:forEach>
                </ul>
            </div>
            <%-- 设置分页导航 --%>
            <nav style="text-align: center">
                <ul class="pagination center">
                        <%-- 如果当前不是第一页，则显示上一页的按钮 --%>
                    <c:if test="${page.pageNum > 1}">
                        <li>
                            <a href="index?pageNum=${page.prePage}&actionName=recycle">
                                <span>«</span>
                            </a>
                        </li>
                    </c:if>
                        <%-- 导航页数 --%>
                    <c:forEach begin="${page.startNavPage}" end="${page.endNavPage}" var="p">
                        <li <c:if test="${page.pageNum == p}">class="active"</c:if> >
                            <a href="index?pageNum=${p}&actionName=recycle">${p}</a>
                        </li>
                    </c:forEach>
                        <%-- 如果当前不是最后一页，则显示下一页的按钮 --%>
                    <c:if test="${page.pageNum < page.totalPages}">
                        <li>
                            <a href="index?&pageNum=${page.nextPage}&actionName=recycle">
                                <span>»</span>
                            </a>
                        </li>
                    </c:if>
                </ul>
            </nav>
        </c:if>
    </div>
    <script>
        function recoverNote(noteId) {
            // 发送AJAX请求恢复笔记
            var xhr = new XMLHttpRequest();
            xhr.open('POST', 'note?actionName=recover', true);
            xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
            xhr.onreadystatechange = function() {
                if (xhr.readyState === 4 && xhr.status === 200) {
                    var code = parseInt(xhr.responseText);
                    if (code === 1) {
                        location.reload(); // 刷新页面以显示最新状态
                    } else {
                        alert('恢复失败');
                    }
                }
            };
            xhr.send('noteId=' + noteId);
        }

        function deleteNoteForever(noteId) {
            if (confirm('确定要彻底删除这条笔记吗？此操作不可恢复！')) {
                // 发送AJAX请求彻底删除笔记
                var xhr = new XMLHttpRequest();
                xhr.open('POST', 'note?actionName=deleteForever', true);
                xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
                xhr.onreadystatechange = function() {
                    if (xhr.readyState === 4 && xhr.status === 200) {
                        var code = parseInt(xhr.responseText);
                        if (code === 1) {
                            location.reload(); // 刷新页面以显示最新状态
                        } else {
                            alert('删除失败');
                        }
                    }
                };
                xhr.send('noteId=' + noteId);
            }
        }
    </script>
</div>