# Hall Management System

A comprehensive web-based system for managing student hall assignments, room allocation, payments, notices, and complaints. Built with Spring Boot backend and vanilla HTML/CSS/JavaScript frontend.

## 🚀 Features

### Student Features
- **Authentication**: Student registration and login with JWT tokens
- **Profile Management**: View and update personal information
- **Room Selection**: Create or join groups for room allocation
- **Room Preferences**: Submit room preferences for group allocation
- **Payments**: Create and track dining and hall fee payments
- **Notices**: View announcements and notices
- **Complaints**: Submit and track complaint status

### Admin Features
- **Dashboard**: Overview of system statistics
- **Student Management**: View and manage student information
- **Room Allocation**: Automated room allocation based on points and preferences
- **Payment Verification**: Verify student payments
- **Notice Management**: Create, update, and delete notices
- **Complaint Management**: Resolve student complaints

### System Features
- **Points System**: Batch-based points calculation (20xx=4pts, 21xx=3pts, etc.)
- **Group Management**: Students can form groups of up to 4 members
- **Room Allocation Algorithm**: Priority-based room assignment
- **JWT Security**: Secure authentication and authorization
- **Responsive Design**: Works on desktop and mobile devices
- **Dark/Light Mode**: Theme switching capability

## 🛠️ Tech Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** with JWT
- **Spring Data JPA**
- **MySQL** database
- **Lombok** for boilerplate reduction
- **Springdoc OpenAPI** for API documentation

### Frontend
- **HTML5** with semantic markup
- **CSS3** with custom properties and responsive design
- **Vanilla JavaScript** (ES6+)
- **Fetch API** for HTTP requests
- **Local Storage** for client-side data persistence

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher
- Modern web browser (Chrome, Firefox, Safari, Edge)

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone <repository-url>
cd hall-management-system
```

### 2. Database Setup
1. Create a MySQL database named `hall_management`
2. Update database credentials in `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/hall_management?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
    username: your_username
    password: your_password
```

### 3. Backend Setup
```bash
# Navigate to project root
cd hall-management-system

# Run the Spring Boot application
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 4. Frontend Setup
1. Open `frontend/index.html` in your web browser, or
2. Serve the frontend using a local server:
```bash
# Using Python (if installed)
cd frontend
python -m http.server 8000

# Using Node.js (if installed)
cd frontend
npx http-server -p 8000
```

Access the application at `http://localhost:8000`

## 🔧 Configuration

### Backend Configuration
Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/hall_management?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
    username: root
    password: your_password

jwt:
  secret: your-secret-key-here
  expiration: 86400000  # 24 hours in milliseconds
```

### Frontend Configuration
Update API base URL in `frontend/js/app.js`:
```javascript
const API_BASE_URL = 'http://localhost:8080/api';
```

## 👥 Default Users

The system creates two default admin accounts on startup:

| Email | Password | Role |
|-------|----------|------|
| admin1@hall.edu | Admin@123 | ADMIN |
| admin2@hall.edu | Admin@123 | ADMIN |

## 📱 Usage Guide

### For Students

1. **Registration**: Visit the signup page and create an account with your 7-digit student ID
2. **Login**: Use your university email and password to log in
3. **Profile**: View and update your personal information
4. **Room Selection**: 
   - Create a new group or join an existing one
   - Submit room preferences when your group is full (4 members)
5. **Payments**: Create payment records for dining and hall fees
6. **Notices**: View announcements from administrators
7. **Complaints**: Submit complaints and track their status

### For Administrators

1. **Login**: Use admin credentials to access the admin dashboard
2. **Dashboard**: View system statistics and recent activities
3. **Room Allocation**: Run the room allocation algorithm for all groups
4. **Payment Verification**: Verify student payments
5. **Notice Management**: Create and manage notices
6. **Complaint Resolution**: Resolve student complaints

## 🏗️ Project Structure

```
hall-management-system/
├── src/main/java/com/example/hallmgmt/
│   ├── entity/                 # JPA entities
│   ├── repository/             # Data access layer
│   ├── service/                # Business logic
│   ├── controller/             # REST controllers
│   ├── security/               # Security configuration
│   └── dto/                    # Data transfer objects
├── src/main/resources/
│   └── application.yml         # Application configuration
├── frontend/
│   ├── css/
│   │   └── styles.css          # Main stylesheet
│   ├── js/
│   │   └── app.js              # Main JavaScript file
│   ├── *.html                  # HTML pages
│   └── index.html              # Entry point
├── pom.xml                     # Maven configuration
└── README.md                   # This file
```

## 🔌 API Endpoints

### Authentication
- `POST /api/auth/signup/student` - Student registration
- `POST /api/auth/login` - User login

### Student Endpoints
- `GET /api/student/profile` - Get student profile
- `PUT /api/student/profile` - Update student profile
- `POST /api/student/groups` - Create group
- `POST /api/student/groups/{id}/join` - Join group
- `POST /api/student/groups/{id}/leave` - Leave group
- `POST /api/student/groups/{id}/preferences` - Submit room preferences
- `GET /api/student/groups` - Get student's groups
- `POST /api/student/payments` - Create payment
- `GET /api/student/payments` - Get payment history
- `GET /api/student/notices` - Get notices
- `POST /api/student/complaints` - Submit complaint
- `GET /api/student/complaints` - Get student's complaints

### Admin Endpoints
- `GET /api/admin/dashboard/stats` - Get dashboard statistics
- `GET /api/admin/students` - Get all students
- `PUT /api/admin/students/{id}/room` - Update student room
- `GET /api/admin/groups` - Get all groups
- `POST /api/admin/room-allocation/allocate` - Allocate rooms
- `GET /api/admin/payments` - Get all payments
- `POST /api/admin/payments/{id}/verify` - Verify payment
- `POST /api/admin/notices` - Create notice
- `GET /api/admin/complaints` - Get all complaints
- `POST /api/admin/complaints/{id}/resolve` - Resolve complaint

## 🎨 Customization

### Adding New Features
1. **Backend**: Add new entities, repositories, services, and controllers
2. **Frontend**: Create new HTML pages and update navigation
3. **API Integration**: Use the provided `App.StudentAPI` and `App.AdminAPI` helpers

### Styling
- Modify CSS variables in `frontend/css/styles.css` for theme customization
- Add new CSS classes for custom components
- Update responsive breakpoints as needed

### Business Logic
- Modify service classes in `src/main/java/com/example/hallmgmt/service/`
- Update entity constraints and validation rules
- Customize the room allocation algorithm in `RoomAllocationService`

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Verify MySQL is running
   - Check database credentials in `application.yml`
   - Ensure database exists

2. **CORS Errors**
   - Check if backend is running on correct port
   - Verify CORS configuration in `SecurityConfig.java`

3. **JWT Token Issues**
   - Clear browser localStorage
   - Check JWT secret configuration
   - Verify token expiration settings

4. **Frontend Not Loading**
   - Check browser console for errors
   - Verify API base URL configuration
   - Ensure backend is running

### Logs
- Backend logs: Check console output or log files
- Frontend logs: Open browser developer tools console

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support

For support and questions:
- Create an issue in the repository
- Check the troubleshooting section
- Review the API documentation at `http://localhost:8080/swagger-ui.html`

## 🔄 Updates

### Version 1.0.0
- Initial release
- Complete student and admin functionality
- Room allocation system
- Payment management
- Notice and complaint system
- Responsive design with dark/light mode

---

**Note**: This is a complete Hall Management System implementation. Make sure to configure your database credentials and JWT secret before running in production.
