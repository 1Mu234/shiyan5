package org.example.servlet;

import org.example.model.Book;
import org.example.service.BookService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 图书控制器（Servlet）—— JavaEE8 / javax.*
 *
 * 路由设计（单一 /book 入口，按 ?action= 分发）：
 *   GET  /book                       → 列表页（keyword 同时搜书名+作者）
 *   GET  /book?action=add            → 新增表单
 *   GET  /book?action=edit&id=N      → 编辑表单（回显数据）
 *   POST /book?action=add            → 提交新增
 *   POST /book?action=edit           → 提交修改
 *   POST /book?action=delete&id=N    → 删除（POST 防 CSRF）
 */
@WebServlet("/book")
public class BookServlet extends HttpServlet {

    private final BookService bookService = new BookService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        // --- 新增表单 ---
        if ("add".equals(action)) {
            req.getRequestDispatcher("/WEB-INF/views/book/add.jsp").forward(req, resp);
            return;
        }

        // --- 编辑表单（回显） ---
        if ("edit".equals(action)) {
            try {
                Integer id = parseId(req.getParameter("id"));
                Book book = bookService.getById(id);
                req.setAttribute("book", book);
                req.getRequestDispatcher("/WEB-INF/views/book/edit.jsp").forward(req, resp);
            } catch (IllegalArgumentException e) {
                resp.sendRedirect(req.getContextPath() + "/book");
            }
            return;
        }

        // --- 默认：列表页 ---
        String keyword = req.getParameter("keyword");
        List<Book> books = bookService.search(keyword);

        req.setAttribute("books", books);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/book/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        try {
            if ("add".equals(action)) {
                Book book = buildBookFromRequest(req);
                bookService.addBook(book);
                resp.sendRedirect(req.getContextPath() + "/book");
                return;
            }

            if ("edit".equals(action)) {
                Integer id = parseId(req.getParameter("id"));
                Book book = buildBookFromRequest(req);
                book.setId(id);
                bookService.updateBook(book);
                resp.sendRedirect(req.getContextPath() + "/book");
                return;
            }

            if ("delete".equals(action)) {
                Integer id = parseId(req.getParameter("id"));
                bookService.deleteBook(id);
                resp.sendRedirect(req.getContextPath() + "/book");
                return;
            }
        } catch (IllegalArgumentException e) {
            // 校验失败 → 回到表单页
            req.setAttribute("errorMsg", e.getMessage());
            if ("add".equals(action)) {
                req.getRequestDispatcher("/WEB-INF/views/book/add.jsp").forward(req, resp);
            } else if ("edit".equals(action)) {
                Integer id = parseIdSafe(req.getParameter("id"));
                if (id != null) {
                    req.setAttribute("book", bookService.getById(id));
                }
                req.getRequestDispatcher("/WEB-INF/views/book/edit.jsp").forward(req, resp);
            }
            return;
        } catch (Exception e) {
            req.setAttribute("errorMsg", "系统错误：" + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/book");
            return;
        }

        // 未知 action → 回列表
        resp.sendRedirect(req.getContextPath() + "/book");
    }

    // ============== 工具方法 ==============

    private Integer parseId(String idStr) {
        return parseIdSafe(idStr);
    }

    private Integer parseIdSafe(String idStr) {
        if (idStr == null || idStr.trim().isEmpty()) {
            throw new IllegalArgumentException("缺少图书 ID");
        }
        try {
            return Integer.parseInt(idStr.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("图书 ID 格式错误");
        }
    }

    /** 表单参数 → Book 对象（新增/修改共用） */
    private Book buildBookFromRequest(HttpServletRequest req) {
        Book book = new Book();
        book.setTitle(     req.getParameter("title"));
        book.setAuthor(    req.getParameter("author"));
        book.setIsbn(      req.getParameter("isbn"));
        book.setPublisher( req.getParameter("publisher"));

        String dateStr = req.getParameter("publishDate");
        if (dateStr != null && !dateStr.trim().isEmpty()) {
            try {
                Date d = new SimpleDateFormat("yyyy-MM-dd").parse(dateStr.trim());
                book.setPublishDate(d);
            } catch (ParseException ignored) { /* 格式错就忽略 */ }
        }

        String priceStr = req.getParameter("price");
        if (priceStr != null && !priceStr.trim().isEmpty()) {
            try { book.setPrice(Double.parseDouble(priceStr.trim())); } catch (NumberFormatException ignored) {}
        }

        String stockStr = req.getParameter("stock");
        if (stockStr != null && !stockStr.trim().isEmpty()) {
            try { book.setStock(Integer.parseInt(stockStr.trim())); } catch (NumberFormatException ignored) {}
        }

        book.setDescription(req.getParameter("description"));
        return book;
    }
}
