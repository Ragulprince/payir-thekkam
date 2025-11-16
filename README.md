# Payir Thekkam - Farmer Storage Facility Management System

> **Built collaboratively during KoHacks Buildathon**  
> **Official Repository of Kotlin User Group Chennai**

## 🌾 About

Payir Thekkam is a comprehensive storage facility management system designed to help farmers book storage facilities for their crops. The system facilitates the entire workflow from farmer registration and verification to facility booking and storage record management.

This project was collaboratively built during the **KoHacks Buildathon** by members of the **Kotlin User Group Chennai**.

## ✨ Features

### For Farmers
- User registration and authentication
- Farmer profile management with document upload
- Crop planting information tracking
- Browse and search storage facilities by location
- Book storage facilities with availability checking
- View booking history and storage records

### For Agriculture Department
- Review and approve/reject farmer registrations
- Verify farmer documents
- Manage agri-dept personnel

### For Administrators
- Complete facility management (CRUD operations)
- View all bookings and storage records
- Manage facility availability and capacity
- Audit trail for all operations
- User management

## 🏗️ Architecture

The project follows a full-stack Kotlin architecture:

- **Backend**: Ktor server with PostgreSQL database
- **Frontend**: Kotlin/JS web application
- **Database**: PostgreSQL with Exposed ORM

## 🛠️ Tech Stack

### Backend (`ko-backend`)
- **Framework**: Ktor 3.0.0
- **Database**: PostgreSQL
- **ORM**: Exposed 0.56.0
- **Authentication**: Basic Auth with bcrypt password hashing
- **Serialization**: Kotlinx Serialization
- **Connection Pool**: HikariCP
- **Logging**: Logback

### Frontend (`kotlin-ui`)
- **Language**: Kotlin/JS
- **Target**: Browser (Webpack)
- **Coroutines**: Kotlinx Coroutines JS
- **Serialization**: Kotlinx Serialization JSON

## 📁 Project Structure

```
ko-hacks/
├── ko-backend/          # Ktor backend server
│   ├── src/main/kotlin/
│   │   ├── controllers/  # Request handlers
│   │   ├── services/     # Business logic
│   │   ├── models/       # Database models
│   │   ├── routes/       # API route definitions
│   │   ├── dto/          # Data transfer objects
│   │   ├── database/     # Database configuration
│   │   └── plugins/      # Ktor plugins (Security, Serialization, etc.)
│   └── src/main/resources/
│       └── application.conf  # Server configuration
│
└── kotlin-ui/           # Kotlin/JS frontend
    └── src/jsMain/kotlin/
        ├── pages/       # UI pages
        ├── components/  # Reusable components
        ├── services/    # API service layer
        ├── models/      # Data models
        ├── utils/       # Utility functions
        └── config/      # Configuration (API endpoints)
```

## 🚀 Getting Started

### Prerequisites

- **JDK 17+** (for backend)
- **PostgreSQL** (database)
- **Node.js** (for frontend build, managed by Gradle)

### Database Setup

1. Create a PostgreSQL database
2. Update database connection in `ko-backend/src/main/kotlin/database/DatabaseFactory.kt`:
   ```kotlin
   jdbcUrl = System.getenv("DATABASE_URL") ?: "jdbc:postgresql://localhost:5432/your_database"
   username = System.getenv("DATABASE_USER") ?: "your_username"
   password = System.getenv("DATABASE_PASSWORD") ?: "your_password"
   ```

   Or set environment variables:
   - `DATABASE_URL`
   - `DATABASE_USER`
   - `DATABASE_PASSWORD`
   - `DATABASE_DRIVER` (optional, defaults to PostgreSQL)

### Running the Backend

```bash
cd ko-backend

# On Windows
.\gradlew.bat run

# On Linux/Mac
./gradlew run
```

The server will start at `http://127.0.0.1:3000`

**Configuration**: Edit `ko-backend/src/main/resources/application.conf` to change port/host:
```hocon
ktor {
    deployment {
        port = 3000
        host = "127.0.0.1"
    }
}
```

### Running the Frontend

```bash
cd kotlin-ui

# On Windows
.\gradlew.bat jsBrowserDevelopmentRun

# On Linux/Mac
./gradlew jsBrowserDevelopmentRun
```

The frontend will be available at `http://localhost:8080` (or the port shown in terminal)

**API Configuration**: Update `kotlin-ui/src/jsMain/kotlin/config/ApiConfig.kt` if your backend runs on a different URL:
```kotlin
const val API_BASE_URL = "http://127.0.0.1:3000/api/v1"
```

## 📡 API Endpoints

All API endpoints are versioned under `/api/v1/`:

### Authentication
- `POST /api/v1/auth/register` - Register new user
- `POST /api/v1/auth/login` - Login
- `POST /api/v1/auth/logout` - Logout

### Farmers
- `POST /api/v1/farmers/register` - Register farmer
- `GET /api/v1/farmers/{id}` - Get farmer details
- `GET /api/v1/farmers` - List farmers (with pagination)

### Facilities
- `GET /api/v1/facilities` - List facilities (with filters)
- `GET /api/v1/facilities/{id}` - Get facility details
- `POST /api/v1/facilities` - Create facility (admin only)
- `PUT /api/v1/facilities/{id}` - Update facility (admin only)

### Bookings
- `POST /api/v1/bookings/check-availability` - Check availability
- `POST /api/v1/bookings` - Create booking
- `GET /api/v1/bookings` - List bookings
- `GET /api/v1/bookings/{id}` - Get booking details
- `DELETE /api/v1/bookings/{id}` - Cancel booking

### Storage Records
- `GET /api/v1/storage-records` - List storage records
- `POST /api/v1/storage-records` - Create storage record
- `GET /api/v1/storage-records/{id}` - Get storage record details

### Locations
- `GET /api/v1/locations/districts` - Get all districts
- `GET /api/v1/locations/taluks?districtId={id}` - Get taluks by district
- `GET /api/v1/locations/villages?talukId={id}` - Get villages by taluk

### Admin & Agri Dept
- `GET /api/v1/admin/agri-dept-users` - List agri-dept users (admin only)
- `POST /api/v1/admin/agri-dept-users` - Create agri-dept user (admin only)
- `GET /api/v1/agri/farmers/pending` - Get pending farmers (agri-dept only)
- `POST /api/v1/agri/farmers/{id}/approve` - Approve farmer (agri-dept only)
- `POST /api/v1/agri/farmers/{id}/reject` - Reject farmer (agri-dept only)

## 🧪 Building

### Backend
```bash
cd ko-backend
./gradlew build
```

### Frontend
```bash
cd kotlin-ui
./gradlew build
```



## 📷 Screenshots

### UI

Below are the UI screenshots for Payir Thekkam (images are stored in `docs/screenshots/`):

![Login](docs/screenshots/Screenshot.png)
![Dashboard](docs/screenshots/Screenshot1.png)
![Facility](docs/screenshots/Screenshot2.png)
![Agri Dept User](docs/screenshots/Screenshot3.png)

How to add your own screenshots:

- Create a folder to store screenshots (we use `docs/screenshots/` here).
- Add images to the folder and commit them with Git. Example:

    - `git add docs/screenshots/my-screenshot.png`
    - `git commit -m "Add screenshot of booking flow"`
    - `git push origin feature/add-screenshots`

- In README, reference the image using a relative path:

    - Markdown: `![Alt text](docs/screenshots/my-screenshot.png)`

Notes:

- Use descriptive alt text for accessibility.
- Keep image sizes reasonable for faster loading; prefer PNG/JPEG/WebP for screenshots.
- For larger documentation, consider using an `docs/` folder at repo root.


## 🤝 Contributing

This is an official repository of **Kotlin User Group Chennai**. Contributions are welcome!

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📝 License

This project is part of the Kotlin User Group Chennai community. Please check with the maintainers for licensing information.

## 👥 Kotlin User Group Chennai

Join us:
- [Meetup](https://www.meetup.com/kotlin-user-group-chennai/)
- [GitHub](https://github.com/kotlin-user-group-chennai)
- [Twitter](https://twitter.com/kotlin_chennai) (if available)

## 🙏 Acknowledgments

- Built collaboratively during **KoHacks Buildathon**
- All contributors from **Kotlin User Group Chennai**
- Special thanks to all participants who made this project possible

---

**Made with ❤️ by Kotlin User Group Chennai**

