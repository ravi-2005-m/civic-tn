package com.civictn.platform.notification.template;

/**
 * Static HTML email body templates for Civic TN outbound mail.
 * All bodies are simple, inline-styled, mobile-safe HTML — no external resources.
 */
public final class EmailTemplates {

    private EmailTemplates() {}

    private static final String WRAPPER = """
            <html><body style="font-family:Arial,sans-serif;color:#222;line-height:1.5;">
            <div style="max-width:560px;margin:0 auto;padding:24px;">
            %s
            <hr style="border:none;border-top:1px solid #eee;margin-top:32px;"/>
            <p style="font-size:12px;color:#888;">Civic TN — Tamil Nadu civic engagement platform.</p>
            </div>
            </body></html>
            """;

    public static String otp(String otpCode) {
        String inner = """
                <h2>Your Civic TN verification code</h2>
                <p>Your one-time code: <strong style="font-size:20px;letter-spacing:2px;">%s</strong>.</p>
                <p>Expires in 10 minutes. If you did not request this code, you can ignore this email.</p>
                """.formatted(otpCode);
        return WRAPPER.formatted(inner);
    }

    public static String postStatusUpdate(String postTitle, String newStatus, Long postId, String frontendBaseUrl) {
        String link = frontendBaseUrl + "/posts/" + postId;
        String inner = """
                <h2>Status update on your Civic TN post</h2>
                <p>Your post <strong>%s</strong> has a new status: <strong>%s</strong>.</p>
                <p><a href="%s" style="display:inline-block;background:#0a5;color:#fff;padding:10px 16px;text-decoration:none;border-radius:4px;">View post</a></p>
                <p style="color:#666;font-size:13px;">Or open this link: %s</p>
                """.formatted(escape(postTitle), escape(newStatus), link, link);
        return WRAPPER.formatted(inner);
    }

    public static String welcome(String name) {
        String inner = """
                <h2>Welcome to Civic TN, %s!</h2>
                <p>Your account is ready. You can now post grievances and appreciations for your constituency, upvote others, and follow MLA responses.</p>
                <p>Civic TN exists to make Tamil Nadu's civic life more transparent — thank you for joining.</p>
                """.formatted(escape(name == null || name.isBlank() ? "neighbour" : name));
        return WRAPPER.formatted(inner);
    }

    public static String passwordReset(String name, String resetUrl) {
        String safeName = escape(name == null || name.isBlank() ? "neighbour" : name);
        String inner = """
                <h2>Reset your Civic TN password</h2>
                <p>Hi %s,</p>
                <p>We received a request to reset the password on your Civic TN account. Click the button below to choose a new password:</p>
                <p style="text-align:center;margin:24px 0;">
                  <a href="%s" style="display:inline-block;background:#0a5;color:#fff;padding:12px 22px;text-decoration:none;border-radius:4px;font-weight:600;">Reset password</a>
                </p>
                <p style="color:#666;font-size:13px;">This link expires in 30 minutes. If you didn't request a password reset, you can safely ignore this email — your password will stay the same.</p>
                <p style="color:#666;font-size:13px;">If the button doesn't work, copy and paste this URL into your browser:</p>
                <p style="word-break:break-all;color:#444;font-size:12px;">%s</p>
                """.formatted(safeName, resetUrl, resetUrl);
        return WRAPPER.formatted(inner);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
