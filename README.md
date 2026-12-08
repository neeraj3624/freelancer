# AI-Lance - AI-Powered Freelance Marketplace

A sophisticated full-stack web application that connects clients with top-tier AI developers through an intelligent matching system powered by Groq and Gemini AI models. The platform features AI-driven interviews, secure escrow management, and real-time notifications.

## 📋 Table of Contents

- [Project Overview](#project-overview)
- [Tech Stack](#tech-stack)
- [System Architecture](#system-architecture)
- [Core Features](#core-features)
- [User Roles](#user-roles)
- [Database Schema](#database-schema)
- [API Endpoints](#api-endpoints)
- [Setup & Installation](#setup--installation)
- [Environment Variables](#environment-variables)
- [Running the Application](#running-the-application)
- [Development](#development)
- [Deployment](#deployment)

---

## Project Overview

AI-Lance is an intelligent freelance marketplace that:

- **AI-Powered Matching**: Uses Groq and Gemini AI to analyze project requirements and match with the most qualified developers
- **Automated Interviews**: Conducts technical interviews using AI models to evaluate candidate skills
- **Secure Escrow**: Manages payments through a secure, milestone-based system
- **Real-time Notifications**: Keeps users informed about application status, interview requests, and project updates
- **Portfolio Verification**: Validates developer skills through GitHub integration and project history

### Target Users

- **Clients**: Companies and individuals looking to hire AI/ML developers for specialized projects
- **Developers**: AI engineers and developers seeking high-quality freelance opportunities
- **Admins**: Platform administrators managing users and projects

### Core Capabilities

- Role-based access control (Client, Developer, Admin)
- AI-driven project requirement parsing
- Automated technical interview generation and evaluation
- Real-time notification system
- Project lifecycle management (Open → In Progress → Completed)
- Application workflow with interview scheduling
- Skill-based matching algorithm

---

## Tech Stack

### Backend

| Technology | Purpose |
|------------|---------|
| Spring Boot 3.4.4 | Java web framework |
| Spring Data JPA | ORM for database operations |
| Spring Security | Authentication and authorization |
| Thymeleaf | Server-side templating |
| MySQL | Primary relational database |
| Lombok | Code generation |
| Groq API | Cloud LLM for interviews |
| Gemini API | Google's AI for content generation |

### Frontend

| Technology | Purpose |
|------------|---------|
| Tailwind CSS | Utility-first styling |
| Font Awesome | Icon library |
| Vanilla JavaScript | Client-side interactivity |

---

## System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        Frontend (Thymeleaf)                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │   Client UI  │  │ Developer UI │  │  Admin UI    │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      Spring Boot Backend                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │  Controllers │  │   Services   │  │  Repositories│          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │  Security    │  │   AI Service │  │ Notifications│          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
└─────────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│     MySQL DB    │  │   Groq API      │  │   Gemini API    │
│  (Core Data)    │  │  (LLM Engine)   │  │  (LLM Engine)   │
└─────────────────┘  └─────────────────┘  └─────────────────┘
```

### Request Lifecycle

1. User interacts with Thymeleaf templates
2. Requests sent to Spring Boot backend
3. Controllers route to appropriate services
4. Services interact with repositories for data operations
5. AI services call external APIs (Groq, Gemini)
6. Responses returned to frontend templates

---

## Core Features

### 1. Authentication & Authorization

- User registration with role selection (Client/Developer)
- Secure login with BCrypt password hashing
- Role-based access control
- Session management with Spring Security

### 2. Project Management (Clients)

- Create projects with detailed requirements
- Add skills required for the project
- Set budget and deadline
- View and manage applicants
- Request AI interviews for candidates
- Accept/reject applications with feedback

### 3. Job Applications (Developers)

- Browse open projects
- Submit applications with proposals
- Bid amounts and technical approach
- View application status
- Take AI interviews when requested
- Track interview scores and feedback

### 4. AI Interview System

- Automatic question generation based on project skills
- Groq-powered evaluation of candidate answers
- Final score calculation from multiple responses
- Feedback generation for candidates

### 5. Notification System

- Real-time notifications for:
  - Interview requests
  - Application status changes
  - Project updates
- Read/unread tracking
- Notification feed for developers

### 6. Profile Management

- User profile creation and editing
- Skill selection and management
- GitHub URL integration
- Bio and contact information

---

## User Roles

### Client

- Create and manage projects
- Review applications
- Request AI interviews
- Accept/reject developers
- View developer profiles and completed projects

### Developer

- Browse available projects
- Apply to projects with proposals
- Take AI interviews
- View interview scores and feedback
- Manage profile and skills
- Track application status

### Admin

- Platform oversight
- User management
- System configuration

---

## Database Schema

### Main Tables

#### users

| Column | Type | Description |
|--------|------|-------------|
| id | BIGINT | Primary key |
| name | VARCHAR | Full name |
| email | VARCHAR | Unique email |
| password | VARCHAR | BCrypt hashed password |
| role | ENUM | CLIENT, DEVELOPER, ADMIN |
| first_name | VARCHAR | User's first name |
| last_name | VARCHAR | User's last name |
| phone | VARCHAR | Contact number |
| address | VARCHAR | Physical address |
| bio | TEXT | User biography |
| github_url | VARCHAR | GitHub profile URL |

#### projects

| Column | Type | Description |
|--------|------|-------------|
| id | BIGINT | Primary key |
| title | VARCHAR | Project title |
| description | TEXT | Detailed project description |
| github_repo | VARCHAR | Repository URL |
| live_url | VARCHAR | Live demo URL |
| owner_id | BIGINT | Foreign key to users |
| assigned_to | BIGINT | Foreign key to assigned developer |
| deadline | DATE | Project deadline |
| status | ENUM | OPEN, IN_PROGRESS, COMPLETED, CANCELLED |
| budget | DOUBLE | Project budget |

#### skills

| Column | Type | Description |
|--------|------|-------------|
| id | BIGINT | Primary key |
| name | VARCHAR | Skill name (unique) |
| category_id | BIGINT | Foreign key to categories |
| approved | BOOLEAN | Visibility flag |

#### job_applications

| Column | Type | Description |
|--------|------|-------------|
| id | BIGINT | Primary key |
| project_id | BIGINT | Foreign key to projects |
| freelancer_id | BIGINT | Foreign key to users |
| proposal | TEXT | Cover letter |
| bid_amount | DOUBLE | Proposed budget |
| applied_at | TIMESTAMP | Application timestamp |
| status | ENUM | PENDING, INTERVIEW_PENDING, INTERVIEW_COMPLETED, ACCEPTED, REJECTED |
| estimated_days | INTEGER | Project duration estimate |
| technical_approach | TEXT | Implementation plan |
| milestones | TEXT | Phase breakdown |
| portfolio_link | VARCHAR | Relevant portfolio link |
| interview_score | DOUBLE | Final interview score |
| feedback | VARCHAR(1000) | Interview feedback |

#### notifications

| Column | Type | Description |
|--------|------|-------------|
| id | BIGINT | Primary key |
| recipient_id | BIGINT | Foreign key to users |
| message | VARCHAR | Notification message |
| link | VARCHAR | Redirect URL |
| is_read | BOOLEAN | Read status |
| created_at | TIMESTAMP | Creation timestamp |
| job_application_id | BIGINT | Foreign key to applications |
| status_snapshot | ENUM | Application status at notification time |

---

## API Endpoints

### Authentication

```
GET  /register              - Show registration page
POST /register              - Register new user
GET  /login                 - Show login page
POST /login                 - Process login
GET  /logout                - Logout user
```

### Client Endpoints

```
GET  /client/dashboard                    - Client dashboard
GET  /client/profile                      - View profile
POST /client/profile/update               - Update profile
GET  /client/project/create               - Create project page
POST /client/project/create               - Save new project
GET  /client/projects                     - List projects
GET  /client/project/edit/{id}            - Edit project page
GET  /client/project/delete/{id}          - Delete project
GET  /client/project/applicants           - View applicants
GET  /client/project/applicants/{id}      - View applicants for project
GET  /client/application/action/{id}      - Action page for application
POST /client/application/action/{id}      - Take action on application
GET  /client/projects/{id}                - Project details
POST /client/project/applicants/request-interview/{id} - Request interview
GET  /client/freelancer-profile/{id}      - View developer profile
```

### Developer Endpoints

```
GET  /freelancer/dashboard                - Developer dashboard
GET  /freelancer/profile                  - View profile
POST /freelancer/profile/update           - Update profile
GET  /freelancer/projects                 - Browse projects
GET  /freelancer/apply/{id}               - Apply to project page
POST /freelancer/apply/submit             - Submit application
GET  /freelancer/applications             - My applications
GET  /freelancer/projects/{id}            - Project details
GET  /freelancer/notifications            - Notification feed
GET  /freelancer/pre-interview/{id}       - Interview instructions
```

### Admin Endpoints

```
GET  /admin/dashboard                     - Admin dashboard
```

---

## Setup & Installation

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Node.js 18+ (for frontend development)
- Groq API key
- Gemini API key

### Installation Steps

1. **Clone the repository**

```bash
git clone <repository-url>
cd ai-freelancing-detector
```

2. **Configure MySQL**

```sql
CREATE DATABASE a;
```

3. **Set up environment variables**

Create a `.env` file in the root directory:

```env
GROK_API_KEY=your_groq_api_key_here
GEMINI_API_KEY=your_gemini_api_key_here
```

4. **Update database configuration**

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/a
spring.datasource.username=your_username
spring.datasource.password=your_password
```

5. **Build and run**

```bash
mvn spring-boot:run
```

6. **Access the application**

```
http://localhost:8080/freelancing
```

---

## Environment Variables

### Required

```env
# AI API Keys
grok.api.key=your_groq_api_key
gemini.api.key=your_gemini_api_key

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/a
spring.datasource.username=root
spring.datasource.password=your_password
```

### Optional

```env
# Server configuration
server.port=8080
server.servlet.context-path=/freelancing

# File upload limits
spring.servlet.multipart.max-file-size=10MB
```

---

## Running the Application

### Development Mode

```bash
# Terminal 1: Start the application
mvn spring-boot:run

# Access at:
# http://localhost:8080/freelancing
```

### Production Build

```bash
mvn clean package
java -jar target/ai-freelancing-detector-0.0.1-SNAPSHOT.jar
```

---

## Development

### Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── freelancer/
│   │           └── ai_freelancing_detector/
│   │               ├── AiFreelancingDetectorApplication.java
│   │               ├── config/
│   │               │   └── WebSecurityConfig.java
│   │               ├── controller/
│   │               │   ├── AdminController.java
│   │               │   ├── AuthController.java
│   │               │   ├── ClientController.java
│   │               │   ├── DeveloperController.java
│   │               │   ├── IndexController.java
│   │               │   ├── InterviewController.java
│   │               │   └── SkillController.java
│   │               ├── entity/
│   │               │   ├── Category.java
│   │               │   ├── InterviewResponse.java
│   │               │   ├── JobApplication.java
│   │               │   ├── Notification.java
│   │               │   ├── Project.java
│   │               │   ├── Skill.java
│   │               │   └── User.java
│   │               ├── enums/
│   │               │   ├── ApplicationStatus.java
│   │               │   ├── ProjectPriority.java
│   │               │   ├── ProjectStatus.java
│   │               │   └── Role.java
│   │               ├── repository/
│   │               │   ├── ApplicationRepository.java
│   │               │   ├── InterviewResponseRepository.java
│   │               │   ├── NotificationRepository.java
│   │               │   ├── ProjectRepository.java
│   │               │   ├── SkillRepository.java
│   │               │   └── UserRepository.java
│   │               ├── security/
│   │               │   ├── CustomLoginSuccessHandler.java
│   │               │   ├── CustomUserDetails.java
│   │               │   ├── CustomUserDetailsService.java
│   │               │   └── SecurityUtil.java
│   │               ├── service/
│   │               │   ├── AiService.java
│   │               │   ├── GeminiService.java
│   │               │   ├── HuggingFaceService.java
│   │               │   ├── InterviewService.java
│   │               │   ├── JobApplicationService.java
│   │               │   ├── NotificationService.java
│   │               │   ├── ProjectService.java
│   │               │   ├── SkillService.java
│   │               │   └── UserService.java
│   │               └── advise/
│   │                   ├── GlobalUIController.java
│   │                   └── GlobalUserAdvice.java
│   └── resources/
│       ├── application.properties
│       ├── messages.properties
│       ├── static/
│       │   ├── images/
│       │   │   ├── security1.png
│       │   │   └── security2.png
│       │   └── js/
│       │       └── sidebar.js
│       └── templates/
│           ├── admin/
│           │   ├── dashboard.html
│           │   └── profile.html
│           ├── client/
│           │   ├── applicants.html
│           │   ├── application-action.html
│           │   ├── create-project.html
│           │   ├── dashboard.html
│           │   ├── profile.html
│           │   ├── project-applicants-list.html
│           │   ├── project-details.html
│           │   └── projects.html
│           ├── freelancer/
│           │   ├── developer-dashboard.html
│           │   ├── freelancer-profile.html
│           │   ├── my-applications.html
│           │   ├── notifications.html
│           │   ├── pre-interview.html
│           │   ├── show-all-projects.html
│           │   ├── show-specific-project-detail.html
│           │   ├── view-project-details.html
│           │   └── work-on-project.html
│           ├── fragments.html
│           ├── index.html
│           ├── login.html
│           ├── register.html
│           └── skill-form.html
```

### Adding New Features

1. Create entity class with JPA annotations
2. Create repository interface extending JpaRepository
3. Create service class with business logic
4. Create controller for API endpoints
5. Create Thymeleaf templates for UI
6. Update security configuration if needed

---

## Deployment

### Docker Deployment

Create a `Dockerfile`:

```dockerfile
FROM openjdk:17-jdk-slim
VOLUME /tmp
COPY target/ai-freelancing-detector-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

Build and run:

```bash
docker build -t ai-freelancing .
docker run -p 8080:8080 ai-freelancing
```

### Cloud Deployment

1. Build JAR: `mvn clean package`
2. Deploy to:
   - AWS EC2/ECS
   - Google Cloud Run
   - Azure App Service
   - Heroku

---

## Troubleshooting

### Common Issues

**Port already in use:**
```bash
# Find process using port 8080
lsof -i :8080
# Kill process
kill -9 <PID>
```

**Database connection failed:**
- Verify MySQL is running
- Check credentials in application.properties
- Ensure database `a` exists

**AI API errors:**
- Verify API keys are set correctly
- Check API quota and billing
- Test API endpoint independently

---

## Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open Pull Request

---

## License

This project is licensed under the MIT License.

---

## Support

For issues and questions:
- Check the documentation
- Review browser console for errors
- Verify all services are running
- Check environment variables are set

---

**AI-Lance** - Connecting visionary clients with top AI talent through intelligent matching. 🚀
#   f r e e l a n c e r  
 