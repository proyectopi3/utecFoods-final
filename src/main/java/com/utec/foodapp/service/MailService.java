package com.utec.foodapp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MailService {
    @Value("${resend.apiKey:}")
    private String apiKey;

    @Value("${mail.from:no-reply@utecfoods.local}")
    private String from;

    @Value("${mail.route.overrides:}")
    private String overrides;

    @Value("${mail.provider:resend}")
    private String provider;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public String resolveRecipient(String loginEmail) {
        Map<String, String> map = parseOverrides();
        return map.getOrDefault(loginEmail, loginEmail);
    }

    public String findLoginByDestination(String destinationEmail) {
        Map<String, String> map = parseOverrides();
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (destinationEmail != null && destinationEmail.equalsIgnoreCase(e.getValue())) {
                return e.getKey();
            }
        }
        return null;
    }

    private Map<String, String> parseOverrides() {
        Map<String, String> map = new HashMap<>();
        if (overrides == null || overrides.isBlank()) return map;
        System.out.println("[Mail] overrides=" + overrides);
        String[] pairs = overrides.split(",");
        for (String p : pairs) {
            String[] kv = p.split(":");
            if (kv.length == 2) {
                map.put(kv[0].trim(), kv[1].trim());
            }
        }
        return map;
    }

    private String resolveApiKey() {
        if (apiKey != null && !apiKey.isBlank()) return apiKey;
        String env = System.getenv("RESEND_API_KEY");
        return env == null ? "" : env;
    }

    public boolean sendPasswordReset(String toEmail, String subject, String html) {
        System.out.println("[Mail] provider=" + provider + " to=" + toEmail);
        if ("smtp".equalsIgnoreCase(provider)) {
            return sendSmtp(toEmail, subject, html);
        }
        return sendResend(toEmail, subject, html);
    }

    private boolean sendResend(String toEmail, String subject, String html) {
        String key = resolveApiKey();
        if (key.isBlank()) {
            System.out.println("[Mail] API key no configurada; no se envía correo");
            return false;
        }
        try {
            RestTemplate rt = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(key);
            Map<String, Object> body = new HashMap<>();
            body.put("from", from);
            body.put("to", List.of(toEmail));
            body.put("subject", subject);
            body.put("html", html);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> resp = rt.postForEntity("https://api.resend.com/emails", entity, String.class);
            boolean ok = resp.getStatusCode().is2xxSuccessful();
            String bodyStr = resp.getBody();
            System.out.println("[Mail] Resend status=" + resp.getStatusCodeValue() + (ok ? " OK" : " FAIL") + " body=" + (bodyStr == null ? "<null>" : bodyStr));
            return ok;
        } catch (Exception e) {
            System.out.println("[Mail] Error enviando correo: " + e.getMessage());
            return false;
        }
    }

    private boolean sendSmtp(String toEmail, String subject, String html) {
        try {
            if (mailSender == null) return false;
            jakarta.mail.internet.MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
            System.out.println("[Mail] SMTP enviado OK");
            return true;
        } catch (Exception e) {
            System.out.println("[Mail] SMTP error: " + e.getMessage());
            return false;
        }
    }
}