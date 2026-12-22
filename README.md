# Grocery POS System

A full-stack Point of Sale (POS) system designed to simplify grocery store operations through centralized product management, barcode scanning, inventory tracking, and sales management.

**Status:** In Development

## Overview

Grocery POS is a software project designed to modernize the daily operations of a small grocery store. It provides a web-based management interface, a backend REST API, and a mobile application for convenient store operations.

The system is designed for local network deployment, allowing multiple devices to communicate with a central backend without requiring permanent internet access.

## Architecture

```mermaid
flowchart TB
    W[Web Application - React]
    M[Mobile Application - React Native]
    B[Backend API - Spring Boot]
    D[(MySQL Database)]
    I[Docker Infrastructure]

    W --> B
    M --> B
    B --> D
    I -. manages .-> B
    I -. manages .-> D
```

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Frontend | React, JavaScript, Tailwind CSS |
| Mobile | React Native, Expo |
| Database | MySQL |
| Authentication | Spring Security, JWT |
| Infrastructure | Docker, Docker Compose |
| API Communication | REST API |

## Project Structure

```text
grocery-pos/
│
├── infrastructure/    # Docker and infrastructure configuration
│
├── pos-backend/       # Spring Boot REST API
│
├── pos-web/           # React web application
│
├── pos-mobile/        # React Native mobile application
│
└── README.md
```

## Core Features

### Product Management
- Create and manage products.
- Store product names, barcodes, categories, and prices.
- Track product inventory and stock quantities.
- Support bulk product imports.
- Manage product information through the web interface.

### Authentication and Security
- User authentication.
- JWT-based authentication.
- Password encryption.
- Protected API endpoints.

### Mobile Application
- Mobile interface built with React Native and Expo.
- Barcode scanning using the device camera.
- Product lookup through barcode scanning.

### Inventory and Sales
- Centralized inventory management.
- Planned sales processing and stock updates.
- Sales history and business reporting.

## Getting Started

### Prerequisites

Make sure you have installed:

- Java 21
- Node.js and npm
- Docker Desktop
- Git

### 1. Clone the repository

```bash
git clone https://github.com/tunaunglin-ghimire/grocery-pos.git

cd grocery-pos
```

### 2. Start the infrastructure

```bash
cd infrastructure

docker compose up -d
```

Check the running containers:

```bash
docker compose ps
```

### 3. Run the backend

Open the `pos-backend` directory in IntelliJ IDEA.

Configure your database connection using your local environment configuration, then run the Spring Boot application.

Backend default address:

```text
http://localhost:8080
```

### 4. Run the web application

```bash
cd pos-web

npm install

npm run dev
```

Open the local URL displayed by Vite in your browser.

### 5. Run the mobile application

```bash
cd pos-mobile

npm install

npx expo start
```

Configure the API base URL to point to your backend's LAN IP address when testing from a physical phone.

## Project Goals

- Build a reliable POS solution for small grocery stores.
- Simplify product and inventory management.
- Integrate barcode scanning into everyday store operations.
- Support multiple devices over a local network.
- Improve sales tracking and business insights.
- Explore AI-driven business analytics using historical sales data.

## Future Improvements

- Complete sales and checkout workflows.
- Support cash, mobile payments, and credit transactions.
- Customer and debt management.
- Sales analytics and reporting dashboards.
- Improved concurrent transaction handling.
- AI-powered demand forecasting and inventory insights.

## Author

**Tun Aung Lin (Arzuro)**

Computer Science Student | Software Developer

GitHub: https://github.com/tunaunglin-ghimire

---

*This project is actively being developed as a practical software engineering project, with a focus on backend development, full-stack architecture, and real-world business applications.*