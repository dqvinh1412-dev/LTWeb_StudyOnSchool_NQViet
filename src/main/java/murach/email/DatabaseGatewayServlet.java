package murach.email;

import murach.business.User;
import murach.data.SubscriberQuery;
import murach.data.UserDB;

import javax.persistence.PersistenceException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

public class DatabaseGatewayServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/database-gateway/manage".equals(request.getServletPath())) {
            showManagement(request, response);
        } else {
            showQuery(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if ("/database-gateway".equals(request.getServletPath())) {
            executeQuery(request, response);
            return;
        }

        String action = request.getParameter("action");
        if ("login".equals(action)) {
            String password = System.getenv("GATEWAY_PASSWORD");
            if (password != null && !password.isBlank() && authenticate(request, password)) {
                response.sendRedirect(request.getContextPath() + "/database-gateway/manage");
            } else {
                showError(request, response, HttpServletResponse.SC_FORBIDDEN,
                        "Mật khẩu quản lý không đúng hoặc chưa được cấu hình.");
            }
            return;
        }

        HttpSession session = request.getSession(false);
        String submittedToken = request.getParameter("token");
        if (!isAuthenticated(session) || !tokensMatch(
                submittedToken, (String) session.getAttribute("gatewayToken"))) {
            showError(request, response, HttpServletResponse.SC_FORBIDDEN,
                    "Biểu mẫu đã hết hạn. Hãy tải lại trang quản lý rồi thử lại.");
            return;
        }

        if ("logout".equals(action)) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/database-gateway");
            return;
        }
        if (saveChange(request, response, action)) {
            response.sendRedirect(request.getContextPath() + "/database-gateway/manage");
        }
    }

    private void executeQuery(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String statement = request.getParameter("statement");
        if (statement != null && statement.length() <= 1000) {
            request.setAttribute("statement", statement);
        }
        try {
            request.setAttribute("rows", SubscriberQuery.execute(statement));
            request.setAttribute("querySucceeded", true);
        } catch (IllegalArgumentException failure) {
            request.setAttribute("message", failure.getMessage());
        } catch (PersistenceException failure) {
            log("Could not run the JPQL demo query", failure);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            request.setAttribute("message", "Không thể truy vấn dữ liệu mẫu lúc này.");
        }
        showQuery(request, response);
    }

    private boolean authenticate(HttpServletRequest request, String password) {
        String supplied = request.getParameter("password");
        if (!tokensMatch(password, supplied)) {
            return false;
        }
        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute("gatewayToken", UUID.randomUUID().toString());
        session.setAttribute("gatewayAuthenticated", true);
        return true;
    }

    private boolean isAuthenticated(HttpSession session) {
        return session != null
                && Boolean.TRUE.equals(session.getAttribute("gatewayAuthenticated"));
    }

    private void showQuery(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        if (request.getAttribute("statement") == null) {
            request.setAttribute("statement", SubscriberQuery.DEFAULT_STATEMENT);
        }
        request.setAttribute("authenticated", isAuthenticated(request.getSession(false)));
        request.getRequestDispatcher("/WEB-INF/views/jpql-gateway.jsp")
                .forward(request, response);
    }

    private boolean saveChange(HttpServletRequest request, HttpServletResponse response,
                               String action)
            throws ServletException, IOException {
        long userId;
        try {
            userId = Long.parseLong(request.getParameter("userId"));
        } catch (NumberFormatException failure) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return false;
        }

        try {
            boolean found;
            if ("delete".equals(action)) {
                found = UserDB.delete(userId);
            } else if ("update".equals(action)) {
                User user = SubscriptionForm.read(request);
                String message = SubscriptionForm.validate(user);
                if (message != null) {
                    showError(request, response, HttpServletResponse.SC_BAD_REQUEST, message);
                    return false;
                }
                found = UserDB.update(userId, user);
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return false;
            }

            if (!found) {
                showError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "Subscriber không còn tồn tại.");
            }
            return found;
        } catch (RuntimeException failure) {
            if (SubscriptionForm.isDuplicateEmail(failure)) {
                showError(request, response, HttpServletResponse.SC_CONFLICT,
                        "Email này đã có trong danh sách.");
            } else {
                log("Could not save a subscriber management change", failure);
                showError(request, response, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "Database tạm thời không khả dụng.");
            }
            return false;
        }
    }

    private void showError(HttpServletRequest request, HttpServletResponse response,
                           int status, String message)
            throws ServletException, IOException {
        response.setStatus(status);
        request.setAttribute("message", message);
        showManagement(request, response);
    }

    private void showManagement(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        String password = System.getenv("GATEWAY_PASSWORD");
        request.setAttribute("managementEnabled", password != null && !password.isBlank());
        if (isAuthenticated(request.getSession(false))) {
            try {
                request.setAttribute("subscribers",
                        UserDB.selectUsers());
            } catch (RuntimeException failure) {
                log("Could not load the email list", failure);
                response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                request.setAttribute("message", "Database tạm thời không khả dụng.");
            }
        }
        request.getRequestDispatcher("/WEB-INF/views/subscriber-management.jsp")
                .forward(request, response);
    }

    private boolean tokensMatch(String expected, String supplied) {
        if (expected == null || supplied == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                supplied.getBytes(StandardCharsets.UTF_8));
    }
}
