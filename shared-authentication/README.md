# Common Auth Library

A lightweight, framework-agnostic Java library for handling JWT authentication.

## Features

- JWT generation and validation
- Custom claims support (id, roles, etc.)
- Token expiration handling
- Clear exception handling
- No Spring dependency (usable in any Java backend)

---

## Components

### JwtService

Core service for:
- Generating JWT tokens
- Validating tokens
- Extracting claims (username, id, roles)

### JwtUser

Interface representing a user:
- `getId()`
- `getUsername()`
- `getRoles()` (optional)

Allows integration with any system or microservice.

### JwtProperties

Holds configuration:
- Secret key (Base64 encoded)
- Token expiration time (ms)

### Exceptions

- `InvalidTokenException`
- `TokenExpiredException`
- `UsernameAlreadyExistsException`

---

## Usage

### 1. Create JwtService

```java
String secret = "BASE64_ENCODED_SECRET";
long expiration = 3600000; // 1 hour

JwtService jwtService = new JwtService(secret, expiration);
```