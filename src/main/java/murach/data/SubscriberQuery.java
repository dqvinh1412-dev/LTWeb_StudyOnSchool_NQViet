package murach.data;

import murach.business.DemoSubscriber;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SubscriberQuery {
    public static final String DEFAULT_STATEMENT = "SELECT u FROM User u";
    private static final int MAX_ROWS = 100;
    private static final String FIELD = "email|firstName|lastName";
    private static final Pattern STATEMENT = Pattern.compile(
            "select\\s+(?<alias>[a-z][a-z0-9_]*)\\s+from\\s+User\\s+\\k<alias>"
                    + "(?:\\s+where\\s+\\k<alias>\\.(?<filter>" + FIELD + ")"
                    + "\\s*(?<operator>=|\\s+like)\\s*'(?<value>(?:[^']|'')*)')?"
                    + "(?:\\s+order\\s+by\\s+\\k<alias>\\.(?<sort>" + FIELD + ")"
                    + "(?:\\s+(?<direction>asc|desc))?)?\\s*;?",
            Pattern.CASE_INSENSITIVE);

    private SubscriberQuery() {
    }

    public static List<DemoSubscriber> execute(String statement) {
        if (statement == null || statement.length() > 1000) {
            throw invalidStatement();
        }
        Matcher match = STATEMENT.matcher(statement.strip());
        if (!match.matches()) {
            throw invalidStatement();
        }

        String jpql = "SELECT u FROM DemoSubscriber u";
        if (match.group("filter") != null) {
            String operator = "=".equals(match.group("operator")) ? "=" : "LIKE";
            jpql += " WHERE u." + fieldName(match.group("filter"))
                    + " " + operator + " :value";
        }
        String sort = match.group("sort") == null
                ? "email" : fieldName(match.group("sort"));
        String direction = "desc".equalsIgnoreCase(match.group("direction"))
                ? "DESC" : "ASC";
        jpql += " ORDER BY u." + sort + " " + direction;

        EntityManager entityManager = JpaUtil.getEntityManagerFactory()
                .createEntityManager();
        try {
            TypedQuery<DemoSubscriber> query = entityManager
                    .createQuery(jpql, DemoSubscriber.class)
                    .setMaxResults(MAX_ROWS);
            if (match.group("filter") != null) {
                query.setParameter("value", match.group("value").replace("''", "'"));
            }
            return query.getResultList();
        } finally {
            entityManager.close();
        }
    }

    private static String fieldName(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "email" -> "email";
            case "firstname" -> "firstName";
            case "lastname" -> "lastName";
            default -> throw invalidStatement();
        };
    }

    private static IllegalArgumentException invalidStatement() {
        return new IllegalArgumentException(
                "Nhập SELECT u FROM User u, có thể thêm một điều kiện WHERE hoặc ORDER BY.");
    }
}
