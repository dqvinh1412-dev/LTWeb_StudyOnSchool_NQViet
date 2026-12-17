package murach.util;

import murach.business.User;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Properties;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public final class MailUtil {
    private MailUtil() {
    }

    public static void sendWelcomeEmail(User user) throws MessagingException {
        MailConfig config = MailConfig.fromEnvironment();
        Properties properties = new Properties();
        String prefix = "mail." + config.protocol() + ".";
        properties.put("mail.transport.protocol", config.protocol());
        properties.put(prefix + "host", config.host());
        properties.put(prefix + "port", Integer.toString(config.port()));
        properties.put(prefix + "auth", Boolean.toString(config.authenticated()));
        properties.put(prefix + "connectiontimeout", "10000");
        properties.put(prefix + "timeout", "10000");
        properties.put(prefix + "writetimeout", "10000");
        if ("smtp".equals(config.protocol())) {
            properties.put(prefix + "starttls.enable", Boolean.toString(config.startTls()));
            properties.put(prefix + "starttls.required", Boolean.toString(config.startTls()));
        } else {
            properties.put(prefix + "ssl.enable", "true");
        }
        Session session = Session.getInstance(properties);

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(config.fromAddress()));
        message.setRecipient(Message.RecipientType.TO,
                new InternetAddress(user.getEmail()));
        message.setSubject("Chào mừng bạn đến với danh sách email", StandardCharsets.UTF_8.name());
        message.setText(welcomeBody(user.getFirstName()), StandardCharsets.UTF_8.name());

        Transport transport = session.getTransport(config.protocol());
        try {
            if (config.authenticated()) {
                transport.connect(config.host(), config.port(),
                        config.username(), config.password());
            } else {
                transport.connect(config.host(), config.port(), null, null);
            }
            transport.sendMessage(message, message.getAllRecipients());
        } finally {
            if (transport.isConnected()) {
                transport.close();
            }
        }
    }

    private static String welcomeBody(String firstName) {
        String safeFirstName = firstName == null
                ? "bạn" : firstName.replaceAll("[\\r\\n\\t]+", " ").trim();
        if (safeFirstName.isEmpty()) {
            safeFirstName = "bạn";
        }
        return "Chào " + safeFirstName + ",\n\n"
                + "Cảm ơn bạn đã đăng ký nhận email từ StudyOnSchool.\n"
                + "Chúng tôi sẽ gửi cho bạn thông tin cập nhật và thông báo mới.\n\n"
                + "StudyOnSchool";
    }

    private record MailConfig(String protocol, String host, int port, String fromAddress,
                              String username, String password,
                              boolean startTls, boolean authenticated) {
        private static MailConfig fromEnvironment() {
            String protocol = environmentOrDefault("MAIL_PROTOCOL", "smtp")
                    .toLowerCase(Locale.ROOT);
            if (!"smtp".equals(protocol) && !"smtps".equals(protocol)) {
                throw new IllegalStateException("MAIL_PROTOCOL must be smtp or smtps.");
            }
            String host = required("MAIL_HOST");
            String from = required("MAIL_FROM");
            String username = optional("MAIL_USERNAME");
            String password = optional("MAIL_PASSWORD");
            if (username.isEmpty() != password.isEmpty()) {
                throw new IllegalStateException(
                        "MAIL_USERNAME and MAIL_PASSWORD must both be set or both be empty.");
            }

            int port;
            try {
                port = Integer.parseInt(environmentOrDefault("MAIL_PORT", "587"));
            } catch (NumberFormatException e) {
                throw new IllegalStateException("MAIL_PORT must be a valid port number.", e);
            }
            if (port < 1 || port > 65535) {
                throw new IllegalStateException("MAIL_PORT must be between 1 and 65535.");
            }

            boolean startTls = Boolean.parseBoolean(
                    environmentOrDefault("MAIL_STARTTLS", "true"));
            return new MailConfig(protocol, host, port, from, username, password,
                    startTls, !username.isEmpty());
        }

        private static String required(String name) {
            String value = optional(name);
            if (value.isEmpty()) {
                throw new IllegalStateException(name + " is not configured.");
            }
            return value;
        }

        private static String optional(String name) {
            String value = System.getenv(name);
            return value == null ? "" : value.trim();
        }

        private static String environmentOrDefault(String name, String defaultValue) {
            String value = System.getenv(name);
            return value == null || value.isBlank() ? defaultValue : value.trim();
        }
    }
}
