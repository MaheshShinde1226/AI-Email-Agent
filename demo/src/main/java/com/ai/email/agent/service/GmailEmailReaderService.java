package com.ai.email.agent.service;

import jakarta.mail.*;
import jakarta.mail.search.FlagTerm;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Properties;

@Service
@RequiredArgsConstructor
public class GmailEmailReaderService {
    @Value("${spring.mail.imap.username}")
    private String username;

    @Value("${spring.mail.imap.password}")
    private String password;

    public List<Message> readUnreadEmails() throws Exception {
        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");

        Session session = Session.getDefaultInstance(props);
        Store store = session.getStore();
        store.connect("imap.gmail.com", username, password);

        Folder inbox = store.getFolder("INBOX");
        inbox.open(Folder.READ_WRITE);

        return Arrays.stream(inbox.search(new FlagTerm(
                new Flags(Flags.Flag.SEEN), false
        ))).toList();
    }
}
