# Smart Resume Analyzer – Backend Service

A Spring Boot backend service that analyzes resume data and returns structured insights including skill extraction, ATS score, skill match analysis, and improvement suggestions. Built as a backend-only REST API service simulating real-world recruitment platforms and HR automation tools.

---

## Tech Stack

| Technology | Purpose |
|---|---|
| **Java 17+** | Core programming language |
| **Spring Boot 3.2.5** | Backend framework |
| **Spring Data MongoDB** | Database interaction |
| **MongoDB** | NoSQL database for storing analyses |
| **Maven** | Build tool & dependency management |
| **Lombok** | Reduces boilerplate code |
| **Spring Validation** | Input validation |

---

## Project Structure

```
src/main/java/com/resumeanalyzer/
├── SmartResumeAnalyzerApplication.java       # Entry point
├── controller/
│   ├── ResumeController.java                 # POST /analyze-resume, GET /resume/*
│   ├── JobMatchController.java               # POST /compare-job-description
│   └── HealthController.java                 # GET /health
├── service/
│   ├── ResumeAnalysisService.java            # Orchestrator service
│   ├── ResumeParserService.java              # Skill/experience/education/project extraction
│   ├── ATSScoringService.java                # ATS score calculation (0-100)
│   ├── SkillMatchService.java                # Resume vs JD skill matching
│   ├── SuggestionService.java                # Improvement suggestions
│   └── JobMatchService.java                  # Job description comparison
├── model/
│   ├── request/
│   │   ├── ResumeRequest.java                # Input for /analyze-resume
│   │   └── JobMatchRequest.java              # Input for /compare-job-description
│   ├── response/
│   │   ├── ResumeAnalysisResponse.java       # Full analysis output
│   │   ├── JobMatchResponse.java             # Job match output
│   │   ├── ATSScoreBreakdown.java            # ATS score details
│   │   ├── SkillMatchResult.java             # Match/missing skills
│   │   └── ErrorResponse.java                # Error format
│   └── entity/
│       ├── ResumeAnalysis.java               # MongoDB: resume_analyses collection
│       └── JobMatch.java                     # MongoDB: job_matches collection
├── repository/
│   ├── ResumeAnalysisRepository.java
│   └── JobMatchRepository.java
├── exception/
│   ├── GlobalExceptionHandler.java           # @ControllerAdvice
│   └── ResumeNotFoundException.java
└── config/
    └── SkillsConfig.java                     # 150+ skill dictionary
```

---

## API Documentation

### 1. `POST /api/analyze-resume`

Analyze resume text and return extracted data, ATS score, and suggestions.

**Request Body:**
```json
{
  "resumeText": "I am a Java developer with 3 years of experience. Skills: Java, Spring Boot, MongoDB, REST APIs, Docker. Education: B.Tech in Computer Science. Projects: E-commerce platform.",
  "jobDescription": "Looking for Java, Spring Boot, Docker, AWS experience."
}
```
> `jobDescription` is **optional**. If provided, skill matching will be included.

**Response (200 OK):**
```json
{
  "id": "698b55d5b99c247847bc9fe0",
  "extractedSkills": ["Java", "Spring Boot", "MongoDB", "REST API", "Docker"],
  "experience": "3 years of experience",
  "education": ["B.Tech in Computer Science"],
  "projects": ["E-commerce platform"],
  "atsScore": 88,
  "atsBreakdown": {
    "skillRelevanceScore": 40.0,
    "sectionCompletenessScore": 30.0,
    "keywordDensityScore": 12.0,
    "resumeDepthScore": 6.0,
    "totalScore": 88
  },
  "skillMatchResult": {
    "matchedSkills": ["Java", "Spring Boot", "Docker"],
    "missingSkills": ["AWS"],
    "matchPercentage": 75.0
  },
  "suggestions": [
    "Consider adding these skills from the job description: AWS.",
    "Include your contact information (email, phone) at the top of your resume."
  ],
  "analyzedAt": "2026-02-10T21:29:17.357"
}
```

---

### 2. `POST /api/compare-job-description`

Compare resume skills against a job description. Stored in a separate `job_matches` collection.

**Request Body:**
```json
{
  "resumeText": "Skills: Java, Python, SQL, Git. 2 years backend experience.",
  "jobDescription": "Required: Java, Spring Boot, Docker, Kubernetes, AWS, MongoDB."
}
```
> Both fields are **required**.

**Response (200 OK):**
```json
{
  "id": "698b5700c12d3a5678ef1234",
  "resumeId": null,
  "resumeSkills": ["Java", "Python", "SQL", "Git"],
  "jobSkills": ["Java", "Spring Boot", "Docker", "Kubernetes", "AWS", "MongoDB"],
  "matchedSkills": ["Java"],
  "missingSkills": ["Spring Boot", "Docker", "Kubernetes", "AWS", "MongoDB"],
  "matchPercentage": 16.67,
  "suggestions": [
    "Low match. Significant skill gaps exist between your resume and this job description.",
    "Key skills to add: Spring Boot, Docker, Kubernetes, AWS, MongoDB."
  ],
  "createdAt": "2026-02-10T21:35:00.123"
}
```

---

### 3. `GET /api/health`

Health check to verify the service is running.

**Response (200 OK):**
```json
{
  "service": "Smart Resume Analyzer",
  "status": "UP",
  "timestamp": "2026-02-10T21:29:11.589002"
}
```

---

### 4. `GET /api/resume/{id}`

Retrieve a stored resume analysis by its MongoDB ID.

**Response (200 OK):** Same structure as `/analyze-resume` response.

**Error (404):**
```json
{
  "status": 404,
  "message": "Resume analysis not found with id: invalid-id",
  "timestamp": "2026-02-10T21:31:50.287229"
}
```

---

### 5. `GET /api/resume/all`

Returns an array of all stored resume analyses.

---

### Error Responses

| Status | Scenario |
|---|---|
| **400** | Validation error (empty `resumeText`) |
| **404** | Resume analysis not found by ID |
| **500** | Unexpected server error |

```json
{
  "status": 400,
  "message": "resumeText: Resume text must not be empty",
  "timestamp": "2026-02-10T21:30:21.989931"
}
```

---

## ATS Scoring Logic

The ATS score is calculated on a **0–100 scale** using four weighted factors:

| Factor | Weight | Logic |
|---|---|---|
| **Skill Relevance** | 40% | `min(extractedSkills.size() / 10, 1.0) × 40` — 10+ skills = full marks |
| **Section Completeness** | 30% | 7.5 points per detected section (Skills, Experience, Education, Projects) |
| **Keyword Density** | 20% | Based on word count thresholds: <20 words = 4pts, 50-100 = 12pts, 200+ = 20pts |
| **Resume Depth** | 10% | Based on character count: <100 = 2pts, 500-1000 = 8pts, 1000+ = 10pts |

**Rules:**
- Missing sections reduce the section completeness score
- More relevant skills increase the skill relevance score
- Score is clamped between 0 and 100
- Each factor is independently calculated and summed

---

## MongoDB Collections

### `resume_analyses`
Stores full resume analysis results including extracted data, ATS score, skill match, and suggestions.

### `job_matches`
Stores job description comparison results including resume skills, job skills, matched/missing skills, and match percentage.

---

## How to Run

### Prerequisites
- Java 17 or higher
- Maven
- MongoDB running on `localhost:27017`

### Steps

```bash
# Clone the repository
git clone <your-repo-url>
cd smart-resume-analyzer

# Build the project
mvn clean compile

# Run the application
mvn spring-boot:run
```

The server starts at **http://localhost:8080**

### Quick Verification
```bash
curl http://localhost:8080/api/health
```

---

## Backend Architecture

The application follows a **layered (N-Tier) architecture** with clear separation of concerns:

```
Client → Controller → Service → Repository → MongoDB
```

- **Controller Layer** handles HTTP routing, validation, and status codes
- **Service Layer** contains all business logic (parsing, scoring, matching, suggestions)
- **Repository Layer** abstracts MongoDB operations via Spring Data
- **Exception Layer** provides centralized error handling via `@ControllerAdvice`

### Key Design Decisions
- **Rule-based parsing** over ML — transparent, deterministic, and easy to debug
- **Separate collections** for resume analyses and job matches — clean data separation
- **150+ skill dictionary** for accurate keyword detection with word-boundary matching
- **Weighted ATS scoring** — each factor independently configurable and well-documented

### Assumptions
- Resume input is plain text (no PDF/DOC file upload)
- MongoDB is running locally on default port 27017
- No authentication required for API access
- Skill extraction is keyword-based (case-insensitive)

### Future Improvements
- **NLP-based parsing** for more intelligent skill and experience extraction
- **PDF/DOC file upload** support with text extraction
- **JWT authentication** for secure API access
- **Redis caching** for frequently analyzed resumes
- **Docker containerization** for easier deployment
