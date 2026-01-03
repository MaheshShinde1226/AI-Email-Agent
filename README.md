# 🤖 AI Email Reply Assistant (Java + Spring Boot)

An **AI-powered Email Reply Assistant** built using **Java 17, Spring Boot, OpenAI API, and PostgreSQL**, which automatically reads emails, analyzes intent and language, generates professional replies, and handles escalation using confidence scoring.

---

## ✨ Features

- 📥 Read unread emails from **Gmail (IMAP)**
- 🧠 Analyze email using **OpenAI (Responses API)**
- 🌍 Detect email language automatically
- ✍️ Generate professional, context-aware replies
- 📊 Confidence scoring & escalation handling
- ✉️ Auto-reply using **Gmail SMTP**
- ⏱️ Scheduler-based autonomous processing
- 🐘 PostgreSQL persistence (Docker-based)

---

## 🛠️ Tech Stack

- **Java 17**
- **Spring Boot 3**
- **OpenAI API (Responses API)**
- **PostgreSQL (Docker)**
- **Gmail IMAP & SMTP**
- **OkHttp + Jackson**
- **Spring Scheduler**

---

## 🏗️ High-Level Architecture
Gmail Inbox (IMAP)
↓
Email Scheduler
↓
AI Agent Service
↓
OpenAI (Language, Intent, Reply, Confidence)
↓
Auto Reply (SMTP) / Escalation
↓
PostgreSQL

---

## ⚙️ Configuration
Environment Variables
```bash
OPENAI_API_KEY=your_openai_api_key

Database (Docker)
docker compose up -d

▶️ Run the Application
mvn clean spring-boot:run

---

The scheduler will automatically process unread emails at fixed intervals.

## 📌 Resume Highlight
Built an AI-powered Email Reply Assistant using Java and Spring Boot that autonomously processes Gmail emails, generates multilingual replies using OpenAI, applies confidence-based escalation, and persists data in PostgreSQL.

---

## 🚀 Future Enhancements
- Retry & exponential backoff
- Local LLM support (Ollama)
- Admin dashboard
- Kafka-based event processing
- HTML email templates

---

## 👤 Author
Mahesh Shinde
Java Backend Developer
