package com.ai.email.agent.controller;

import com.ai.email.agent.dto.EmailRequest;
import com.ai.email.agent.dto.EmailResponse;
import com.ai.email.agent.service.EmailAgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/email")
@RequiredArgsConstructor
public class EmailController {
    private final EmailAgentService service;

    @PostMapping("/analyze")
    public EmailResponse analyze(@RequestBody EmailRequest request) throws Exception {
        return service.processEmail(request.getEmailBody());
    }
}
