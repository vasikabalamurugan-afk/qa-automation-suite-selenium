#!/usr/bin/env python3
"""Send a plain-text notification email using SMTP settings from environment variables."""
import os
import smtplib
import ssl
import sys
from email.message import EmailMessage


def env(name, default=""):
    return os.environ.get(name, default).strip()


def main():
    server = env("SMTP_SERVER")
    port = int(env("SMTP_PORT") or "587")
    user = env("SMTP_USERNAME")
    password = env("SMTP_PASSWORD")
    recipients = [a.strip() for a in env("MAIL_TO").split(",") if a.strip()]
    sender = env("MAIL_FROM") or user

    if not (server and user and password and recipients):
        print("::warning::Email not configured (SMTP_SERVER / SMTP_USERNAME / "
              "SMTP_PASSWORD / MAIL_TO missing) - skipping notification.")
        return 0

    msg = EmailMessage()
    msg["Subject"] = env("MAIL_SUBJECT") or "QA pipeline notification"
    msg["From"] = sender
    msg["To"] = ", ".join(recipients)
    msg.set_content(os.environ.get("MAIL_BODY", ""))

    # Local debugging only: SMTP_DEBUG=1 prints the full conversation, which includes
    # base64-encoded credentials. Never enable it in CI.
    debug = 1 if env("SMTP_DEBUG") == "1" else 0

    mode = "SSL" if port == 465 else "STARTTLS"
    print(f"Connecting to the mail server on port {port} using {mode}...")
    context = ssl.create_default_context()
    try:
        if port == 465:
            with smtplib.SMTP_SSL(server, port, context=context, timeout=30) as smtp:
                smtp.set_debuglevel(debug)
                smtp.login(user, password)
                smtp.send_message(msg)
        else:
            with smtplib.SMTP(server, port, timeout=30) as smtp:
                smtp.set_debuglevel(debug)
                smtp.starttls(context=context)
                smtp.login(user, password)
                smtp.send_message(msg)
    except smtplib.SMTPAuthenticationError as exc:
        print(f"::error::Login rejected by the mail server (code {exc.smtp_code}). "
              "For Gmail use an App Password (needs 2-Step Verification), pasted without spaces, "
              "and SMTP_USERNAME must be the full email address.")
        return 1
    except smtplib.SMTPServerDisconnected as exc:
        print(f"::error::The server closed the connection ({exc}). Usually a wrong host/port pair: "
              "use an SMTP host (e.g. smtp.gmail.com, not imap) with port 587 (STARTTLS) or 465 (SSL), "
              "and make sure the secrets contain only the value, with no quotes or extra text.")
        return 1
    except (OSError, smtplib.SMTPException) as exc:
        print(f"::error::Could not send email: {type(exc).__name__}: {exc}")
        return 1

    print(f"Email sent to {', '.join(recipients)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())