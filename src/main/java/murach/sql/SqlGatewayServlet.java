package murach.sql;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class SqlGatewayServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/sql-gateway.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (loadGatewayConfig(request)) {
            request.setAttribute("gatewayAvailable", true);
        }
        forwardToView(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String sql = request.getParameter("sqlStatement");
        sql = sql == null ? "" : sql.trim();
        request.setAttribute("sqlStatement", sql);

        if (sql.isBlank()) {
            request.setAttribute("message", "Nhập câu SQL trước khi chạy.");
            forwardToView(request, response);
            return;
        }

        if (!loadGatewayConfig(request)) {
            forwardToView(request, response);
            return;
        }

        String expectedToken = System.getenv("SQL_GATEWAY_TOKEN");
        String submittedToken = request.getParameter("gatewayToken");
        if (!tokensMatch(expectedToken, submittedToken)) {
            request.setAttribute("message", "Token SQL Gateway không hợp lệ.");
            forwardToView(request, response);
            return;
        }

        String jdbcUrl = System.getenv("SQL_GATEWAY_DATABASE_URL");
        try {
            Class.forName("org.postgresql.Driver");
            try (Connection connection = DriverManager.getConnection(jdbcUrl);
                 Statement statement = connection.createStatement()) {
                boolean hasResultSet = statement.execute(sql);
                if (hasResultSet) {
                    try (ResultSet results = statement.getResultSet()) {
                        request.setAttribute("resultTable", SQLUtil.getHtmlTable(results));
                    }
                    request.setAttribute("message", "Câu truy vấn đã chạy xong.");
                } else {
                    int rowCount = statement.getUpdateCount();
                    request.setAttribute("message", rowCount >= 0
                            ? "Câu lệnh đã chạy xong. Số dòng bị ảnh hưởng: " + rowCount
                            : "Câu lệnh đã chạy xong.");
                }
            }
        } catch (ClassNotFoundException | SQLException e) {
            getServletContext().log("SQL Gateway execution failed.", e);
            request.setAttribute("message",
                    "Không thể chạy câu SQL. Hãy kiểm tra cú pháp và cấu hình database.");
        }

        forwardToView(request, response);
    }

    private void forwardToView(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    private boolean loadGatewayConfig(HttpServletRequest request) {
        String gatewayEnabled = System.getenv("SQL_GATEWAY_ENABLED");
        if (!"true".equalsIgnoreCase(gatewayEnabled)) {
            request.setAttribute("message",
                    "SQL Gateway đang tắt. Chỉ bật trong môi trường học tập riêng bằng "
                            + "SQL_GATEWAY_ENABLED=true.");
            return false;
        }

        String jdbcUrl = System.getenv("SQL_GATEWAY_DATABASE_URL");
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            request.setAttribute("message",
                    "SQL Gateway cần SQL_GATEWAY_DATABASE_URL trỏ tới database học tập riêng.");
            return false;
        }

        String gatewayToken = System.getenv("SQL_GATEWAY_TOKEN");
        if (gatewayToken == null || gatewayToken.isBlank()) {
            request.setAttribute("message", "SQL Gateway chưa được cấp token truy cập.");
            return false;
        }

        request.setAttribute("gatewayAvailable", true);
        return true;
    }

    private boolean tokensMatch(String expectedToken, String submittedToken) {
        if (expectedToken == null || submittedToken == null) {
            return false;
        }
        return MessageDigest.isEqual(
                expectedToken.getBytes(StandardCharsets.UTF_8),
                submittedToken.getBytes(StandardCharsets.UTF_8));
    }
}
