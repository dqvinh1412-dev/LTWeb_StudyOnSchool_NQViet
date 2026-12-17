package murach.email;

import murach.business.User;
import murach.data.UserDB;
import murach.util.MailUtil;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.mail.MessagingException;

public class EmailListServlet extends HttpServlet {
    private static final String FORM_VIEW = "/index.jsp";
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/emailList".equals(request.getServletPath())) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }
        User user = rememberedUser(request);
        if (user == null) {
            user = new User();
        }
        request.setAttribute("subscription", user);
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        User user = SubscriptionForm.read(request);
        String validationMessage = SubscriptionForm.validate(user);
        if (validationMessage != null) {
            showForm(request, response, user, HttpServletResponse.SC_BAD_REQUEST,
                    validationMessage);
            return;
        }

        try {
            UserDB.insert(user);

            boolean emailSent = false;
            String emailWarning = null;
            try {
                MailUtil.sendWelcomeEmail(user);
                emailSent = true;
            } catch (MessagingException | IllegalStateException e) {
                getServletContext().log("Welcome email could not be sent.", e);
                emailWarning = "Your subscription was saved, but we could not send the welcome email.";
            }

            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setAttribute("emailListEmailSent", emailSent);
            session.setAttribute("emailListEmailWarning", emailWarning);
            addRememberedEmailCookie(request, response, user.getEmail());
            response.sendRedirect(request.getContextPath() + "/joined.jsp");
        } catch (RuntimeException e) {
            if (SubscriptionForm.isDuplicateEmail(e)) {
                showForm(request, response, user, HttpServletResponse.SC_CONFLICT,
                        "This email address is already on the list.");
                return;
            }
            getServletContext().log("Email List database operation failed.", e);
            showForm(request, response, user, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "The email list is temporarily unavailable. Please try again later.");
        }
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
                          User user, int status, String message)
            throws ServletException, IOException {
        response.setStatus(status);
        request.setAttribute("subscription", user);
        request.setAttribute("message", message);
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }
}
