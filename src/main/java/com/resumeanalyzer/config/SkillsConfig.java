package com.resumeanalyzer.config;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class SkillsConfig {

    private final List<String> technicalSkills = Arrays.asList(
            // Programming Languages
            "java", "python", "javascript", "typescript", "c++", "c#", "c",
            "go", "golang", "rust", "ruby", "php", "swift", "kotlin", "scala",
            "perl", "r", "matlab", "dart", "lua", "groovy", "objective-c",

            // Web Frontend
            "html", "css", "react", "reactjs", "react.js", "angular", "angularjs",
            "vue", "vuejs", "vue.js", "svelte", "next.js", "nextjs", "nuxt.js",
            "jquery", "bootstrap", "tailwind", "tailwindcss", "sass", "less",
            "webpack", "vite", "redux", "material ui", "chakra ui",

            // Web Backend
            "node.js", "nodejs", "express", "expressjs", "express.js",
            "spring", "spring boot", "springboot", "django", "flask",
            "fastapi", "rails", "ruby on rails", "laravel", "asp.net",
            ".net", "dotnet", "gin", "fiber", "nestjs", "nest.js",

            // Databases
            "sql", "mysql", "postgresql", "postgres", "mongodb", "redis",
            "cassandra", "dynamodb", "sqlite", "oracle", "mariadb",
            "elasticsearch", "neo4j", "couchdb", "firebase", "supabase",

            // Cloud & DevOps
            "aws", "amazon web services", "azure", "gcp", "google cloud",
            "docker", "kubernetes", "k8s", "terraform", "ansible",
            "jenkins", "ci/cd", "github actions", "gitlab ci", "circleci",
            "nginx", "apache", "heroku", "vercel", "netlify", "render",

            // Data & ML
            "machine learning", "deep learning", "artificial intelligence", "ai",
            "tensorflow", "pytorch", "keras", "scikit-learn", "pandas",
            "numpy", "matplotlib", "data science", "data analysis",
            "natural language processing", "nlp", "computer vision",
            "hadoop", "spark", "apache spark", "kafka", "apache kafka",
            "tableau", "power bi", "etl",

            // Mobile
            "android", "ios", "flutter", "react native", "xamarin",
            "swiftui", "jetpack compose",

            // Tools & Practices
            "git", "github", "gitlab", "bitbucket", "jira", "confluence",
            "agile", "scrum", "kanban", "tdd", "bdd",
            "rest", "rest api", "restful", "graphql", "grpc",
            "microservices", "monolithic", "serverless",
            "oauth", "jwt", "authentication", "authorization",

            // Testing
            "junit", "testng", "selenium", "cypress", "jest", "mocha",
            "pytest", "postman", "swagger", "openapi",

            // Others
            "linux", "unix", "bash", "shell scripting", "powershell",
            "maven", "gradle", "npm", "yarn", "pip",
            "rabbitmq", "celery", "websocket", "socket.io",
            "blockchain", "solidity", "web3",
            "figma", "adobe xd", "photoshop",
            "data structures", "algorithms", "design patterns",
            "system design", "oop", "object oriented programming",
            "functional programming", "clean code", "solid principles");

    public List<String> getTechnicalSkills() {
        return technicalSkills;
    }
}
