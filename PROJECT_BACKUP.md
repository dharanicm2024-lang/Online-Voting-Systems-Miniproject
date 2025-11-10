# Online Voting System - Project Backup

## Project Overview
Complete dockerized online voting system with modern web interface, H2 database, and comprehensive admin/voter functionality.

## Quick Start
```bash
cd c:\Onlinevotesystem\JavaFX-VotingSystem
docker-compose up --build -d
```
Access: http://localhost:3000

## Default Credentials
- Admin: `admin / admin123`
- Voters: Create through admin panel

## Features
- ✅ Admin Dashboard (manage candidates/voters)
- ✅ Voter Dashboard (cast votes)
- ✅ Pie Chart Results with Leading Party Analysis
- ✅ H2 Database with persistent storage
- ✅ Docker containerization
- ✅ Modern responsive web UI
- ✅ Candidate add/delete functionality
- ✅ One vote per user enforcement

## Tech Stack
- Spring Boot 3.1.5
- H2 Database
- Thymeleaf Templates
- Chart.js for visualizations
- Docker & Docker Compose
- Maven build system

## Project Structure
```
JavaFX-VotingSystem/
├── src/main/
│   ├── java/com/voting/
│   │   ├── VotingWebApplication.java
│   │   ├── controller/WebController.java
│   │   ├── database/DatabaseManager.java
│   │   ├── model/User.java, Candidate.java
│   │   └── util/SessionManager.java
│   └── resources/
│       ├── templates/ (HTML files)
│       ├── static/css/style.css
│       └── application.properties
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Database Schema
- Users: id, username, password, role, full_name, has_voted
- Candidates: id, name, party, description, vote_count

## Backup Date: 2025-11-10
## Status: Production Ready