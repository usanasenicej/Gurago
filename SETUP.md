# 🚀 E-Commerce Platform Setup Guide

## 📋 Prerequisites

Before running the application, ensure you have the following installed:

### Required Software
- **Docker Desktop** (Recommended) - [Download here](https://www.docker.com/products/docker-desktop/)
- **Java 21** (for local development) - [Download here](https://adoptium.net/)
- **Node.js 18+** (for frontend development) - [Download here](https://nodejs.org/)

### Alternative: Individual Components
If you prefer not to use Docker:
- **MySQL 8.0+** - [Download here](https://dev.mysql.com/downloads/)
- **PostgreSQL 16+** - [Download here](https://www.postgresql.org/download/)

## 🛠️ Quick Setup (Docker - Recommended)

### Step 1: Clone and Navigate
```bash
git clone <repository-url>
cd ecommerce-platform
```

### Step 2: Environment Configuration
```bash
# Copy environment template
cp .env.example .env

# Edit .env file with your settings
```

**Required Environment Variables:**
```env
JWT_SECRET=your_super_secret_jwt_key_here
STRIPE_SECRET_KEY=sk_test_your_stripe_test_key
STRIPE_PUBLISHABLE_KEY=pk_test_your_stripe_publishable_key
EMAIL_FROM=no-reply@yourdomain.com
GATEWAY_CORS_ORIGINS=http://localhost:5173
```

### Step 3: Run the Application
```bash
# Build and start all services
docker compose up --build

# Or run in background
docker compose up --build -d
```

### Step 4: Access the Application
- **Frontend**: http://localhost:5173
- **API Gateway**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8761
- **MailHog**: http://localhost:8025

## 👑 Admin Access

### Pre-configured Admin User
The system comes with a pre-configured admin user:

**Credentials:**
- **Username**: `admin`
- **Email**: `itsmeusnice@gmail.com`
- **Password**: `admin123`
- **Role**: `ADMIN`

### Admin Features
- **Dashboard**: Overview of users, products, orders, revenue
- **User Management**: View, edit, suspend users
- **Product Management**: Add, edit, delete products
- **Order Management**: Process orders, update status
- **Analytics**: Sales reports, user analytics
- **Settings**: System configuration

## 🏗️ Architecture Overview

### Backend Services
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Config Server │    │ Discovery Server│    │   API Gateway   │
│    Port: 8888   │    │   Port: 8761    │    │   Port: 8080    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
         ┌───────────────────────┼───────────────────────┐
         │                       │                       │
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│  User Service   │    │ Product Service │    │  Order Service  │
│   MySQL DB      │    │ PostgreSQL DB   │    │ PostgreSQL DB   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                 │
                       ┌─────────────────┐
                       │ Payment Service │
                       │ PostgreSQL DB   │
                       └─────────────────┘
```

### Frontend
```
┌─────────────────────────────────────────────────────────────┐
│                    React SPA (Port: 5173)                   │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐           │
│  │   Landing   │ │  Products   │ │    Cart     │           │
│  └─────────────┘ └─────────────┘ └─────────────┘           │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐           │
│  │  Checkout   │ │    Login    │ │   Admin     │           │
│  └─────────────┘ └─────────────┘ └─────────────┘           │
└─────────────────────────────────────────────────────────────┘
```

## 🗄️ Database Configuration

### Automatic Setup (Docker)
All databases are created automatically with the following configuration:

#### MySQL (User Service)
- **Host**: `mysql-user:3306`
- **Database**: `userdb`
- **Username**: `user`
- **Password**: `userpass`

#### PostgreSQL (Product Service)
- **Host**: `postgres-product:5432`
- **Database**: `productdb`
- **Username**: `postgres`
- **Password**: `postgres`

#### PostgreSQL (Order Service)
- **Host**: `postgres-order:5432`
- **Database**: `orderdb`
- **Username**: `postgres`
- **Password**: `postgres`

#### PostgreSQL (Payment Service)
- **Host**: `postgres-payment:5432`
- **Database**: `paymentdb`
- **Username**: `postgres`
- **Password**: `postgres`

## 🔧 Local Development Setup

### Backend Services
```bash
# Navigate to any service directory
cd backend/user-service

# Build the project
mvn clean package

# Run the service
mvn spring-boot:run
```

### Frontend Development
```bash
cd frontend/client

# Install dependencies
npm install

# Start development server
npm run dev
```

## 💳 Payment Integration

### Stripe Setup
1. Create a Stripe account at [https://stripe.com](https://stripe.com)
2. Get your test API keys from the Stripe dashboard
3. Update `.env` with your Stripe keys:
   ```env
   STRIPE_SECRET_KEY=sk_test_...
   STRIPE_PUBLISHABLE_KEY=pk_test_...
   ```

### Test Cards
- **Success**: `4242 4242 4242 4242`
- **Decline**: `4000 0000 0000 0002`
- **3D Secure**: `4000 0025 0000 3155`

## 📧 Email Configuration

### MailHog (Local Development)
- **Web Interface**: http://localhost:8025
- **SMTP**: `localhost:1025`

### Production Email
```env
EMAIL_HOST=smtp.gmail.com
EMAIL_PORT=587
EMAIL_USERNAME=your-email@gmail.com
EMAIL_PASSWORD=your-app-password
```

## 🚀 Deployment

### Production Considerations
1. **Environment Variables**: Set production values
2. **Database Security**: Use strong passwords
3. **SSL/TLS**: Configure HTTPS
4. **Monitoring**: Add logging and monitoring
5. **Scaling**: Configure load balancers

### Docker Production
```bash
# Build production images
docker compose -f docker-compose.prod.yml build

# Deploy to production
docker compose -f docker-compose.prod.yml up -d
```

## 🧪 Testing

### API Testing
- **User Service**: http://localhost:8080/api/users/swagger-ui.html
- **Product Service**: http://localhost:8080/api/products/swagger-ui.html
- **Order Service**: http://localhost:8080/api/orders/swagger-ui.html
- **Payment Service**: http://localhost:8080/api/payments/swagger-ui.html

### Frontend Testing
```bash
cd frontend/client
npm test
```

## 🔍 Troubleshooting

### Common Issues

#### Docker Issues
```bash
# Check Docker status
docker --version
docker compose --version

# Clean up Docker
docker system prune -f

# Restart services
docker compose down
docker compose up --build
```

#### Port Conflicts
If ports are already in use:
```bash
# Check what's using the port
netstat -ano | findstr :5173

# Kill the process
taskkill /PID <PID> /F
```

#### Database Connection Issues
```bash
# Check database logs
docker compose logs mysql-user
docker compose logs postgres-product

# Restart specific service
docker compose restart mysql-user
```

## 📞 Support

### Getting Help
1. Check the logs: `docker compose logs [service-name]`
2. Verify environment variables
3. Ensure all prerequisites are installed
4. Check network connectivity

### Useful Commands
```bash
# View all services
docker compose ps

# View logs
docker compose logs -f

# Restart specific service
docker compose restart [service-name]

# Stop all services
docker compose down

# Remove all containers and volumes
docker compose down -v
```

---

**🎉 You're all set! The e-commerce platform is ready to run with full admin functionality.**
