package com.ai.email.agent.service;

import com.ai.email.agent.entity.EmailLog;
import org.springframework.stereotype.Service;

@Service
public class EscalationService {
    public void escalate(EmailLog log) {
        // future options:
        // - notify support team
        // - push to dashboard
        // - send Slack alert
        System.out.println("Escalating email ID: " + log.getId());
    }
}
