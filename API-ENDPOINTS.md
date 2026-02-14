# Complete API Endpoints Documentation

## Base URL
```
http://localhost:8080
```

---

## 🔓 Authentication Endpoints (No Auth Required)

### 1. Register Citizen
```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "citizen@test.com",
  "password": "password123",
  "name": "John Doe"
}

Response: 201 Created
{
  "token": "eyJhbGc...",
  "type": "Bearer",
  "userId": 1,
  "email": "citizen@test.com",
  "name": "John Doe",
  "role": "CITIZEN"
}
```

### 2. Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@test.com",
  "password": "password123"
}

Response: 200 OK
{
  "token": "eyJhbGc...",
  "type": "Bearer",
  "userId": 1,
  "email": "user@test.com",
  "name": "John Doe",
  "role": "CITIZEN"
}
```

### 3. Get Categories (Public)
```http
GET /api/citizen/categories

Response: 200 OK
[
  {
    "id": 1,
    "name": "Pothole",
    "departmentId": 1,
    "departmentName": "Roads",
    "slaHours": 48,
    "icon": "road",
    "color": "#FF5722"
  }
]
```

---

## 🔐 Authenticated Endpoints (Require Token)

**Add to all requests:**
```
Authorization: Bearer <your_token_here>
```

---

## 👤 User Profile Endpoints

### 4. Get Current User
```http
GET /api/auth/me
Authorization: Bearer <token>

Response: 200 OK
{
  "id": 1,
  "email": "user@test.com",
  "name": "John Doe",
  "role": "CITIZEN",
  "isActive": true,
  "createdAt": "2024-01-01T10:00:00"
}
```

### 5. Update Profile
```http
PUT /api/auth/profile
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "John Updated"
}

Response: 200 OK
{
  "id": 1,
  "email": "user@test.com",
  "name": "John Updated",
  "role": "CITIZEN"
}
```

---

## 👨‍👩‍👧‍👦 CITIZEN Endpoints (Requires ROLE_CITIZEN)

### Issues

#### 6. Create Issue
```http
POST /api/citizen/issues
Authorization: Bearer <citizen_token>
Content-Type: application/json

{
  "title": "Large pothole on Main St",
  "description": "Deep pothole causing damage",
  "categoryId": 1,
  "latitude": 13.0827,
  "longitude": 80.2707,
  "address": "Main Street, Downtown"
}

Response: 201 Created
{
  "id": 1,
  "title": "Large pothole on Main St",
  "status": "REPORTED",
  "citizenId": 1,
  "reportedAt": "2024-01-01T10:00:00"
}
```

#### 7. Get My Issues
```http
GET /api/citizen/issues
Authorization: Bearer <citizen_token>

Response: 200 OK
[
  {
    "id": 1,
    "title": "Large pothole",
    "status": "ASSIGNED",
    "reportedAt": "2024-01-01T10:00:00"
  }
]
```

#### 8. Get Issue Details
```http
GET /api/citizen/issues/1
Authorization: Bearer <citizen_token>

Response: 200 OK
{
  "id": 1,
  "title": "Large pothole",
  "description": "Deep pothole",
  "status": "IN_PROGRESS",
  "assignedOfficerName": "Officer John"
}
```

#### 9. Delete Issue
```http
DELETE /api/citizen/issues/1
Authorization: Bearer <citizen_token>

Response: 204 No Content
```

### Comments

#### 10. Add Comment
```http
POST /api/citizen/issues/1/comments
Authorization: Bearer <citizen_token>
Content-Type: application/json

{
  "commentText": "This is still not fixed"
}

Response: 201 Created
{
  "id": 1,
  "commentText": "This is still not fixed",
  "userName": "John Doe",
  "createdAt": "2024-01-01T10:00:00"
}
```

#### 11. Get Comments
```http
GET /api/citizen/issues/1/comments
Authorization: Bearer <citizen_token>

Response: 200 OK
[
  {
    "id": 1,
    "commentText": "Working on it",
    "userName": "Officer John",
    "createdAt": "2024-01-01T11:00:00"
  }
]
```

### Dashboard

#### 12. Get Dashboard Stats
```http
GET /api/citizen/dashboard/stats?citizenId=1
Authorization: Bearer <citizen_token>

Response: 200 OK
{
  "total": 10,
  "reported": 2,
  "assigned": 3,
  "inProgress": 3,
  "resolved": 2
}
```

---

## 🧑‍💼 OFFICER Endpoints (Requires ROLE_OFFICER)

### Profile

#### 13. Get Officer Profile
```http
GET /api/officer/profile
Authorization: Bearer <officer_token>

Response: 200 OK
{
  "id": 1,
  "email": "officer@roads.gov",
  "name": "Officer John",
  "departmentId": 1,
  "departmentName": "Roads",
  "locationZoneId": 1,
  "locationZoneName": "Zone 1"
}
```

#### 14. Get My Zone
```http
GET /api/officer/zone
Authorization: Bearer <officer_token>

Response: 200 OK
{
  "id": 1,
  "name": "Zone 1 - Downtown",
  "boundaries": "{\"type\":\"Polygon\"...}"
}
```

#### 15. Get My Department
```http
GET /api/officer/department
Authorization: Bearer <officer_token>

Response: 200 OK
{
  "id": 1,
  "name": "Roads Department",
  "description": "Handles road issues"
}
```

### Issues

#### 16. Get Assigned Issues
```http
GET /api/officer/issues
Authorization: Bearer <officer_token>

Response: 200 OK
[
  {
    "id": 1,
    "title": "Pothole",
    "status": "ASSIGNED",
    "slaBreach": false,
    "priority": "MEDIUM"
  }
]
```

#### 17. Update Issue Status
```http
PATCH /api/officer/issues/1/status
Authorization: Bearer <officer_token>
Content-Type: application/json

{
  "status": "IN_PROGRESS"
}

Response: 200 OK
{
  "id": 1,
  "status": "IN_PROGRESS",
  "inProgressAt": "2024-01-01T12:00:00"
}
```

#### 18. Add Officer Comment
```http
POST /api/officer/issues/1/comments
Authorization: Bearer <officer_token>
Content-Type: application/json

{
  "commentText": "Working on this issue"
}

Response: 201 Created
```

### Dashboard

#### 19. Get Officer Stats
```http
GET /api/officer/dashboard/stats
Authorization: Bearer <officer_token>

Response: 200 OK
{
  "assigned": 5,
  "inProgress": 3,
  "resolvedToday": 2,
  "resolvedThisWeek": 8,
  "slaBreaches": 1
}
```

#### 20. Get Priority Queue
```http
GET /api/officer/dashboard/priority-queue
Authorization: Bearer <officer_token>

Response: 200 OK
[
  {
    "id": 5,
    "title": "Urgent issue",
    "slaBreach": true,
    "priority": "HIGH"
  }
]
```

---

## 🧑‍💻 ADMIN Endpoints (Requires ROLE_ADMIN)

### Departments

#### 21. Create Department
```http
POST /api/admin/departments
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "name": "Roads Department",
  "description": "Handles road issues"
}

Response: 201 Created
{
  "id": 1,
  "name": "Roads Department",
  "isActive": true
}
```

#### 22. Get All Departments
```http
GET /api/admin/departments
Authorization: Bearer <admin_token>

Response: 200 OK
[...]
```

#### 23-25. Get/Update/Delete Department
```http
GET /api/admin/departments/1
PUT /api/admin/departments/1
DELETE /api/admin/departments/1
```

### Categories

#### 26-30. Category CRUD
```http
POST /api/admin/categories
GET /api/admin/categories
GET /api/admin/categories/1
PUT /api/admin/categories/1
DELETE /api/admin/categories/1
```

### Zones

#### 31-35. Zone CRUD
```http
POST /api/admin/zones
GET /api/admin/zones
GET /api/admin/zones/1
PUT /api/admin/zones/1
DELETE /api/admin/zones/1
```

### Officers

#### 36. Create Officer
```http
POST /api/admin/officers
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "email": "officer@roads.gov",
  "password": "officer123",
  "name": "John Officer",
  "departmentId": 1,
  "locationZoneId": 1
}

Response: 201 Created
{
  "id": 1,
  "email": "officer@roads.gov",
  "departmentName": "Roads"
}
```

#### 37-40. Officer CRUD
```http
GET /api/admin/officers
GET /api/admin/officers/1
PUT /api/admin/officers/1
DELETE /api/admin/officers/1
```

### Issues

#### 41. Get All Issues
```http
GET /api/admin/issues
Authorization: Bearer <admin_token>

Response: 200 OK
[...]
```

#### 42. Reassign Issue
```http
PATCH /api/admin/issues/1/reassign
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "officer_id": 2
}

Response: 200 OK
```

### Dashboard

#### 43. System Stats
```http
GET /api/admin/dashboard/stats
Authorization: Bearer <admin_token>

Response: 200 OK
{
  "totalIssues": 100,
  "resolved": 75,
  "pending": 25,
  "slaBreaches": 5,
  "slaComplianceRate": "95.00%"
}
```

#### 44. Department Stats
```http
GET /api/admin/dashboard/department-stats
Authorization: Bearer <admin_token>

Response: 200 OK
[
  {
    "departmentName": "Roads",
    "totalIssues": 50,
    "resolved": 40,
    "pending": 10
  }
]
```

#### 45. Zone Stats
```http
GET /api/admin/dashboard/zone-stats
Authorization: Bearer <admin_token>

Response: 200 OK
[...]
```

#### 46. Officer Performance
```http
GET /api/admin/dashboard/officer-stats
Authorization: Bearer <admin_token>

Response: 200 OK
[
  {
    "officerName": "John Doe",
    "totalAssigned": 20,
    "resolved": 18,
    "pending": 2
  }
]
```

---

## 📊 HTTP Status Codes

- 200 OK - Success
- 201 Created - Resource created
- 204 No Content - Deleted successfully
- 400 Bad Request - Validation error
- 401 Unauthorized - No/invalid token
- 403 Forbidden - Insufficient permissions
- 404 Not Found - Resource not found
- 500 Internal Server Error - Server error

---

## 🔑 Authentication Headers

All authenticated endpoints require:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

Total: **57 Endpoints**
