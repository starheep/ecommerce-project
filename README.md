# SHOPORA – Full-Stack E-Commerce Platform

SHOPORA is a full-stack e-commerce web application built using **Java, Spring Boot, React, TypeScript, and MySQL**. It provides a shopping experience with user authentication, product browsing, cart management, checkout, order processing, and administrative capabilities.

The project follows a layered backend architecture and integrates a modern React frontend with RESTful APIs.

## Live Deployment

| Component | Platform | URL |
|---|---|---|
| Frontend | Vercel | https://ecommerce-project-rcuv.vercel.app/ |
| Backend API | Render | https://ecommerce-project-g4za.onrender.com |
| Database | TiDB Cloud | MySQL-compatible cloud database |

> Note: Deployment and end-to-end functionality are being verified. Some features may still be undergoing production testing.

## Technology Stack

### Backend
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- JWT Authentication
- Maven
- REST APIs

### Frontend
- React
- TypeScript
- Vite
- Axios
- HTML5
- CSS3

### Database
- MySQL
- TiDB Cloud

### Deployment and Tools
- Git and GitHub
- Docker
- Render
- Vercel
- IntelliJ IDEA
- npm

## Features

### 1. User Authentication and Authorization
- User registration and login.
- JWT-based authentication.
- Spring Security integration.
- Role-based access control.
- Protected endpoints for authenticated users.
- CSRF protection and secure cookie configuration.

### 2. Product Management
- Browse available products.
- View product details.
- Product categorization.
- Product image support.
- Administrative product management APIs.

### 3. Shopping Cart
- Add products to the cart.
- Update product quantities.
- Remove products from the cart.
- Retrieve cart contents.
- Calculate cart totals.

### 4. Address Management
- Manage delivery addresses.
- Associate addresses with user accounts.
- Select delivery addresses during checkout.

### 5. Checkout and Payments
- Checkout workflow.
- Cash on Delivery (COD).
- Razorpay test/simulated payment flow.
- Order creation and processing.

### 6. Order Management
- Place orders.
- View order history.
- Retrieve individual order details.
- Track order status.
- Inventory reduction during order placement.
- Administrative order status management.

## Project Architecture

SHOPORA uses a layered architecture in the Spring Boot backend.

```text
SHOPORA
│
├── Backend (Spring Boot)
│   │
│   └── src/main/java/com/project/ecommerce/
│       │
│       ├── configuration/
│       ├── controllers/
│       ├── entities/
│       ├── exceptions/
│       ├── payload/
│       ├── repositories/
│       ├── security/
│       └── service/
│
├── Frontend (React + TypeScript)
│   │
│   └── frontend/
│       ├── src/
│       │   ├── components/
│       │   ├── services/
│       │   ├── pages/
│       │   └── ...
│       └── package.json
│
├── Dockerfile
├── pom.xml
└── README.md
```

The backend follows the Controller–Service–Repository pattern:

- **Controller Layer:** Handles HTTP requests and responses.
- **Service Layer:** Contains application and business logic.
- **Repository Layer:** Handles database operations using Spring Data JPA.
- **Entity Layer:** Represents database entities.
- **Security Layer:** Handles authentication and authorization.

The React frontend communicates with the backend through REST APIs using Axios.

## Getting Started

### Prerequisites

Install the following before running the project:

- JDK 21
- Maven
- Node.js and npm
- MySQL database
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/starheep/ecommerce-project.git
cd ecommerce-project
```

### 2. Configure Backend Environment Variables

Configure the following environment variables for your local database and application:

| Variable | Description |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Application profile |
| `DB_URL` | MySQL JDBC connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `DB_DDL_AUTO` | Hibernate schema validation setting |
| `JWT_SECRET` | JWT signing secret |
| `JWT_COOKIE_SECURE` | Secure cookie setting |
| `JWT_COOKIE_SAME_SITE` | SameSite cookie configuration |
| `CORS_ALLOWED_ORIGINS` | Allowed frontend origins |

**Important:** Never commit database credentials, JWT secrets, or other sensitive configuration values to GitHub.

### 3. Run the Backend

From the project root:

```bash
mvn clean install
mvn spring-boot:run
```

The backend will start at:

```text
http://localhost:8080
```

### 4. Configure the Frontend

Navigate to the frontend directory:

```bash
cd frontend
```

Create a `.env` file:

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

Install dependencies:

```bash
npm install
```

### 5. Run
