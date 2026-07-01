# 🛒 E-Commerce Backend API

A production-inspired E-Commerce Backend built using **Spring Boot**, following industry-standard architecture and RESTful API design.

The project provides secure authentication, product management, shopping cart, order processing, payment integration, and many more features. It is designed with scalability and clean architecture in mind.

---

## 🚀 Tech Stack

### Backend
- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- Spring Security
- JWT Authentication
- Hibernate
- Maven

### Database
- MySQL
- H2 Database (Development)

### Documentation
- Swagger / OpenAPI

### Tools
- IntelliJ IDEA
- Git
- GitHub
- Postman

---

# ✨ Features

## Authentication
- User Registration
- User Login
- JWT Authentication
- Role-Based Authorization (Admin/User)
- Password Encryption using BCrypt

---

## Category Management

- Create Category
- Update Category
- Delete Category
- View All Categories

(Admin Only)

---

## Product Management

- Add Product
- Update Product
- Delete Product
- Search Products
- Filter Products
- Pagination
- Sorting

(Admin Only)

---

## Shopping Cart

- Add Product to Cart
- Remove Product from Cart
- Update Quantity
- View Cart
- Calculate Total Price

---

## Order Management

- Place Order
- Order History
- Order Status
- Cancel Order

---

## Address Management

- Add Address
- Update Address
- Delete Address

---

## User Management

- View Profile
- Update Profile
- Manage Addresses

---

## API Features

- RESTful APIs
- Validation
- Global Exception Handling
- DTO Pattern
- Layered Architecture
- Clean Code Principles

---

# 📂 Project Structure

```
src
│
├── config
├── controller
├── dto
├── entity
├── exception
├── repository
├── security
├── service
│     ├── impl
│
├── util
└── EcommerceApplication.java
```

---

# 🛠️ Getting Started

## Clone Repository

```bash
git clone https://github.com/your-username/ecommerce-backend.git
```

Move into project directory

```bash
cd ecommerce-backend
```

---

## Configure Database

Update the following in

```
application.properties
```

```properties
spring.datasource.url=
spring.datasource.username=
spring.datasource.password=
```

---

## Run Project

```bash
mvn spring-boot:run
```

Application starts at

```
http://localhost:8080
```

---

# 📖 API Documentation

Swagger UI

```
http://localhost:8080/swagger-ui/index.html
```

---

# 🧪 Testing

API testing is done using:

- Postman
- Swagger UI

---

# 🔒 Security

- Spring Security
- JWT Authentication
- BCrypt Password Encoding
- Role Based Access Control

---

# 📌 Future Enhancements

- ✅ Payment Gateway Integration
- ✅ Email Notifications
- ✅ Image Upload (Cloudinary/AWS S3)
- ✅ Wishlist
- ✅ Product Reviews
- ✅ Spring AI Integration
- ✅ Recommendation System
- ✅ Redis Caching
- ✅ Docker
- ✅ CI/CD Pipeline
- ✅ Microservices Architecture
- ✅ Kafka Event Streaming
- ✅ Elasticsearch
- ✅ AWS Deployment

---

# 📈 Learning Outcomes

Through this project, I gained hands-on experience with:

- Spring Boot
- REST API Development
- Spring Security
- JWT Authentication
- Hibernate & JPA
- Database Design
- Exception Handling
- DTO Mapping
- Validation
- API Documentation
- Git & GitHub
- Clean Architecture

---

# 🤝 Contributing

Contributions are welcome.

Feel free to fork the repository and submit a pull request.

---

# 📜 License

This project is intended for educational and portfolio purposes.

---

# 👨‍💻 Author

**Akshat Garg**

If you found this project helpful, consider giving it a ⭐ on GitHub.
