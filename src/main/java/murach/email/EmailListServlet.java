package murach.email;

import murach.business.User;
import murach.data.UserDB;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.regex.Pattern;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class EmailListServlet extends HttpServlet {
    private static final String FORM_VIEW = "/WEB-INF/views/email-list.jsp";
    private static final String SUCCESS_VIEW = "/WEB-INF/views/email-list-thanks.jsp";
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = rememberedUser(request);
        if (user == null) {
            user = new User();
        }
        request.setAttribute("user", user);
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String firstName = parameter(request, "firstName");
        String lastName = parameter(request, "lastName");
        String email = parameter(request, "email");
        User user = new User(firstName, lastName, email);

        if (firstName.isBlank() || lastName.isBlank() || !EMAIL_PATTERN.matcher(email).matches()) {
            showForm(request, response, user,
                    "Vui lòng nhập họ, tên và địa chỉ email hợp lệ.");
            return;
        }

        try {
            if (UserDB.emailExists(email)) {
                showForm(request, response, user,
                        "Email này đã được đăng ký. Hãy dùng địa chỉ email khác.");
                return;
            }

            String ip = request.getRemoteAddr();
            String forwardedFor = request.getHeader("X-Forwarded-For");
            if (forwardedFor != null && !forwardedFor.isBlank()) {
                ip = forwardedFor.split(",", 2)[0].trim();
            }

            if (UserDB.insert(user, ip) != 1) {
                showForm(request, response, user,
                        "Chưa thể lưu thông tin. Vui lòng thử lại sau.");
                return;
            }

            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            addRememberedEmailCookie(request, response, email);
            request.setAttribute("user", user);
            request.getRequestDispatcher(SUCCESS_VIEW).forward(request, response);
        } catch (SQLException e) {
            getServletContext().log("Email List database operation failed.", e);
            showForm(request, response, user,
                    "Hiện chưa thể kết nối cơ sở dữ liệu. Vui lòng thử lại sau.");
        }
    }

    private String parameter(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    private User rememberedUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") instanceof User user) {
            return user;
        }

        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("emailCookie".equals(cookie.getName())) {
                    try {
                        String email = URLDecoder.decode(
                                cookie.getValue(), StandardCharsets.UTF_8);
                        if (EMAIL_PATTERN.matcher(email).matches()) {
                            return new User("", "", email);
                        }
                    } catch (IllegalArgumentException ignored) {
                        // Ignore a malformed cookie and show an empty form.
                    }
                }
            }
        }
        return null;
    }

    private void addRememberedEmailCookie(HttpServletRequest request,
                                          HttpServletResponse response,
                                          String email) {
        Cookie cookie = new Cookie("emailCookie",
                URLEncoder.encode(email, StandardCharsets.UTF_8));
        cookie.setMaxAge(60 * 60 * 24 * 365 * 2);
        cookie.setPath(request.getContextPath().isEmpty()
                ? "/" : request.getContextPath());
        cookie.setHttpOnly(true);
        cookie.setSecure(request.isSecure());
        response.addCookie(cookie);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response,
                          User user, String message)
            throws ServletException, IOException {
        request.setAttribute("user", user);
        request.setAttribute("message", message);
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }
}
