package com.ai.email.agent.service;

import com.ai.email.agent.dto.EmailResponse;
import com.ai.email.agent.entity.EmailLog;
import com.ai.email.agent.repository.EmailLogRepository;
import jakarta.mail.BodyPart;
import jakarta.mail.Flags;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailAgentService {

    private final OpenAIService openAIService;
    private final EmailLogRepository repository;
    private final EscalationService escalationService;     // ✅ NEW
    private final GmailEmailReaderService gmailReader;

    private static final double CONFIDENCE_THRESHOLD = 0.6;

    /**
     * Manual / API-triggered processing (keeps existing API intact)
     */
    public EmailResponse processEmail(String emailBody) throws Exception {

        // 1️⃣ Detect Language
        String language = detectLanguage(emailBody);

        // 2️⃣ Detect Intent
        String intent = detectIntent(emailBody);

        // 3️⃣ Generate Reply (language aware)
        String reply = generateReply(emailBody, language);

        // 4️⃣ Confidence Scoring
        double confidence = calculateConfidence(emailBody, reply);

        // 5️⃣ Persist Email Log
        EmailLog log = buildEmailLog(
                emailBody,
                intent,
                reply,
                confidence,
                language
        );
        repository.save(log);

        // 6️⃣ Escalation or Auto-send
        if (confidence >= CONFIDENCE_THRESHOLD) {
            // SMTP send can be optional here
            // emailSenderService.sendReply(to, subject, reply);
            log.setStatus("SENT");
        } else {
            escalationService.escalate(log);
            log.setStatus("ESCALATED");
        }

        repository.save(log);

        return new EmailResponse(intent, reply);
    }

    /* ---------------- PRIVATE AI METHODS ---------------- */

    private String detectLanguage(String emailBody) throws Exception {
        String prompt = """
                Detect the language of the following email.
                Reply only with language code (en, hi, mr, fr).

                Email:
                %s
                """.formatted(emailBody);

        return openAIService.ask(prompt).trim();
    }

    private String detectIntent(String emailBody) throws Exception {
        String prompt = """
                Classify the intent of this email:
                %s
                Reply with one word.
                """.formatted(emailBody);

        return openAIService.ask(prompt).trim();
    }

    private String generateReply(String emailBody, String language) throws Exception {
        String prompt = """
                You are a professional email assistant.

                Email:
                %s

                Reply in language: %s
                Write a polite, concise business response.
                """.formatted(emailBody, language);

        return openAIService.ask(prompt);
    }

    private double calculateConfidence(String emailBody, String reply) throws Exception {
        String prompt = """
                Rate how confident this reply is for the email below.
                Reply only with a number between 0 and 1.

                Email:
                %s

                Reply:
                %s
                """.formatted(emailBody, reply);

        return Double.parseDouble(openAIService.ask(prompt).trim());
    }

    private EmailLog buildEmailLog(
            String body,
            String intent,
            String reply,
            double confidence,
            String language
    ) {
        EmailLog log = new EmailLog();
        log.setEmailBody(body);
        log.setIntent(intent);
        log.setAiReply(reply);
        log.setConfidenceScore(confidence);
        log.setLanguage(language);
        log.setStatus("PROCESSING");
        return log;
    }

    public void processIncomingEmails() {

        List<Message> messages;

        try {
            messages = gmailReader.readUnreadEmails();
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        for (Message message : messages) {
            try {
                String body = extractEmailBody(message);

                // 🔁 Delegate to existing logic
                processEmail(body);

                // mark email as SEEN
                message.setFlag(Flags.Flag.SEEN, true);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private String extractEmailBody(Message message) throws Exception {

        if (message.isMimeType("text/plain")) {
            return message.getContent().toString();
        }

        if (message.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) message.getContent();
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart part = multipart.getBodyPart(i);
                if (part.isMimeType("text/plain")) {
                    return part.getContent().toString();
                }
            }
        }
        return "";
    }
}
