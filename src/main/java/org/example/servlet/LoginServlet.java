package org.example.servlet;

import org.example.model.User;
import org.example.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录 / 登出控制器 —— Phase5 新增
 *
 *   GET  /login               → 登录表单
 *   POST /login               → 提交登录
 *   GET  /logout              → 销毁 session 重定向到登录页
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    public static final String SESSION_USER_KEY = "LOGIN_USER";

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if ("logout".equals(action)) {
            HttpSession session = req.getSession(false);
            if (session != null) session.invalidate();
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 已经登录过的直接跳首页
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(SESSION_USER_KEY) != null) {
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }

        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            User u = userService.login(username, password);
            if (u == null) {
                req.setAttribute("errorMsg", "账号或密码错误");
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }

            // 登录成功 → 放入 session
            HttpSession session = req.getSession(true);
            session.setAttribute(SESSION_USER_KEY, u);

            // 跳回之前想访问的页面（如果有），否则到首页
            String redirect = (String) session.getAttribute("REDIRECT_AFTER_LOGIN");
            if (redirect != null) {
                session.removeAttribute("REDIRECT_AFTER_LOGIN");
                resp.sendRedirect(redirect);
            } else {
                resp.sendRedirect(req.getContextPath() + "/");
            }
        } catch (Exception e) {
            req.setAttribute("errorMsg", "登录失败：" + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }

    /** 工具方法：从 session 拿当前登录用户 */
    public static User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return null;
        return (User) session.getAttribute(SESSION_USER_KEY);
    }
}
