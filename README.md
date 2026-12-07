# Recruitment Platform

A Java EE web application that connects **companies** and **candidates**: companies publish job offers, candidates apply, and the platform ranks applications with a skill-based matching score.

## Features

- **Three roles**: administrator, candidate and company, each with its own dashboard
- **Authentication**: registration, login and logout, with an activation email sent on sign-up
- **Companies**: create and edit job offers, see the candidates who applied
- **Candidates**: manage their profile and documents, browse offers and apply
- **Matching**: each application gets a score (0 to 100) equal to the share of the offer's required skills that the candidate has
- **Admin**: overview dashboard of the platform

## Tech stack

- Jakarta EE 10: Servlets, JSP, JSTL
- JPA with Hibernate 6
- MySQL
- Jakarta Mail (SMTP)
- Maven, packaged as a `.war`

## Getting started

### Requirements

- JDK 17+
- Maven
- MySQL running on `localhost:3306` (user `root`, empty password by default)
- A Jakarta EE 10 compatible server, such as Tomcat 10.1+ or GlassFish 7

The database `recrutement_db` and its tables are created automatically on first start. Connection settings are in `src/main/resources/META-INF/persistence.xml`.

### Email configuration

Activation emails are sent through Gmail SMTP. Copy `.env.example` to `.env` and fill in the sending address and a [Gmail app password](https://support.google.com/accounts/answer/185833):

```env
SMTP_USERNAME=your.address@gmail.com
SMTP_PASSWORD=your-gmail-app-password
```

`.env` is ignored by git. The same variables can also be set as environment variables.

### Build and deploy

```bash
mvn package
```

Deploy `target/ProjetRecrutment.war` to your server, then open `http://localhost:8080/ProjetRecrutment/`.

## Project structure

```text
src/main/java/
├── *Servlet.java        controllers (auth, admin, candidate, company, applications)
├── User, Candidate, Entreprise, JobOffer, Application, ...   JPA entities
├── MatchingService.java skill-based matching score
└── EmailService.java    activation emails
src/main/webapp/
├── index.jsp, login.jsp, register.jsp
└── views/{admin,candidate,entreprise}/   role-specific pages
```
