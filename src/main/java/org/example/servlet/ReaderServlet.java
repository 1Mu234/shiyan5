package org.example.servlet;

import org.example.model.Reader;
import org.example.service.ReaderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 读者控制器 —— Phase3 新增
 * 路由：/reader?action=xxx
 */
@WebServlet("/reader")
public class ReaderServlet extends HttpServlet {

    private final ReaderService readerService = new ReaderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if ("add".equals(action)) {
            req.getRequestDispatcher("/WEB-INF/views/reader/add.jsp").forward(req, resp);
            return;
        }

        if ("edit".equals(action)) {
            try {
                Integer id = parseId(req.getParameter("id"));
                Reader r = readerService.getById(id);
                req.setAttribute("reader", r);
                req.getRequestDispatcher("/WEB-INF/views/reader/edit.jsp").forward(req, resp);
            } catch (IllegalArgumentException e) {
                resp.sendRedirect(req.getContextPath() + "/reader");
            }
            return;
        }

        // 默认：列表
        String keyword = req.getParameter("keyword");
        List<Reader> list = readerService.search(keyword);
        req.setAttribute("readers", list);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/reader/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        try {
            if ("add".equals(action)) {
                Reader r = buildFromRequest(req);
                readerService.addReader(r);
                resp.sendRedirect(req.getContextPath() + "/reader");
                return;
            }
            if ("edit".equals(action)) {
                Integer id = parseId(req.getParameter("id"));
                Reader r = buildFromRequest(req);
                r.setId(id);
                readerService.updateReader(r);
                resp.sendRedirect(req.getContextPath() + "/reader");
                return;
            }
            if ("delete".equals(action)) {
                Integer id = parseId(req.getParameter("id"));
                readerService.deleteReader(id);
                resp.sendRedirect(req.getContextPath() + "/reader");
                return;
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.setAttribute("errorMsg", e.getMessage());
            req.setAttribute("reader", buildFromRequest(req));
            if ("add".equals(action)) {
                req.getRequestDispatcher("/WEB-INF/views/reader/add.jsp").forward(req, resp);
            } else if ("edit".equals(action)) {
                Integer id = parseIdSafe(req.getParameter("id"));
                if (id != null) {
                    req.getAttribute("reader"); // 占位
                    // 用原 id 覆盖
                    ((Reader) req.getAttribute("reader")).setId(id);
                }
                req.getRequestDispatcher("/WEB-INF/views/reader/edit.jsp").forward(req, resp);
            }
            return;
        } catch (Exception e) {
            req.setAttribute("errorMsg", "系统错误：" + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/reader");
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/reader");
    }

    private Integer parseId(String s) {
        return parseIdSafe(s);
    }

    private Integer parseIdSafe(String s) {
        if (s == null || s.trim().isEmpty()) throw new IllegalArgumentException("缺少读者 ID");
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("读者 ID 格式错误"); }
    }

    private Reader buildFromRequest(HttpServletRequest req) {
        Reader r = new Reader();
        r.setName(req.getParameter("name"));
        r.setCardNo(req.getParameter("cardNo"));
        r.setGender(req.getParameter("gender"));
        r.setPhone(req.getParameter("phone"));
        r.setEmail(req.getParameter("email"));
        r.setAddress(req.getParameter("address"));
        String status = req.getParameter("status");
        r.setStatus("0".equals(status) ? 0 : 1);
        return r;
    }
}
