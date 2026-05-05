# E-Commerce Microservices Platform (Spring Boot + React)

A production-ready full-stack e-commerce platform built with Java Spring Boot microservices and React frontend. Features complete user authentication, product management, shopping cart, order processing, and payment integration with Stripe.

## 🏗️ Architecture

### Backend Services
- **Config Server**: Centralized configuration management
- **Discovery Server**: Eureka service registry and discovery
- **API Gateway**: Spring Cloud Gateway with routing and CORS
- **User Service**: Authentication, registration, email verification, password reset (MySQL)
- **Product Service**: Product and category CRUD, inventory management (PostgreSQL)
- **Order Service**: Shopping cart, order management, checkout flow (PostgreSQL)
- **Payment Service**: Stripe integration for payment processing (PostgreSQL)

### Frontend
- **React App**: Modern SPA with routing, authentication, cart management
- **Features**: Product catalog, shopping cart, checkout, user dashboard, admin panel

### Infrastructure
- **Databases**: MySQL (User Service), PostgreSQL (Product, Order, Payment Services)
- **Email**: MailHog for local email testing
- **Containerization**: Docker and Docker Compose for easy deployment

## 🚀 Quick Start

### Prerequisites
- Docker Desktop
- Java 21 (for local development)
- Node.js 18+ (for frontend development)

### 1. Clone and Setup
```bash
git clone <repository-url>
cd ecommerce-platform
cp .env.example .env
```

### 2. Configure Environment
Edit `.env` file with your settings:
```env
JWT_SECRET=your_super_secret_jwt_key
STRIPE_SECRET_KEY=sk_test_your_stripe_test_key
STRIPE_PUBLISHABLE_KEY=pk_test_your_stripe_publishable_key
EMAIL_FROM=no-reply@yourdomain.com
GATEWAY_CORS_ORIGINS=http://localhost:5173
```

### 3. Run with Docker Compose
```bash
docker compose up --build
```

### 4. Access the Application
- **Frontend**: http://localhost:5173
- **API Gateway**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8761
- **MailHog**: http://localhost:8025

## 📋 Services Overview

### User Service (Port: Dynamic)
- User registration with email verification
- JWT-based authentication
- Password reset functionality
- Role-based access control (USER/ADMIN)
- **Database**: MySQL
- **Endpoints**: `/api/users/*`

### Product Service (Port: Dynamic)
- Product CRUD operations
- Category management
- Inventory tracking
- Search and filtering
- **Database**: PostgreSQL
- **Endpoints**: `/api/products/*`, `/api/categories/*`

### Order Service (Port: Dynamic)
- Shopping cart management
- Order creation and tracking
- Checkout process
- **Database**: PostgreSQL
- **Endpoints**: `/api/orders/*`, `/api/cart/*`

### Payment Service (Port: Dynamic)
- Stripe payment integration
- Payment intent creation
- Payment confirmation
- **Database**: PostgreSQL
- **Endpoints**: `/api/payments/*`

## 🛠️ Local Development

### Backend Services
Each service can be run individually:

```bash
# Navigate to service directory
cd backend/user-service

# Build the project
mvn clean package

# Run the service
mvn spring-boot:run
```

### Frontend Development
```bash
cd frontend/client
npm install
npm run dev
```

## 🔧 Configuration

### Database Connections
- **User Service**: `jdbc:mysql://mysql-user:3306/userdb`
- **Product Service**: `jdbc:postgresql://postgres-product:5432/productdb`
- **Order Service**: `jdbc:postgresql://postgres-order:5432/orderdb`
- **Payment Service**: `jdbc:postgresql://postgres-payment:5432/paymentdb`

### Service Discovery
All services register with Eureka Discovery Server at `http://discovery-server:8761/eureka`

### API Gateway Routes
- `/api/users/**` → User Service
- `/api/products/**`, `/api/categories/**` → Product Service
- `/api/orders/**`, `/api/cart/**` → Order Service
- `/api/payments/**` → Payment Service

## 🔐 Security Features

- **JWT Authentication**: Secure token-based authentication
- **Password Encryption**: BCrypt password hashing
- **Email Verification**: Required for account activation
- **Password Reset**: Secure token-based password reset
- **Role-Based Access**: Admin and user role separation
- **CORS Configuration**: Proper cross-origin resource sharing

## 💳 Payment Integration

### Stripe Setup
1. Create a Stripe account at https://stripe.com
2. Get your test API keys from the Stripe dashboard
3. Update `.env` with your Stripe keys:
   ```env
   STRIPE_SECRET_KEY=sk_test_...
   STRIPE_PUBLISHABLE_KEY=pk_test_...
   ```

### Test Cards
Use Stripe test card numbers:
- **Success**: 4242 4242 4242 4242
- **Decline**: 4000 0000 0000 0002
- **3D Secure**: 4000 0025 0000 3155

## 📧 Email Configuration

### MailHog (Local Development)
MailHog is included in the Docker Compose setup for local email testing:
- **Web Interface**: http://localhost:8025
- **SMTP**: localhost:1025

### Production Email
For production, configure a real SMTP service:
```env
EMAIL_HOST=smtp.gmail.com
EMAIL_PORT=587
EMAIL_USERNAME=your-email@gmail.com
EMAIL_PASSWORD=your-app-password
```

## 🐳 Docker Configuration

### Services
- **Config Server**: Port 8888
- **Discovery Server**: Port 8761
- **API Gateway**: Port 8080
- **User Service**: Dynamic port
- **Product Service**: Dynamic port
- **Order Service**: Dynamic port
- **Payment Service**: Dynamic port
- **Frontend**: Port 5173

### Databases
- **MySQL (User)**: Port 3307
- **PostgreSQL (Product)**: Port 5434
- **PostgreSQL (Order)**: Port 5435
- **PostgreSQL (Payment)**: Port 5436

## 📁 Project Structure

```
├── backend/
│   ├── api-gateway/           # API Gateway service
│   ├── config-repo/           # Configuration repository
│   ├── config-server/         # Config Server
│   ├── discovery-server/      # Eureka Discovery Server
│   ├── user-service/          # User management service
│   ├── product-service/       # Product management service
│   ├── order-service/         # Order management service
│   └── payment-service/       # Payment processing service
├── frontend/
│   └── client/                # React frontend application
├── docker-compose.yml         # Docker Compose configuration
├── .env.example              # Environment variables template
└── README.md                 # This file
```

## 🚀 Deployment

### Production Considerations
1. **Environment Variables**: Set production values for all services
2. **Database Security**: Use strong passwords and network security
3. **SSL/TLS**: Configure HTTPS for all services
4. **Monitoring**: Add logging and monitoring solutions
5. **Scaling**: Configure load balancers and auto-scaling

### Kubernetes Deployment
The project includes Kubernetes manifests for scalable deployment:
```bash
kubectl apply -f k8s/
```

## 🧪 Testing

### API Testing
Use the Swagger UI for each service:
- **User Service**: http://localhost:8080/api/users/swagger-ui.html
- **Product Service**: http://localhost:8080/api/products/swagger-ui.html
- **Order Service**: http://localhost:8080/api/orders/swagger-ui.html
- **Payment Service**: http://localhost:8080/api/payments/swagger-ui.html

### Frontend Testing
```bash
cd frontend/client
npm test
```

## 📝 API Documentation

### Authentication
All protected endpoints require a JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

### Common Endpoints
- **POST** `/api/users/register` - User registration
- **POST** `/api/users/login` - User login
- **GET** `/api/products` - List products
- **POST** `/api/cart/{userId}/add` - Add to cart
- **POST** `/api/orders/checkout` - Create order
- **POST** `/api/payments/create-intent` - Create payment intent

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Check the documentation
- Review the API documentation in Swagger UI

---

**Happy Coding! 🚀**


