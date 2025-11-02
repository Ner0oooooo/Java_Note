<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<div class="col-md-9">
    <div class="data_list">
        <div class="data_list_title"><span class="glyphicon glyphicon-edit"></span>&nbsp;个人中心 </div>
        <div class="container-fluid">
            <div class="row" style="padding-top: 20px;">
                <div class="col-md-8">
                    <%--
                   表单类型 enctype="multipart/form-data"
                   提交方式 method="post"
                   --%>
                    <form class="form-horizontal" method="post" action="user" enctype="multipart/form-data" >
                        <div class="form-group">
                            <%-- 设置隐藏域存放用户行为 actionName --%>
                            <input type="hidden" name="actionName" value="updateUser">
                            <label for="nickName" class="col-sm-2 control-label">昵称:</label>
                            <div class="col-sm-3">
                                <input class="form-control" name="nick" id="nickName" placeholder="昵称" value="${user.nick}">
                            </div>
                            <label for="img" class="col-sm-2 control-label">头像:</label>
                            <div class="col-sm-5">
                                <input type="file" id="img" name="img">
                            </div>
                        </div>
                        <div class="form-group">
                            <label for="mood" class="col-sm-2 control-label">心情:</label>
                            <div class="col-sm-10">
                                <textarea class="form-control" name="mood" id="mood" rows="3">${user.mood}</textarea>
                            </div>
                        </div>
        <div class="form-group">
            <div class="col-sm-offset-2 col-sm-10">
                <button type="submit" id="btn" class="btn btn-success" onclick="return updateUser();">修改</button>&nbsp;&nbsp;
                <span style="color:red; font-size: 12px;" id="msg"></span>
            </div>
        </div>
    </form>
    
    <!-- 密码修改表单 -->
    <div class="data_list" style="margin-top: 20px;">
        <div class="data_list_title"><span class="glyphicon glyphicon-lock"></span>&nbsp;修改密码</div>
        <div class="container-fluid">
            <div class="row" style="padding-top: 20px;">
                <div class="col-md-8">
                    <form class="form-horizontal" method="post" action="user" onsubmit="return updatePwd();">
                        <div class="form-group">
                            <!-- 设置隐藏域存放用户行为 actionName -->
                            <input type="hidden" name="actionName" value="updatePwd">
                            <label for="oldPwd" class="col-sm-2 control-label">原密码:</label>
                            <div class="col-sm-4">
                                <input type="password" class="form-control" name="oldPwd" id="oldPwd" placeholder="请输入原密码">
                            </div>
                        </div>
                        <div class="form-group">
                            <label for="newPwd" class="col-sm-2 control-label">新密码:</label>
                            <div class="col-sm-4">
                                <input type="password" class="form-control" name="newPwd" id="newPwd" placeholder="请输入新密码">
                            </div>
                            <div class="col-sm-6">
                                <span style="color:red; font-size: 12px;" id="pwdMsg"></span>
                            </div>
                        </div>
                        <div class="form-group">
                            <label for="confirmPwd" class="col-sm-2 control-label">确认密码:</label>
                            <div class="col-sm-4">
                                <input type="password" class="form-control" name="confirmPwd" id="confirmPwd" placeholder="请确认新密码">
                            </div>
                            <div class="col-sm-6">
                                <span style="color:red; font-size: 12px;" id="confirmMsg"></span>
                            </div>
                        </div>
                        <div class="form-group">
                            <label for="verifyCode" class="col-sm-2 control-label">验证码:</label>
                            <div class="col-sm-2">
                                <input type="text" class="form-control" name="verifyCode" id="verifyCode" placeholder="请输入验证码">
                            </div>
                            <div class="col-sm-2">
                                <img id="verifyCodeImg" src="user?actionName=getVerifyCode" onclick="changeVerifyCode(this)" style="cursor: pointer; width: 100px; height: 34px;">
                            </div>
                            <div class="col-sm-6">
                                <span style="color:red; font-size: 12px;" id="codeMsg"></span>
                            </div>
                        </div>
                        <div class="form-group">
                            <div class="col-sm-offset-2 col-sm-10">
                                <button type="submit" id="pwdBtn" class="btn btn-primary">修改密码</button>&nbsp;&nbsp;
                                <span style="color:red; font-size: 12px;" id="updatePwdMsg"></span>
                            </div>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
                </div>
                <div class="col-md-4"><img style="width:240px;height:180px" src="user?actionName=userHead&imageName=${user.head}"></div>
            </div>
        </div>
    </div>
</div>

<script type="text/javascript">
    /**
     * 验证昵称的唯一性
     昵称文本框的失焦事件 blur
     1. 获取昵称文本框的值
     2. 判断值是否为空
     如果为空，提示用户，禁用按钮，并return
     3. 判断昵称是否做了修改
     从session作用域中获取用户昵称 （如果在js中想要使用el表达式获取域对象，js需要写
     在JSP页面中，无法在js文件中获取）
     如果用户昵称与session中的昵称一致，则return
     4. 如果昵称做了修改
     发送ajax请求后台，验证昵称是否可用
     如果不可用，提示用户，并禁用按钮
     如果可用，清空提示信息，按钮可用
     昵称文本框的聚焦事件 focus
     1. 清空提示信息
     2. 按钮可用

     */
    $("#nickName").blur(function () {
        // 获取昵称文本框的值
        var nickName = $("#nickName").val();
        // 2. 判断值是否为空
        if (isEmpty(nickName)) {
            // 如果为空，提示用户，禁用按钮，并return
            $("#msg").html("用户昵称不能为空！")
            $("#btn").prop("disabled", true);
            return;
        }
        // 3. 判断昵称是否做了修改
        // 从session作用域中获取用户昵称 （如果在js中想要使用el表达式获取域对象，js需要写在JSP页面中，无法在js文件中获取）
        var nick = '${user.nick}';
        // 如果用户昵称与session中的昵称一致，则return
        if (nickName == nick) {
            return;
        }
        // 4. 如果昵称做了修改
        // 发送ajax请求后台，验证昵称是否可用
        $.ajax({
            type:"get",
            url:"user",
            data:{
                actionName:"checkNick",
                nick:nickName
            },
            success:function (code) {
                // 如果可用，清空提示信息，按钮可用
                if (code == 1) {
                    // 1. 清空提示信息
                    $("#msg").html("")
                    // 2. 按钮可用
                    $("#btn").prop("disabled", false);
                } else {
                    // 如果不可用，提示用户，并禁用按钮
                    // 1. 清空提示信息
                    $("#msg").html("该昵称已存在，请重新输入！")
                    // 2. 按钮可用
                    $("#btn").prop("disabled", true);
                }
            }
        });
    }).focus(function () {
        // 1. 清空提示信息
        $("#msg").html("")
        // 2. 按钮可用
        $("#btn").prop("disabled", false);
    });

    /**
     * 表单提交校验
     *      满足条件，返回true，表示提交表单
     *      不满足条件，返回false，表示不提交表单
     * @returns {boolean}
     */
    function updateUser() {
        // 获取昵称文本框的值
        var nickName = $("#nickName").val();
        // 判断值是否为空
        if (isEmpty(nickName)) {
        // 如果为空，提示用户，禁用按钮，并return
            $("#msg").html("用户昵称不能为空！")
            $("#btn").prop("disabled", true);
            return false;
        }

        // 唯一性： TODO

        return true;
    }

    /**
     * 密码强度验证
     * @param pwd 密码
     * @returns {boolean} 是否符合强度要求
     */
    function checkPwdStrength(pwd) {
        // 至少8位，包含大小写字母、数字
        var reg = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,}$/;
        return reg.test(pwd);
    }

    /**
     * 新密码失焦事件
     */
    $("#newPwd").blur(function() {
        var newPwd = $("#newPwd").val();
        if (isEmpty(newPwd)) {
            $("#pwdMsg").html("新密码不能为空！");
            $("#pwdBtn").prop("disabled", true);
            return;
        }
        if (!checkPwdStrength(newPwd)) {
            $("#pwdMsg").html("密码至少8位，包含大小写字母和数字！");
            $("#pwdBtn").prop("disabled", true);
        } else {
            $("#pwdMsg").html("");
            $("#pwdBtn").prop("disabled", false);
        }
    });

    /**
     * 确认密码失焦事件
     */
    $("#confirmPwd").blur(function() {
        var newPwd = $("#newPwd").val();
        var confirmPwd = $("#confirmPwd").val();
        if (isEmpty(confirmPwd)) {
            $("#confirmMsg").html("确认密码不能为空！");
            $("#pwdBtn").prop("disabled", true);
            return;
        }
        if (newPwd != confirmPwd) {
            $("#confirmMsg").html("两次输入的密码不一致！");
            $("#pwdBtn").prop("disabled", true);
        } else {
            $("#confirmMsg").html("");
            $("#pwdBtn").prop("disabled", false);
        }
    });

    /**
     * 验证码失焦事件
     */
    $("#verifyCode").blur(function() {
        var verifyCode = $("#verifyCode").val();
        if (isEmpty(verifyCode)) {
            $("#codeMsg").html("验证码不能为空！");
            $("#pwdBtn").prop("disabled", true);
        } else {
            $("#codeMsg").html("");
            $("#pwdBtn").prop("disabled", false);
        }
    });

    /**
     * 切换验证码图片
     * @param img 验证码图片对象
     */
    function changeVerifyCode(img) {
        img.src = "user?actionName=getVerifyCode&t=" + new Date().getTime();
    }

    /**
     * 密码修改表单提交校验
     * @returns {boolean}
     */
    function updatePwd() {
        var oldPwd = $("#oldPwd").val();
        var newPwd = $("#newPwd").val();
        var confirmPwd = $("#confirmPwd").val();
        var verifyCode = $("#verifyCode").val();

        // 验证原密码
        if (isEmpty(oldPwd)) {
            $("#updatePwdMsg").html("原密码不能为空！");
            return false;
        }

        // 验证新密码
        if (isEmpty(newPwd)) {
            $("#updatePwdMsg").html("新密码不能为空！");
            return false;
        }
        if (!checkPwdStrength(newPwd)) {
            $("#updatePwdMsg").html("密码至少8位，包含大小写字母和数字！");
            return false;
        }

        // 验证确认密码
        if (isEmpty(confirmPwd)) {
            $("#updatePwdMsg").html("确认密码不能为空！");
            return false;
        }
        if (newPwd != confirmPwd) {
            $("#updatePwdMsg").html("两次输入的密码不一致！");
            return false;
        }

        // 验证验证码
        if (isEmpty(verifyCode)) {
            $("#updatePwdMsg").html("验证码不能为空！");
            return false;
        }

        return true;
    }

</script>

