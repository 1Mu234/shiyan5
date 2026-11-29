package org.example.servlet;

import org.example.model.Book;
import org.example.model.BorrowRecord;
import org.example.model.Reader;
import org.example.service.BookService;
import org.example.service.BorrowService;
import org.example.service.ReaderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 借阅控制器 —— Phase4 新增
 *
 * 路由：
 *   GET  /borrow                      → 借阅记录列表
 *   GET  /borrow?action=borrow        → 借阅登记表单（带图书/读者下拉）
 *   POST /borrow?action=borrow        → 提交借阅
 *   POST /borrow?action=return&id=N   → 归还
 *
 * 事务在 BorrowService 内部处理，Servlet 只管拿参数 + 转发
 */
@WebServlet("/borrow")
public class BorrowServlet extends HttpServlet {

    private final BorrowService borrowService = new BorrowService();
    private final BookService bookService = new BookService();
    private final ReaderService readerService = new ReaderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        // 借阅登记表单
        if ("borrow".equals(action)) {
            // 列出所有图书/读者供下拉选择
            List<Book> books = bookService.listAll();
            List<Reader> readers = readerService.listAll();
            req.setAttribute("books", books);
            req.setAttribute("readers", readers);

            // 如果从图书列表直接过来，预填 bookId
            String bookIdParam = req.getParameter("bookId");
            if (bookIdParam != null && !bookIdParam.trim().isEmpty()) {
                req.setAttribute("preBookId", bookIdParam);
            }
            req.getRequestDispatcher("/WEB-INF/views/borrow/form.jsp").forward(req, resp);
            return;
        }

        // 默认：借阅记录列表
        List<BorrowRecord> records = borrowService.listAll();
        req.setAttribute("records", records);
        req.getRequestDispatcher("/WEB-INF/views/borrow/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        try {
            if ("borrow".equals(action)) {
                Integer bookId   = parseInt(req.getParameter("bookId"));
                Integer readerId = parseInt(req.getParameter("readerId"));
                borrowService.borrow(bookId, readerId);
                resp.sendRedirect(req.getContextPath() + "/borrow");
                return;
            }
            if ("return".equals(action)) {
                Integer id = parseInt(req.getParameter("id"));
                borrowService.returnBook(id);
                resp.sendRedirect(req.getContextPath() + "/borrow");
                return;
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.setAttribute("errorMsg", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/borrow?action=borrow");
            return;
        } catch (Exception e) {
            req.setAttribute("errorMsg", "系统错误：" + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/borrow");
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/borrow");
    }

    private Integer parseInt(String s) {
        if (s == null || s.trim().isEmpty()) throw new IllegalArgumentException("参数缺失");
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("参数格式错误"); }
    }
}
