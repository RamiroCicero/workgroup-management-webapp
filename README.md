# Workgroup Management Web Application

This project was developed for the **Web Information Technologies** course at **Politecnico di Milano**.

The project implements a web application for managing workgroups, allowing users to create groups, invite participants, and manage group activities.

The project received a final grade of **26/30**.

---

## Features

The application allows users to:

- register with validation on email format, password confirmation, and username uniqueness
- log in and access a personal home page
- view active groups they created
- view active groups they were invited to
- create a new group by specifying:
  - title
  - activity duration
  - minimum participants
  - maximum participants
- invite registered users to a group
- view group details and participants
- remove participants from a group when allowed by the constraints
- log out

---

## Implementations

The project was implemented in two different versions:

- **Pure HTML version**
- **RIA (Rich Internet Application) version**

---

## Repository Structure

```
TIW/
├── GruppiDiLavoroHtmlPure/   # Pure HTML implementation
├── GruppiDiLavoroRIA/        # RIA implementation
└── documentation/
    └── presentation.pdf
```

---

## Documentation

Project presentation:

[Project Presentation](documentation/presentation.pdf)

---

## Technical Overview

The application includes:

- user authentication and registration flows
- home page, registration page, and group details pages
- relational database for users, workgroups, and participants
- backend logic implemented with Java servlets and DAO pattern
- interactive client-side features in the RIA version

---

## Course

Web Information Technologies  
Politecnico di Milano
