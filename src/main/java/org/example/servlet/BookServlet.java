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
 * 图书控制器（Servlet）
 *
 * JavaEE8 关键检查 —— ✅ 全部通过：
 *   - import javax.servlet.*          ✅ 正确命名空间（非 jakarta）
 *   - 继承 javax.servlet.http.HttpServlet  ✅
 *   - @WebServlet 来自 javax.servlet.annotation  ✅
 *   - 不依赖 Spring / SpringBoot / Jakarta EE 9+  ✅
 *
 * 路由设计：
 *   GET  /book         → 图书列表页面（支持 ?keyword= 模糊搜索）
 *   GET  /book?action=add    → 新增图书表单
 *   POST /book?action=add    → 提交新增
 *
 * 分层：Servlet(控制) → Service(业务) → DAO(持久) → DB
 */
@WebServlet("/book")
public class BookServlet extends HttpServlet {

    private final BookService bookService = new BookService();

    // ==================== GET：列表 + 表单 ====================
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if ("add".equals(action)) {
            // 跳转新增表单页
            req.getRequestDispatcher("/WEB-INF/views/book/add.jsp").forward(req, resp);
            return;
        }

        // 默认：列表页（支持搜索）
        String keyword = req.getParameter("keyword");
        List<Book> books = bookService.search(keyword);

        req.setAttribute("books", books);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/book/list.jsp").forward(req, resp);
    }

    // ==================== POST：提交新增 ====================
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if ("add".equals(action)) {
            try {
                Book book = buildBookFromRequest(req);
                bookService.addBook(book);

                // 重定向到列表（PRG 模式，避免刷新重复提交）
                resp.sendRedirect(req.getContextPath() + "/book");
            } catch (IllegalArgumentException e) {
                // 校验失败 → 回到表单页并显示错误
                req.setAttribute("errorMsg", e.getMessage());
                req.getRequestDispatcher("/WEB-INF/views/book/add.jsp").forward(req, resp);
            } catch (Exception e) {
                req.setAttribute("errorMsg", "系统错误：" + e.getMessage());
                req.getRequestDispatcher("/WEB-INF/views/book/add.jsp").forward(req, resp);
            }
            return;
        }

        // 未知 action → 回列表
        resp.sendRedirect(req.getContextPath() + "/book");
    }

    /** 把表单参数 → Book 对象 */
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
            } catch (ParseException ignored) { /* 日期格式错误就忽略 */ }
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
