# Authentication & Authorization Guide

## Overview

CivicFix uses JWT (JSON Web Token) authentication with role-based access control.

---

## Roles

1. **CITIZEN** - Can report and track their own issues
2. **OFFICER** - Can manage assigned issues in their zone/department
3. **ADMIN** - Full system access

---

## Quick Start

### 1. Register as Citizen

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "citizen@test.com",
    "password": "password123",
    "name": "John Doe"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "userId": 1,
  "email": "citizen@test.com",
  "name": "John Doe",
  "role": "CITIZEN"
}
```

**Save the token!**

### 2. Use Token in Requests

```bash
curl -X GET http://localhost:8080/api/citizen/issues \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

---

## Creating Admin User

Admins must be created manually in the database:

```sql
INSERT INTO users (email, password, name, role, is_active, created_at, updated_at) 
VALUES (
  'admin@civicfix.com',
  '$2a$10$slYQmyNdGzTn7ZLBXBChFOC9f6kFjAqPhccnP6DxlWXx2lPk1C3G6',
  'System Admin',
  'ADMIN',
  true,
  NOW(),
  NOW()
);
```

**Password:** `admin123`

Then login:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@civicfix.com",
    "password": "admin123"
  }'
```

---

## Creating Officer Users

Officers are created by admins through the API:

```bash
curl -X POST http://localhost:8080/api/admin/officers \
  -H "Authorization: Bearer <ADMIN_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "officer@roads.gov",
    "password": "officer123",
    "name": "John Officer",
    "departmentId": 1,
    "locationZoneId": 1
  }'
```

The officer can then login normally.

---

## Password Encryption

All passwords are encrypted using BCrypt before storage.

**Never stored in plain text!**

To generate BCrypt hash (for manual DB inserts):
```bash
# Use online BCrypt generator or:
# In Java/Spring Boot app:
passwordEncoder.encode("your_password")
```

---

## Token Expiration

- **Duration:** 24 hours
- **After expiration:** User must login again
- **No refresh token:** Must re-authenticate

---

## Access Control Matrix

| Endpoint Pattern | CITIZEN | OFFICER | ADMIN |
|-----------------|---------|---------|-------|
| /api/auth/** | ✅ Public | ✅ Public | ✅ Public |
| /api/citizen/** | ✅ Yes | ❌ No | ✅ Yes |
| /api/officer/** | ❌ No | ✅ Yes | ✅ Yes |
| /api/admin/** | ❌ No | ❌ No | ✅ Yes |

---

## Common Auth Errors

### 401 Unauthorized
**Cause:** Missing or invalid token

**Solutions:**
- Include `Authorization: Bearer <token>` header
- Check token is not expired
- Login again to get new token

### 403 Forbidden
**Cause:** User doesn't have required role

**Solutions:**
- Verify you're using correct role account
- CITIZEN cannot access /api/officer/** endpoints
- OFFICER cannot access /api/admin/** endpoints
- Only ADMIN has full access

### Email Already Exists
**Cause:** Trying to register with existing email

**Solution:**
- Use different email
- Or login with existing account

---

## Security Best Practices

✅ **DO:**
- Store token securely (localStorage/sessionStorage in frontend)
- Include token in Authorization header
- Use HTTPS in production
- Logout to clear token

❌ **DON'T:**
- Share tokens between users
- Store tokens in URL parameters
- Use same password for multiple accounts
- Commit tokens to version control

---

## Testing Authentication

### Postman Setup

1. **Register/Login** to get token
2. **Add to Collection Variables:**
   - Variable: `token`
   - Value: `<your_token>`
3. **Set Authorization:**
   - Type: Bearer Token
   - Token: `{{token}}`

### cURL Examples

**With Token:**
```bash
curl -X GET http://localhost:8080/api/citizen/issues \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@test.com","password":"password123"}'
```

---

## Troubleshooting

**Q: How do I get my user ID?**
A: Call GET /api/auth/me with your token

**Q: Can I change my password?**
A: Not implemented yet. Manually update in database or add endpoint.

**Q: Token expired, what now?**
A: Login again to get new token. Token lasts 24 hours.

**Q: How to test different roles?**
A: Create separate accounts for each role and switch tokens.

---

## JWT Token Structure

The token contains:
```json
{
  "sub": "user@test.com",
  "iat": 1234567890,
  "exp": 1234654290
}
```

- `sub` - User email
- `iat` - Issued at timestamp
- `exp` - Expiration timestamp

**Encoded as:** `header.payload.signature`

---

## Summary

1. **Register** or **Login** to get token
2. **Include token** in all authenticated requests
3. **Respect role boundaries** - CITIZEN/OFFICER/ADMIN
4. **Token expires** in 24 hours
5. **Re-login** when expired

Done! 🎉
