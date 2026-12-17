# SMTP configuration

The Email List sends a plain-text welcome message after the subscriber has been saved. SMTP settings come from environment variables; do not put credentials in Java source or commit them to this repository.

Required settings:

- `MAIL_HOST`: SMTP server hostname.
- `MAIL_FROM`: sender email address accepted by that server.

Optional settings:

- `MAIL_PROTOCOL`: `smtp` (default) or `smtps` for implicit TLS.
- `MAIL_PORT`: SMTP port; defaults to `587`.
- `MAIL_STARTTLS`: enable STARTTLS for `smtp`; defaults to `true`. Set to `false` only for a local SMTP server that does not use TLS. `smtps` uses implicit TLS instead.
- `MAIL_USERNAME` and `MAIL_PASSWORD`: set both when the server requires authentication; leave both unset for a local unauthenticated SMTP server.

For a local SMTP server, use `MAIL_PROTOCOL=smtp`, `MAIL_HOST=localhost`, `MAIL_PORT=25`, and `MAIL_STARTTLS=false`. For a remote server, use the host, port, protocol, and credentials provided by that mail service.

If mail settings are absent or the SMTP server rejects the message, the subscriber record remains saved. The application logs the mail error and the confirmation page reports that the welcome message was not sent.
