# CounterParty Risk Assessment with WalletRank

A Spring Boot backend implementation of a cryptocurrency risk assessment system. It simulates wallet creation, transactions, and calculates the risk score of wallets using a **WalletRank algorithm** inspired by PageRank. The backend is built using **Spring Boot**, **Spring Data MongoDB**, and **MongoDB Atlas**.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Features](#features)
3. [Architecture & Design Principles](#architecture--design-principles)
4. [Tech Stack](#tech-stack)
5. [Setup Instructions](#setup-instructions)
6. [API Documentation](#api-documentation)
7. [Testing with Postman](#testing-with-postman)
8. [Project Structure](#project-structure)
9. [Future Enhancements](#future-enhancements)
10. [Contributing](#contributing)
11. [License](#license)

---

## Project Overview

The goal of this project is to simulate cryptocurrency wallets and transactions while calculating the **risk score** of each wallet based on its transaction history and connections to other wallets. The backend provides RESTful APIs to create wallets, initiate transactions, and retrieve wallet details.

### Key Features:

* Wallet creation with random geographic locations
* Transaction simulation adhering to blockchain rules (e.g., no overspending)
* Risk score calculation using the **WalletRank algorithm**
* Scalable architecture using MongoDB Atlas for cloud-hosted database storage
* Industry-level code quality with SOLID principles and design patterns

---

## Features

1. **Wallet Management**:  
   * Create new wallets with random geographic locations  
   * Retrieve wallet details (balance, location, risk score)  
   * List all wallets in the system

2. **Transaction Simulation**:  
   * Simulate cryptocurrency transactions between wallets  
   * Ensure no overspending or invalid transactions  
   * Automatic balance updates

3. **Risk Assessment**:  
   * Calculate the risk score of each wallet based on transaction history and connections to high-risk wallets  
   * WalletRank algorithm inspired by PageRank

4. **Scalability**:  
   * Designed to handle large-scale simulations using MongoDB Atlas  
   * Efficient transaction processing

---

## Architecture & Design Principles

### SOLID Principles Applied:

1. **Single Responsibility Principle (SRP)**:  
   * Each class has a single, well-defined responsibility
   * Controllers handle HTTP requests, Services handle business logic, Repositories handle data access

2. **Open/Closed Principle (OCP)**:  
   * Classes are open for extension but closed for modification
   * Strategy pattern used for risk calculation algorithms

3. **Liskov Substitution Principle (LSP)**:  
   * Repository interfaces can be substituted with different implementations

4. **Interface Segregation Principle (ISP)**:  
   * Specific interfaces for each repository (WalletRepository, TransactionRepository)

5. **Dependency Inversion Principle (DIP)**:  
   * High-level modules depend on abstractions (interfaces) rather than concrete implementations
   * Dependency injection used throughout

### Design Patterns Implemented:

1. **Repository Pattern**: Abstract data access logic
2. **Service Layer Pattern**: Encapsulate business logic
3. **Factory Pattern**: Location generation
4. **Strategy Pattern**: WalletRank calculation algorithm
5. **DTO Pattern**: Data transfer objects for API communication
6. **Exception Handler Pattern**: Centralized exception handling

---

## Tech Stack

* **Backend Framework**: Spring Boot 3.2.0
* **Database**: MongoDB (hosted on MongoDB Atlas)
* **ORM**: Spring Data MongoDB
* **Build Tool**: Maven
* **Java Version**: 17
* **Validation**: Jakarta Validation
* **Utilities**: Lombok, MapStruct
* **Environment Variables**: Spring Boot Configuration

---

## Setup Instructions

### Prerequisites

1. Install **Java 17** or higher: [Download Java](https://www.oracle.com/java/technologies/downloads/)
2. Install **Maven 3.6+**: [Download Maven](https://maven.apache.org/download.cgi)
3. Install **MongoDB Atlas** account: [MongoDB Atlas](https://www.mongodb.com/cloud/atlas)
4. Install **Postman** for API testing: [Download Postman](https://www.postman.com/downloads/)

### Steps to Run Locally

1. **Clone the Repository**:  
   ```bash
   git clone https://github.com/Mohammad-Riyazuddin/CounterParty-Risk-Assesment-with-WalletRank.git
   cd CounterParty-Risk-Assesment-with-WalletRank
   ```

2. **Set Up Environment Variables** (REQUIRED):  
   ⚠️ **IMPORTANT**: Never commit your MongoDB credentials to the repository!
   
   **Option 1: Using `.env` file (Recommended for local development)**
   * Copy the `env.example` file to `.env` in the root directory:
   ```bash
   cp env.example .env
   ```
   * Edit the `.env` file and replace `<username>`, `<password>`, and `<dbname>` with your actual MongoDB Atlas credentials:
   ```bash
   # .env file (this file is already in .gitignore and will NOT be committed)
   MONGO_URI=mongodb+srv://<username>:<password>@cluster0.mongodb.net/<dbname>?retryWrites=true&w=majority
   PORT=3000
   ```
   * The application will automatically load the `.env` file on startup
   * ⚠️ **IMPORTANT**: The `.env` file is already in `.gitignore`, so it won't be committed to GitHub
   
   **Option 2: Using System Environment Variables**
   * **Windows (PowerShell)**:
     ```powershell
     $env:MONGO_URI="mongodb+srv://<username>:<password>@cluster0.mongodb.net/<dbname>?retryWrites=true&w=majority"
     $env:PORT="3000"
     ```
   * **Windows (Command Prompt)**:
     ```cmd
     set MONGO_URI=mongodb+srv://<username>:<password>@cluster0.mongodb.net/<dbname>?retryWrites=true&w=majority
     set PORT=3000
     ```
   * **Linux/Mac**:
     ```bash
     export MONGO_URI="mongodb+srv://<username>:<password>@cluster0.mongodb.net/<dbname>?retryWrites=true&w=majority"
     export PORT=3000
     ```
   
   **Option 3: IDE Configuration (IntelliJ IDEA / Eclipse)**
   * Set environment variables in your IDE's run configuration
   * Add `MONGO_URI` and `PORT` to the environment variables section
   * In IntelliJ IDEA: Run → Edit Configurations → Environment variables → Add `MONGO_URI` and `PORT`
   
   ⚠️ **Note**: The `MONGO_URI` environment variable is **REQUIRED**. The application will fail to start if it's not set.

3. **Build the Project**:  
   ```bash
   mvn clean install
   ```

4. **Run the Server**:  
   ```bash
   mvn spring-boot:run
   ```
   * The server will start on `http://localhost:3000`

5. **Test the APIs**:  
   * Use Postman or cURL to test the endpoints (see [Testing with Postman](#testing-with-postman))

---

## API Documentation

### Base URL

```
http://localhost:3000
```

### Endpoints

#### 1. Create a Wallet

* **HTTP Method**: `POST`
* **Endpoint**: `/wallets`
* **Request Body** (JSON):  
  ```json
  {
    "balance": 100
  }
  ```
* **Response** (201 Created):  
  ```json
  {
    "message": "Wallet created",
    "wallet_id": "generated_wallet_id"
  }
  ```

#### 2. Create a Transaction

* **HTTP Method**: `POST`
* **Endpoint**: `/transactions`
* **Request Body** (JSON):  
  ```json
  {
    "sender_id": "sender_wallet_id",
    "receiver_id": "receiver_wallet_id",
    "amount": 50
  }
  ```
* **Response** (201 Created):  
  ```json
  {
    "message": "Transaction successful"
  }
  ```

#### 3. Get Wallet Details

* **HTTP Method**: `GET`
* **Endpoint**: `/wallets/:id`
* **Full URL**: `http://localhost:3000/wallets/:id`
* **Response** (200 OK):  
  ```json
  {
    "id": "wallet_id",
    "balance": 50,
    "location": "latitude,longitude",
    "risk_score": 0.5
  }
  ```

#### 4. List All Wallets

* **HTTP Method**: `GET`
* **Endpoint**: `/wallets`
* **Response** (200 OK):  
  ```json
  [
    {
      "id": "wallet_id_1",
      "balance": 50,
      "location": "latitude,longitude",
      "risk_score": 0.5
    },
    {
      "id": "wallet_id_2",
      "balance": 150,
      "location": "latitude,longitude",
      "risk_score": 0.6
    }
  ]
  ```

---

## Testing with Postman

### 1. Create a Wallet

* **Method**: `POST`
* **URL**: `http://localhost:3000/wallets`
* **Headers**: `Content-Type: application/json`
* **Body** (raw JSON):  
  ```json
  {
    "balance": 100
  }
  ```

### 2. Create a Transaction

* **Method**: `POST`
* **URL**: `http://localhost:3000/transactions`
* **Headers**: `Content-Type: application/json`
* **Body** (raw JSON):  
  ```json
  {
    "sender_id": "sender_wallet_id",
    "receiver_id": "receiver_wallet_id",
    "amount": 50
  }
  ```

### 3. Get Wallet Details

* **Method**: `GET`
* **URL**: `http://localhost:3000/wallets/:id`
* Replace `:id` with the actual wallet ID

### 4. List All Wallets

* **Method**: `GET`
* **URL**: `http://localhost:3000/wallets`

---

## Project Structure

```
src/main/java/com/walletrank/
├── api/
│   ├── controller/          # REST Controllers
│   │   ├── WalletController.java
│   │   └── TransactionController.java
│   ├── dto/                 # Data Transfer Objects
│   │   ├── WalletCreateRequest.java
│   │   ├── WalletCreateResponse.java
│   │   ├── WalletResponse.java
│   │   ├── TransactionCreateRequest.java
│   │   └── TransactionCreateResponse.java
│   └── exception/           # Exception Handling
│       └── GlobalExceptionHandler.java
├── config/                  # Configuration Classes
│   └── CorsConfig.java
├── domain/
│   ├── model/              # Domain Entities
│   │   ├── Wallet.java
│   │   └── Transaction.java
│   └── repository/         # Repository Interfaces
│       ├── WalletRepository.java
│       └── TransactionRepository.java
├── service/                # Business Logic Layer
│   ├── WalletService.java
│   ├── TransactionService.java
│   ├── WalletRankCalculator.java
│   └── LocationGenerator.java
└── WalletRankApplication.java  # Main Application Class
```

---

## Future Enhancements

1. **Frontend Integration**:  
   * Use `globe.gl` to visualize wallets and transactions on a 3D globe  
   * Highlight transaction lines based on risk levels (green, yellow, red)

2. **Anomaly Detection**:  
   * Implement machine learning models to detect suspicious wallet behavior

3. **Multi-Currency Support**:  
   * Extend the system to support multiple cryptocurrencies (e.g., Bitcoin, Ethereum)

4. **Real-Time Updates**:  
   * Use WebSocket or Server-Sent Events (SSE) for real-time updates to the frontend

5. **User Authentication**:  
   * Add user accounts to allow users to manage their wallets

6. **Caching**:  
   * Implement Redis for caching frequently accessed wallet data

7. **API Rate Limiting**:  
   * Add rate limiting to prevent abuse

8. **Comprehensive Testing**:  
   * Add unit tests, integration tests, and end-to-end tests

---

## Contributing

We welcome contributions! To contribute:

1. Fork the repository
2. Create a new branch (`git checkout -b feature/YourFeatureName`)
3. Commit your changes (`git commit -m 'Add some feature'`)
4. Push to the branch (`git push origin feature/YourFeatureName`)
5. Open a pull request

---

## License

This project is licensed under the **Apache License 2.0**. See the LICENSE file for details.

---

## Notes

* The MongoDB connection string should be configured in `application.yml` or as an environment variable
* The frontend code remains unchanged and should work seamlessly with this Spring Boot backend
* All API endpoints maintain the same structure as the original Node.js implementation for compatibility
