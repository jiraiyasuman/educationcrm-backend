# EDLaunch Global staff onboarding

Only an authenticated administrator can send POST requests to
`/api/v1/admin/register` and `/api/v1/employee/register`.
The request accepts name, email, phoneno and optional city. It does not
accept a user-chosen password. The existing student registration and
initial administrator bootstrap still use the original RegisterRequest.

MemberProvisioningService creates a 43-character Base64URL password
using 32 random bytes from SecureRandom. AuthService validates it and
stores its BCrypt hash. No initial password is returned, displayed,
emailed, or logged. The account is committed before the Gmail send.

The response is HTTP 201 with id, name, email, role and emailSent.
emailSent=true means the Gmail API accepted the message, not that it
has reached the recipient's inbox. If the send fails or times out,
emailSent=false indicates delivery was not confirmed. The account is
still created; the member may request a password reset manually.
There is no persistent onboarding email retry queue in this patch.

## Setting the URL

Keep your existing private .env and credentials. Set:
```dotenv
PASSWORD_RESET_FRONTEND_URL=http://127.0.0.1:5500/templates/reset-password.html
```
For production use the public HTTPS frontend address instead.
GmailApiService resolves the sibling forgot-password.html page and adds
the role query parameter. The loopback URL only works on the same
computer running the frontend. No changes to migrations are required.

Use the currently configured Gmail OAuth variables
GOOGLE_MAIL_CLIENT_ID, GOOGLE_MAIL_CLIENT_SECRET,
GOOGLE_MAIL_REFRESH_TOKEN and GMAIL_SENDER. Do not put real values in Git.
Restart the backend after changing the environment.

## Tests
`mvnw.cmd -Dtest=MemberProvisioningServiceTest test` (Windows)
or `./mvnw -Dtest=MemberProvisioningServiceTest test` (Linux/macOS).
This test uses mocks, not a live database or Gmail account.
