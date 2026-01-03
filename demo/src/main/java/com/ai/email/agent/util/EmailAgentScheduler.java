package com.ai.email.agent.util;

import com.ai.email.agent.service.EmailAgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
@RequiredArgsConstructor
public class EmailAgentScheduler {
    private final EmailAgentService agentService;

    @Scheduled(fixedDelay = 60000)
    public void runAgent() {
        agentService.processIncomingEmails();
    }
}
