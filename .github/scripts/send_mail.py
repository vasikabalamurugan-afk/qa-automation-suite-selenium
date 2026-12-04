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

    context = ssl.create_default_context()
    try:
        if port == 465:
            with smtplib.SMTP_SSL(server, port, context=context, timeout=30) as smtp:
                smtp.login(user, password)
                smtp.send_message(msg)
        else:
            with smtplib.SMTP(server, port, timeout=30) as smtp:
                smtp.starttls(context=context)
                smtp.login(user, password)
                smtp.send_message(msg)
    except Exception as exc:  # noqa: BLE001
        print(f"::error::Could not send email: {exc}")
        return 1

    print(f"Email sent to {', '.join(recipients)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())