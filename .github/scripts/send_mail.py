#!/usr/bin/env python3
"""Send a plain-text notification email using SMTP settings from environment variables."""
import os
import smtplib
import ssl
import sys
from email.message import EmailMessage


def env(name, default=""):
    return os.environ.get(name, default).strip()


def clean_password(server, password):
    # Gmail app passwords never contain spaces. Google shows them in groups of four, and
    # copying them can bring along spaces (even non-breaking ones), so strip all whitespace.
    if server.lower().endswith("gmail.com"):
        return "".join(password.split())
    return password


def authenticate(smtp, user, password):
    """One explicit login attempt. (smtplib.login() retries other mechanisms on the same
    connection, which can hide a rejected password behind 'connection unexpectedly closed'.)"""
    smtp.ehlo_or_helo_if_needed()
    mechanisms = smtp.esmtp_features.get("auth", "").upper().split()
    smtp.user, smtp.password = user, password
    if "PLAIN" in mechanisms:
        smtp.auth("PLAIN", smtp.auth_plain, initial_response_ok=True)
    elif "LOGIN" in mechanisms:
        smtp.auth("LOGIN", smtp.auth_login)
    else:
        raise smtplib.SMTPNotSupportedError("the server offers neither PLAIN nor LOGIN authentication")


def main():
    server = env("SMTP_SERVER")
    port = int(env("SMTP_PORT") or "587")
    user = env("SMTP_USERNAME")
    password = clean_password(server, env("SMTP_PASSWORD"))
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
    use_ssl = port == 465
    step = "connecting"
    smtp = None

    print(f"Step 1/4: connecting on port {port} using {'SSL' if use_ssl else 'STARTTLS'}...")
    try:
        # Host and port go into the constructor so smtplib knows the server name for TLS
        # certificate checking (calling connect() later leaves it empty and STARTTLS fails).
        if use_ssl:
            smtp = smtplib.SMTP_SSL(server, port, context=context, timeout=30)
        else:
            smtp = smtplib.SMTP(server, port, timeout=30)
        smtp.set_debuglevel(1)   # shows the server's replies; switched off before login

        if not use_ssl:
            step = "negotiating STARTTLS"
            print("Step 2/4: negotiating STARTTLS...")
            smtp.ehlo()
            smtp.starttls(context=context)
            smtp.ehlo()

        smtp.set_debuglevel(0)   # never print the login exchange: it contains the credentials
        step = "logging in"
        print("Step 3/4: logging in...")
        authenticate(smtp, user, password)

        step = "sending the message"
        print("Step 4/4: sending the message...")
        smtp.send_message(msg)
    except smtplib.SMTPAuthenticationError as exc:
        reply = exc.smtp_error.decode(errors="replace") if isinstance(exc.smtp_error, bytes) else exc.smtp_error
        print(f"::error::Login rejected by the mail server (code {exc.smtp_code}): {reply}")
        print("::error::For Gmail use an App Password (needs 2-Step Verification) and make sure "
              "SMTP_USERNAME is the full email address of the same account.")
        return 1
    except UnicodeEncodeError:
        print("::error::The username or password contains a non-ASCII character "
              "(often a non-breaking space copied from a web page). Re-type the secret.")
        return 1
    except smtplib.SMTPServerDisconnected as exc:
        print(f"::error::The server closed the connection while {step} ({exc}).")
        return 1
    except (OSError, smtplib.SMTPException, ValueError) as exc:
        print(f"::error::Failed while {step}: {type(exc).__name__}: {exc}")
        return 1
    finally:
        if smtp is not None:
            try:
                smtp.quit()
            except Exception:  # noqa: BLE001
                pass

    print(f"Email sent to {', '.join(recipients)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())