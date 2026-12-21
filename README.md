# qteste-integra-backend

Backend do site QTeste Integra, dividido em três microsserviços independentes, cada um com seu banco PostgreSQL:

- **usuario-service** (porta 8081): cadastro de leads vindos do site, com aceite da LGPD.
- **agendamento-service** (porta 8082): agenda com horários livres, reuniões por Teams ou WhatsApp e confirmação automática.
- **pagamento-service** (porta 8083): cobrança e recebimento de webhooks do provedor de pagamento.

Tecnologias: Java, Spring Boot, Gradle, PostgreSQL, Docker Compose e documentação com Swagger.
