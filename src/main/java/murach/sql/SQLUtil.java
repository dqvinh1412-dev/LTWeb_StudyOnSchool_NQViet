package murach.sql;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

public final class SQLUtil {
    private SQLUtil() {
    }

    public static String getHtmlTable(ResultSet results) throws SQLException {
        ResultSetMetaData metadata = results.getMetaData();
        int columnCount = metadata.getColumnCount();
        StringBuilder html = new StringBuilder("<table class=\"sql-results\"><thead><tr>");

        for (int column = 1; column <= columnCount; column++) {
            html.append("<th>")
                    .append(escapeHtml(metadata.getColumnLabel(column)))
                    .append("</th>");
        }
        html.append("</tr></thead><tbody>");

        while (results.next()) {
            html.append("<tr>");
            for (int column = 1; column <= columnCount; column++) {
                html.append("<td>")
                        .append(escapeHtml(results.getString(column)))
                        .append("</td>");
            }
            html.append("</tr>");
        }

        return html.append("</tbody></table>").toString();
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
