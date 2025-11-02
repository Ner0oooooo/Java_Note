<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="col-md-9">
    <div class="data_list">
        <div class="data_list_title">
            <span class="glyphicon glyphicon glyphicon-th-list"></span>&nbsp;
            云记列表
        </div>
        <%-- 判断云记列表是否存在 --%>
        <c:if test="${empty page}">
            <h2>暂未查询到云记记录！</h2>
        </c:if>
        <c:if test="${!empty page}">
            <%-- 遍历获取云记列表 --%>
            <div class="note_datas">
                <ul>
                    <c:forEach items="${page.dataList}" var="item">
                        <li>
                            『<fmt:formatDate value="${item.pubTime}" pattern="yyyy-MM-dd"/> 』
                            <c:if test="${item.isTop == 1}">[置顶]</c:if>
                            <a href="note?actionName=detail&noteId=${item.noteId}">${item.title}</a>
                            <button onclick="setTop(${item.noteId}, ${item.isTop})" class="btn btn-sm ${item.isTop == 1 ? 'btn-default' : 'btn-primary'}">
                                ${item.isTop == 1 ? '取消置顶' : '置顶'}
                            </button>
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
                            <a href="index?pageNum=${page.prePage}&actionName=${action}&title=${title}&date=${date}&typeId=${typeId}">
                                <span>«</span>
                            </a>
                        </li>
                    </c:if>
                        <%-- 导航页数 --%>
                    <c:forEach begin="${page.startNavPage}" end="${page.endNavPage}" var="p">
                        <li <c:if test="${page.pageNum == p}">class="active"</c:if> >
                            <a href="index?pageNum=${p}&actionName=${action}&title=${title}&date=${date}&typeId=${typeId}">${p}</a>
                        </li>
                    </c:forEach>
                        <%-- 如果当前不是最后一页，则显示下一页的按钮 --%>
                    <c:if test="${page.pageNum < page.totalPages}">
                        <li>
                            <a href="index?&pageNum=${page.nextPage}&actionName=${action}&title=${title}&date=${date}&typeId=${typeId}">
                                <span>»</span>
                            </a>
                        </li>
                    </c:if>
                </ul>
            </nav>
        </c:if>
    </div>
    <script>
        function setTop(noteId, isTop) {
            // 发送AJAX请求设置置顶状态
            var xhr = new XMLHttpRequest();
            xhr.open('POST', 'note?actionName=setTop', true);
            xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
            xhr.onreadystatechange = function() {
                if (xhr.readyState === 4 && xhr.status === 200) {
                    var code = parseInt(xhr.responseText);
                    if (code === 1) {
                        // 更新按钮状态
                        location.reload(); // 刷新页面以显示最新状态
                    } else {
                        alert('操作失败');
                    }
                }
            };
            xhr.send('noteId=' + noteId + '&isTop=' + (isTop === 1 ? 0 : 1));
        }
    </script>
</div>