package com.library.util;

import com.library.config.AppConfig;
import com.library.model.BorrowRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;

public class EmailUtil {
    private static final Logger logger = LoggerFactory.getLogger(EmailUtil.class);
    private static final AppConfig config = AppConfig.getInstance();

    /**
     * Gửi email nhắc trả sách
     */
    public static boolean sendReturnReminder(String toEmail, String userName,
                                             String bookTitle, java.time.LocalDate dueDate) {
        String subject = "Nhắc nhở: Sắp đến hạn trả sách";
        String content = String.format("""
            <h3>Nhắc nhở trả sách</h3>
            <p>Xin chào %s,</p>
            <p>Sách <strong>%s</strong> của bạn sẽ đến hạn trả vào ngày <strong>%s</strong>.</p>
            <p>Vui lòng trả sách đúng hạn để tránh phí phạt.</p>
            <p>Trân trọng,<br>Thư viện</p>
            """, userName, bookTitle, dueDate);

        return sendEmail(toEmail, subject, content);
    }

    /**
     * Gửi email thông báo quá hạn
     */
    public static boolean sendOverdueNotification(String toEmail, String userName,
                                                  String bookTitle, java.time.LocalDate dueDate,
                                                  long daysOverdue) {
        String subject = "Cảnh báo: Sách quá hạn trả";
        String content = String.format("""
            <h3>Sách quá hạn trả</h3>
            <p>Xin chào %s,</p>
            <p>Sách <strong>%s</strong> đã quá hạn trả từ ngày <strong>%s</strong> (%d ngày).</p>
            <p>Vui lòng trả sách ngay để tránh phí phạt tăng thêm.</p>
            <p>Trân trọng,<br>Thư viện</p>
            """, userName, bookTitle, dueDate, daysOverdue);

        return sendEmail(toEmail, subject, content);
    }

    /**
     * Gửi email xác nhận mượn sách
     */
    public static boolean sendBorrowConfirmation(String toEmail, String userName,
                                                 String bookTitle, String author,
                                                 java.time.LocalDate borrowDate,
                                                 java.time.LocalDate dueDate) {
        String subject = "Xác nhận mượn sách thành công";
        String content = String.format("""
            <h3>Xác nhận mượn sách</h3>
            <p>Xin chào %s,</p>
            <p>Bạn đã mượn sách thành công:</p>
            <ul>
                <li><strong>Tên sách:</strong> %s</li>
                <li><strong>Tác giả:</strong> %s</li>
                <li><strong>Ngày mượn:</strong> %s</li>
                <li><strong>Hạn trả:</strong> %s</li>
            </ul>
            <p>Vui lòng trả sách đúng hạn.</p>
            <p>Trân trọng,<br>Thư viện</p>
            """, userName, bookTitle, author, borrowDate, dueDate);

        return sendEmail(toEmail, subject, content);
    }

    /**
     * Gửi email xác nhận trả sách
     */
    public static boolean sendReturnConfirmation(String toEmail, String userName,
                                                 String bookTitle,
                                                 java.math.BigDecimal fineAmount) {
        String subject = "Xác nhận trả sách";
        String fineInfo = "";
        if (fineAmount != null && fineAmount.doubleValue() > 0) {
            fineInfo = String.format("<p><strong>Phí trễ hạn:</strong> %s VNĐ</p>", fineAmount);
        }

        String content = String.format("""
            <h3>Trả sách thành công</h3>
            <p>Xin chào %s,</p>
            <p>Bạn đã trả sách <strong>%s</strong> thành công.</p>
            %s
            <p>Trân trọng,<br>Thư viện</p>
            """, userName, bookTitle, fineInfo);

        return sendEmail(toEmail, subject, content);
    }

    /**
     * Phương thức gửi email chung
     */
    private static boolean sendEmail(String to, String subject, String htmlContent) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.host", config.getProperty("email.smtp.host", "smtp.gmail.com"));
            props.put("mail.smtp.port", config.getProperty("email.smtp.port", "587"));
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");

            String username = config.getProperty("email.username");
            String password = config.getProperty("email.password");

            if (username == null || password == null ||
                    username.isEmpty() || password.isEmpty()) {
                logger.warn("Email configuration is not set. Skipping email sending.");
                return false;
            }

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setContent(htmlContent, "text/html; charset=UTF-8");

            Transport.send(message);
            logger.info("Email sent successfully to: {}", to);
            return true;

        } catch (MessagingException e) {
            logger.error("Error sending email to: " + to, e);
            return false;
        }
    }
}