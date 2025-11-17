# 🔐 Authenticator

A full-stack Time-based One-Time Password (TOTP) authentication application with **Telegram Bot** integration and a modern **Angular Web Interface**.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen)
![Angular](https://img.shields.io/badge/Angular-18-red)
![Docker](https://img.shields.io/badge/Docker-Ready-blue)

---

## ✨ Features

### 🤖 Telegram Bot
- Interactive chat interface for TOTP codes
- Add/List/Delete accounts via commands
- Quick access: Type the account name to get code

### 🌐 Web Application
- Modern, minimal Angular frontend
- Dark/Light mode with system preference detection
- Real-time TOTP code generation with a countdown timer
- Copy codes with one click
- Responsive design for mobile and desktop

### 🔒 Security
- **JWT Authentication—** Secure token-based auth
- **AES-128 Encryption—** All TOTP secrets encrypted at rest
- **BCrypt Password Hashing** - Industry-standard password security
- **Spring Security** - Enterprise-grade protection
- Isolated user data (Telegram and Web users separate)

### 🚀 Technical Stack

**Backend:**
- Java 21
- Spring Boot 3.2
- Spring Security
- Spring Data JPA
- Telegram Bots API 7.7.1
- JWT (JSON Web Tokens)
- H2/PostgreSQL Database

**Frontend:**
- Angular 18 (Standalone Components)
- TypeScript
- RxJS & Signals
- SCSS with CSS Variables
- Responsive Design

---

## 📁 Project Structure

```
authenticator/
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/telegramtotp/
│   │       │   ├── bot/              # Telegram bot
│   │       │   ├── config/           # Security & Bot config
│   │       │   ├── controller/       # REST API endpoints
│   │       │   ├── dto/              # Data Transfer Objects
│   │       │   ├── model/            # JPA Entities
│   │       │   ├── repository/       # Database repositories
│   │       │   ├── security/         # JWT & Auth filters
│   │       │   └── service/          # Business logic
│   │       └── resources/
│   │           ├── application.properties
│   │           └── static/           # Angular build (production)
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   │   ├── components/
│   │   │   │   ├── auth/
│   │   │   │   ├── accounts/
│   │   │   │   └── code-display/
│   │   │   ├── services/
│   │   │   │   ├── auth.service.ts
│   │   │   │   ├── totp.service.ts
│   │   │   │   └── theme.service.ts
│   │   │   ├── models/
│   │   │   └── app.component.ts
│   │   ├── styles.scss
│   │   └── main.ts
│   ├── angular.json
│   └── package.json
├── Dockerfile
├── docker-compose.yml
└── README.md
```

---

## 🚀 Quick Start

### Prerequisites

- **Java 21** or higher
- **Node.js 20** or higher (only for building, not runtime)
- **Maven 3.9+**
- **Docker** (optional, for containerized deployment)

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/theNAFIZ/authenticator.git
cd authenticator
```

### 2️⃣ Configure Backend

```bash
cd backend

# Configure application.properties
cp src/main/resources/application.properties.example src/main/resources/application.properties

# Edit application.properties with your settings:
# - Telegram bot token
# - Telegram bot username
# - JWT secret
# - Database credentials
```

### 3️⃣ Build & Run (Production Mode)

The frontend will be built and embedded into the Spring Boot JAR:

```bash
# Build frontend
cd frontend
npm install
npm run build

# Copy frontend build to Spring Boot static folder
mkdir -p ../backend/src/main/resources/static
cp -r dist/totp/browser/* ../backend/src/main/resources/static/

# Build and run Spring Boot (includes frontend)
cd ../backend
mvn clean package -DskipTests
java -jar target/*.jar
```

**Application will be available at:** `http://localhost:8090`
- Backend API: `http://localhost:8090/api`
- Frontend UI: `http://localhost:8090` (served by Spring Boot)

### 4️⃣ Docker Deployment (Recommended - Automatic Build)

Docker automatically builds the frontend and embeds it in the backend:

```bash
# Build and run with Docker
docker build -t authenticator .
docker run -p 8090:8090 \
  -e TELEGRAM_BOT_TOKEN=your_token \
  -e JWT_SECRET=your_secret \
  authenticator

# Or use Docker Compose
docker-compose up -d
```

**Access the application:** `http://localhost:8090`

---

## ⚙️ Configuration

### Backend Configuration (`application.properties`)

```properties
# Server
server.port=8090

# Telegram Bot
telegram.bot.token=YOUR_BOT_TOKEN_FROM_BOTFATHER
telegram.bot.username=YOUR_BOT_USERNAME

# JWT Authentication
jwt.secret=YOUR_SECRET_KEY_MINIMUM_256_BITS
jwt.expiration=86400000

# Encryption
totp.encryption.key=YOUR_16_CHAR_KEY

# Database (H2 for development)
spring.datasource.url=jdbc:h2:file:./data/totpdb
spring.datasource.username=sa
spring.datasource.password=

# PostgreSQL (Production)
# spring.datasource.url=jdbc:postgresql://localhost:5432/totpdb
# spring.datasource.username=postgres
# spring.datasource.password=yourpassword
```

### Create Telegram Bot

1. Open Telegram and search for `@BotFather`
2. Send `/newbot` and follow instructions
3. Copy the bot token
4. Add token to `application.properties`

---

## 📡 REST API Documentation

### Base URL
```
http://localhost:8090/api
```

### Authentication Endpoints

#### Register
```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Registration successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "email": "user@example.com",
    "userId": 1
  }
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

#### Verify Token
```http
GET /api/auth/verify
Authorization: Bearer {token}
```

### TOTP Endpoints (Authenticated)

#### Add Account
```http
POST /api/totp/accounts
Authorization: Bearer {token}
Content-Type: application/json

{
  "accountName": "microsoft",
  "totpSecret": "JBSWY3DPEHPK3PXP"
}
```

#### List Accounts
```http
GET /api/totp/accounts
Authorization: Bearer {token}
```

#### Get TOTP Code
```http
GET /api/totp/accounts/{accountName}/code
Authorization: Bearer {token}
```

**Response:**
```json
{
  "success": true,
  "message": "Code generated",
  "data": {
    "accountName": "microsoft",
    "code": "123456",
    "validFor": 25
  }
}
```

#### Delete Account
```http
DELETE /api/totp/accounts/{accountName}
Authorization: Bearer {token}
```

---

## 🤖 Telegram Bot Usage

### Commands

- `/start` - Welcome message and help
- `/add` - Add a new TOTP account (interactive)
- `/list` - Show all your accounts
- `/get <account>` - Get TOTP code for specific account
- `/delete <account>` - Remove an account
- `/cancel` - Cancel current operation
- `/help` - Show help message

### Quick Usage

Just type the account name directly (e.g., `microsoft`) to instantly get the code!

**Example:**
```
You: microsoft
Bot: 🔑 microsoft

     123456

     ⏱ Valid for 25 seconds
```

---

## 🐳 Docker Deployment

### Using Docker Compose (Recommended)

```yaml
# docker-compose.yml
version: '3.8'

services:
  app:
    build: .
    ports:
      - "8090:8090"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - TELEGRAM_BOT_TOKEN=${TELEGRAM_BOT_TOKEN}
      - JWT_SECRET=${JWT_SECRET}
      - TOTP_ENCRYPTION_KEY=${TOTP_ENCRYPTION_KEY}
    volumes:
      - ./data:/app/data
    restart: unless-stopped
```

**Start:**
```bash
docker-compose up -d
```

### Using Dockerfile

```bash
# Build
docker build -t authenticator .

# Run
docker run -d \
  -p 8090:8090 \
  -e TELEGRAM_BOT_TOKEN=your_token \
  -e JWT_SECRET=your_secret \
  -e TOTP_ENCRYPTION_KEY=your_key \
  --name totp-app \
  authenticator
```

---

## 🧪 Testing

### Backend Tests

```bash
cd backend
mvn test
```

### API Testing with curl

```bash
# Register
curl -X POST http://localhost:8090/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}'

# Login and save token
TOKEN=$(curl -X POST http://localhost:8090/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}' \
  | jq -r '.data.token')

# Add account
curl -X POST http://localhost:8090/api/totp/accounts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"accountName":"google","totpSecret":"JBSWY3DPEHPK3PXP"}'

# Get code
curl http://localhost:8090/api/totp/accounts/google/code \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🔧 Development

### Run Backend in Development Mode

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Run Frontend with Hot Reload

```bash
cd frontend
ng serve --open
```

### Build for Production

```bash
# Backend
cd backend
mvn clean package -DskipTests

# Frontend
cd frontend
ng build --configuration production

# Or use Docker
docker build -t authenticator .
```

---

## 🌐 Production Deployment

### Environment Variables

```bash
export TELEGRAM_BOT_TOKEN=your_bot_token
export JWT_SECRET=your_jwt_secret_min_32_chars
export TOTP_ENCRYPTION_KEY=your_16_char_key
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/totpdb
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=your_db_password
```

### Deploy to Cloud

**Heroku:**
```bash
heroku create totp-authenticator
heroku config:set TELEGRAM_BOT_TOKEN=your_token
git push heroku main
```

**AWS/DigitalOcean:**
```bash
# Use provided Dockerfile
docker build -t authenticator .
docker push your-registry/authenticator
# Deploy using your cloud provider's container service
```

---

## 🔒 Security Best Practices

1. **Change default secrets** in production
2. **Use HTTPS** for web interface
3. **Enable rate limiting** on API endpoints
4. **Regular security updates** - keep dependencies updated
5. **Database backups** - backup TOTP secrets regularly
6. **Environment variables** - never commit secrets to git
7. **CORS configuration** - restrict allowed origins in production

---

## 🐛 Troubleshooting

### Backend won't start

```bash
# Check Java version
java -version  # Should be 21+

# Check if port 8090 is in use
lsof -i :8090

# View logs
tail -f logs/spring-boot.log
```

### Frontend build fails

```bash
# Clear cache and reinstall
rm -rf node_modules package-lock.json
npm install
ng build
```

### Telegram bot is not responding

1. Verify bot token in `application.properties`
2. Check bot is not already registered elsewhere
3. Check logs for connection errors
4. Test webhook with: `curl https://api.telegram.org/bot<TOKEN>/getMe`

### Docker build fails

```bash
# Clear Docker cache
docker system prune -a

# Rebuild without cache
docker build --no-cache -t authenticator .
```

---

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Angular Documentation](https://angular.dev)
- [Telegram Bot API](https://core.telegram.org/bots/api)
- [TOTP RFC 6238](https://datatracker.ietf.org/doc/html/rfc6238)
- [JWT Introduction](https://jwt.io/introduction)

---

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👥 Authors

- **Your Name** - *Initial work* - [@theNAFIZ](https://github.com/theNAFIZ)

---

## 🙏 Acknowledgments

- Telegram Bot API for easy bot integration
- Spring Boot community for excellent documentation
- Angular team for modern frontend framework
- All contributors and testers

---

## 📞 Support

For issues and questions:
- 🐛 [GitHub Issues](https://github.com/theNAFIZ/authenticator/issues)
- 💬 [Discussions](https://github.com/theNAFIZ/authenticator/discussions)
- 📧 Email: your.email@example.com

---

**⭐ If you find this project useful, please consider giving it a star!**
