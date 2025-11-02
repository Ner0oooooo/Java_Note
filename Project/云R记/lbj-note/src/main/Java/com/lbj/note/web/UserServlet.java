package com.lbj.note.web;

import com.lbj.note.po.User;
import com.lbj.note.service.UserService;
import com.lbj.note.vo.ResultInfo;
import org.apache.commons.io.FileUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;


// 加上 WebServlet 的注解 路径就是 /user
@WebServlet("/user")
@MultipartConfig

public class UserServlet extends HttpServlet {

    // web层调用 service层
    private UserService userService = new UserService();

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 设置首页导航高亮
        request.setAttribute("menu_page", "user");
        // 接收用户行为
        String actionName = request.getParameter("actionName"); // 参数名前后保持一致(前台接收什么，后台就是什么)
        // 判断用户行为 调用对应方法
        if ("login".equals(actionName)) {

            // 用户登录
            userLogin(request, response);
        } else if ("logout".equals(actionName)) {
            // 用户退出登录
            userLogOut(request, response);
        } else if ("userCenter".equals(actionName)) {
            // 进入个人中心
            userCenter(request, response);
        } else if ("userHead".equals(actionName)) {
            // 加载头像
            userHead(request, response);
        } else if ("checkNick".equals(actionName)) {
            // 验证昵称唯一性
            checkNick(request, response);
        } else if ("updateUser".equals(actionName)) {
            // 修改用户信息
            updateUser(request, response);
        } else if ("getVerifyCode".equals(actionName)) {
            // 获取验证码
            getVerifyCode(request, response);
        } else if ("updatePwd".equals(actionName)) {
            // 修改密码
            updatePwd(request, response);
        }

    }


    /**
     *  用户登录
         Web层：（控制层：接收参数、响应数据）
         1. 获取参数 （姓名、密码）
         2. 调用Service层的方法，返回ResultInfo对象
         3. 判断是否登录成功
             如果失败
                 将resultInfo对象设置到request作用域中
                 请求转发跳转到登录页面
             如果成功
                 将用户信息设置到session作用域中
                 判断用户是否选择记住密码（rem的值是1）
                     如果是，将用户姓名与密码存到cookie中，设置失效时间，并响应给客户端
                     如果否，清空原有的cookie对象
                 重定向跳转到index页面
     * @param request
     * @param response
     */
    private void userLogin(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //  1. 获取参数 （姓名、密码）
        String userName = request.getParameter("userName"); // 参数名前后保持一致(前台接收什么，后台就是什么 在login.jsp查看)
        String userPwd = request.getParameter("userPwd");

        // 2. 调用Service层的方法，返回ResultInfo对象
        ResultInfo<User> resultInfo = userService.userLogin(userName, userPwd);
        // 3. 判断是否登录成功
        if (resultInfo.getCode() == 1) { // 如果成功
            // 将用户信息设置到session作用域中
            request.getSession().setAttribute("user", resultInfo.getResult());
            // 判断用户是否选择记住密码（rem的值是1）
            String rem = request.getParameter("rem");
            // 如果是，将用户姓名与密码存到cookie中，设置失效时间，并响应给客户端
            if ("1".equals(rem)) {
                // 得到 cookie 对象
                Cookie cookie = new Cookie("user", userName + "-" + userPwd);
                // 设置失效时间
                cookie.setMaxAge(3 * 24 * 60 * 60);
                // 响应给客户端
                response.addCookie(cookie);
            } else {
                // 如果否，清空原有的cookie对象
                Cookie cookie = new Cookie("user", null);
                // 删除 cookie 设置 MaxAge 为 0
                cookie.setMaxAge(0);
                // 响应给客户端
                response.addCookie(cookie);
            }
            // 重定向跳转到index页面
            response.sendRedirect("index");

        } else { // 如果失败
            // 将resultInfo对象设置到request作用域中
            request.setAttribute("resultInfo", resultInfo);
            // 请求转发跳转到登录页面
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }


    /**
     *  用户退出
     *      1. 销毁Session对象
     *      2. 删除Cookie对象
     *      3. 重定向跳转到登录页面
     * @param request
     * @param response
     */
    private void userLogOut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        //  1. 销毁Session对象
        request.getSession().invalidate();
        //  2. 删除Cookie对象
        Cookie cookie = new Cookie("user", null);
        cookie.setMaxAge(0); // 设置 0 表示删除 cookie
        response.addCookie(cookie);
        //  3. 重定向跳转到登录页面
        response.sendRedirect("login.jsp");
    }

    /**
     * 进入个人中心
     *  1. 设置首页动态包含的页面值
     *  2. 请求转发跳转到 index
     *
     * @param request
     * @param response
     */
    private void userCenter(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //  1. 设置首页动态包含的页面值
        request.setAttribute("changePage", "user/info.jsp");
        //  2. 请求转发跳转到 index
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }


    /**
     *  加载头像
     *  前台：
     *      设置img标签的src属性，请求后台加载头像
     *      src="user?actionName=userHead&imageName=图片名称" （通过el表达式熊session中获取）
     *  后台：
     *      1. 获取参数 （图片名称）
     *      2. 得到图片的存放路径 （request.getServletContext().getealPathR("/")）
     *      3. 通过图片的完整路径，得到file对象
     *      4. 通过截取，得到图片的后缀
     *      5. 通过不同的图片后缀，设置不同的响应的类型
     *      6. 利用FileUtils的copyFile()方法，将图片拷贝给浏览器
     *
     * @param request
     * @param response
     */
    private void userHead(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 1. 获取参数 （图片名称）
        String head = request.getParameter("imageName");
        // 2. 得到图片的存放路径 （得到项目的真实路径request.getServletContext().getealPathR("/")）
        String realPath = request.getServletContext().getRealPath("/WEB-INF/upload/");
        // 3. 通过图片的完整路径，得到file对象
        File file = new File(realPath + "/" + head);
        // 4. 通过截取，得到图片的后缀
        String pic = head.substring(head.lastIndexOf(".") + 1);
        // 5. 通过不同的图片后缀，设置不同的响应的类型
        if ("PNG".equalsIgnoreCase(pic)) {
            response.setContentType("image/png");
        } else if ("JPG".equalsIgnoreCase(pic) || "JPEG".equalsIgnoreCase(pic)){
            response.setContentType("image/jpeg");
        } else if ("GIF".equalsIgnoreCase(pic)) {
            response.setContentType("image/gif");
        }
        // 6. 利用FileUtils的copyFile()方法，将图片拷贝给浏览器
        FileUtils.copyFile(file, response.getOutputStream());
    }

    /**
     * 验证昵称唯一性
     *  1. 获取参数（昵称）
     *  2. 从session作用域获取用户对象，得到用户ID
     *  3. 调用Service层的方法，得到返回的结果
     *  4. 通过字符输出流将结果响应给前台的ajax的回调函数
     *  5. 关闭资源
     *
     * @param request
     * @param response
     */
    private void checkNick(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 1. 获取参数（昵称）
        String nick = request.getParameter("nick");
        // 2. 从session作用域获取用户对象，得到用户ID
        User user = (User) request.getSession().getAttribute("user");
        // 3. 调用Service层的方法，得到返回的结果
        Integer code = userService.checkNick(nick, user.getUserId());
        // 4. 通过字符输出流将结果响应给前台的ajax的回调函数
        response.getWriter().write(code + "");
        // 5. 关闭资源
        response.getWriter().close();
    }


    /**
     *  修改用户信息
     *  注：文件上传必须在Servlet类上提那家注解！！！ @MultipartConfig
     *      1. 调用Service层的方法，传递request对象作为参数，返回resultInfo对象
     *      2. 将resultInfo对象存到request作用域中
     *      3. 请求转发跳转到个人中心页面 （user?actionName=userCenter）
     *
     * @param request
     * @param response
     */
    private void updateUser(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 调用Service层的方法，传递request对象作为参数，返回resultInfo对象
        ResultInfo<User> resultInfo = userService.updateUser(request);
        // 2. 将resultInfo对象存到request作用域中
        request.setAttribute("resultInfo", resultInfo);
        // 3. 请求转发跳转到个人中心页面 （user?actionName=userCenter）
        request.getRequestDispatcher("user?actionName=userCenter").forward(request, response);
    }

    /**
     * 生成验证码
     * @param request
     * @param response
     */
    private void getVerifyCode(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 验证码图片的宽度和高度
        int width = 100;
        int height = 34;
        // 创建BufferedImage对象
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        // 获取Graphics2D对象
        Graphics2D g = image.createGraphics();
        // 设置背景色
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        // 设置边框
        g.setColor(Color.GRAY);
        g.drawRect(0, 0, width - 1, height - 1);
        // 生成随机验证码
        String verifyCode = generateVerifyCode(4);
        // 将验证码存储在Session中
        HttpSession session = request.getSession();
        session.setAttribute("verifyCode", verifyCode);
        // 设置字体
        g.setFont(new Font("Arial", Font.BOLD, 18));
        // 设置随机颜色
        Random random = new Random();
        for (int i = 0; i < verifyCode.length(); i++) {
            g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
            g.drawString(String.valueOf(verifyCode.charAt(i)), 20 * i + 15, 20);
        }
        // 添加干扰线
        for (int i = 0; i < 5; i++) {
            g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
            g.drawLine(random.nextInt(width), random.nextInt(height), random.nextInt(width), random.nextInt(height));
        }
        // 释放资源
        g.dispose();
        // 设置响应类型
        response.setContentType("image/jpeg");
        // 输出图片
        javax.imageio.ImageIO.write(image, "jpeg", response.getOutputStream());
    }

    /**
     * 生成随机验证码
     * @param length 验证码长度
     * @return 随机验证码
     */
    private String generateVerifyCode(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 修改密码
     * @param request
     * @param response
     */
    private void updatePwd(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 获取参数
        String oldPwd = request.getParameter("oldPwd");
        String newPwd = request.getParameter("newPwd");
        String confirmPwd = request.getParameter("confirmPwd");
        String verifyCode = request.getParameter("verifyCode");

        // 2. 从Session中获取用户对象和验证码
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        String sessionVerifyCode = (String) session.getAttribute("verifyCode");

        // 3. 创建ResultInfo对象
        ResultInfo<User> resultInfo = new ResultInfo<>();

        // 4. 验证验证码
        if (StrUtil.isBlank(verifyCode) || !verifyCode.equalsIgnoreCase(sessionVerifyCode)) {
            resultInfo.setCode(0);
            resultInfo.setMsg("验证码错误！");
            // 将resultInfo对象存到request作用域中
            request.setAttribute("resultInfo", resultInfo);
            // 请求转发跳转到个人中心页面
            request.getRequestDispatcher("user?actionName=userCenter").forward(request, response);
            return;
        }

        // 5. 验证原密码
        if (StrUtil.isBlank(oldPwd)) {
            resultInfo.setCode(0);
            resultInfo.setMsg("原密码不能为空！");
            // 将resultInfo对象存到request作用域中
            request.setAttribute("resultInfo", resultInfo);
            // 请求转发跳转到个人中心页面
            request.getRequestDispatcher("user?actionName=userCenter").forward(request, response);
            return;
        }

        // 6. 验证新密码强度
        if (StrUtil.isBlank(newPwd) || !newPwd.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d]{8,}$")) {
            resultInfo.setCode(0);
            resultInfo.setMsg("密码至少8位，包含大小写字母和数字！");
            // 将resultInfo对象存到request作用域中
            request.setAttribute("resultInfo", resultInfo);
            // 请求转发跳转到个人中心页面
            request.getRequestDispatcher("user?actionName=userCenter").forward(request, response);
            return;
        }

        // 7. 验证确认密码
        if (StrUtil.isBlank(confirmPwd) || !confirmPwd.equals(newPwd)) {
            resultInfo.setCode(0);
            resultInfo.setMsg("两次输入的密码不一致！");
            // 将resultInfo对象存到request作用域中
            request.setAttribute("resultInfo", resultInfo);
            // 请求转发跳转到个人中心页面
            request.getRequestDispatcher("user?actionName=userCenter").forward(request, response);
            return;
        }

        // 8. 调用Service层的方法，更新密码
        resultInfo = userService.updatePwd(oldPwd, newPwd, user.getUserId());

        // 9. 将resultInfo对象存到request作用域中
        request.setAttribute("resultInfo", resultInfo);

        // 10. 请求转发跳转到个人中心页面
        request.getRequestDispatcher("user?actionName=userCenter").forward(request, response);
    }

}
