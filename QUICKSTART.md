# 🚀 QUICKSTART GUIDE

## Step-by-Step Setup (5 minutes)

### 1️⃣ Prerequisites Check
```bash
java -version    # Should be Java 17+
mvn -version     # Should be Maven 3.6+
mysql -V         # Should be MySQL 8.0+
```

### 2️⃣ Database Setup
```sql
-- Login to MySQL
mysql -u root -p

-- Create database
CREATE DATABASE civicfix_db;

-- Exit MySQL
exit;
```

### 3️⃣ Configure Application
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 4️⃣ Run Application
```bash
# Navigate to project folder
cd civicfix-backend

# Build project
mvn clean install

# Run application
mvn spring-boot:run
```

**Server will start on:** `http://localhost:8080`

---

## 🧪 Test with Sample Data

### Option 1: Using Postman/curl

#### Create Department
```bash
curl -X POST http://localhost:8080/api/admin/departments \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Roads Department",
    "description": "Handles road repairs"
  }'
```

#### Create Zone
```bash
curl -X POST http://localhost:8080/api/admin/zones \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Zone 1 - Downtown",
    "boundaries": "{\"type\":\"Polygon\"}"
  }'
```

#### Get All Departments
```bash
curl http://localhost:8080/api/admin/departments
```

### Option 2: Using MySQL Sample Data

```bash
# Run sample data script
mysql -u root -p civicfix_db < sample-data.sql
```

---

## ✅ Verify Setup

### Check if server is running:
```bash
curl http://localhost:8080/api/admin/departments
```

**Expected Response:** `[]` or list of departments

### Check database tables:
```sql
mysql -u root -p civicfix_db

SHOW TABLES;
-- Should show: departments, users, issues, etc.

SELECT * FROM departments;
```

---

## 📁 Project Files Summary

**Total Files:** 42

- **Entities:** 8 (User, Department, IssueCategory, LocationZone, Officer, Issue, IssueStatusHistory, IssueComment)
- **Repositories:** 8
- **Services:** 6
- **Controllers:** 6
- **DTOs:** 6
- **Config Files:** 3 (pom.xml, application.properties, .gitignore)

---

## 🎯 Ready to Test!

### Test Sequence:
1. ✅ Create Department
2. ✅ Create Zone
3. ✅ Create Category (needs department)
4. ✅ Create Officer (needs department + zone)
5. ✅ Create Issue (needs category + zone + citizen user)

### Common URLs:
- Departments: `http://localhost:8080/api/admin/departments`
- Categories: `http://localhost:8080/api/admin/categories`
- Zones: `http://localhost:8080/api/admin/zones`
- Officers: `http://localhost:8080/api/admin/officers`
- Issues: `http://localhost:8080/api/citizen/issues`

---

## ⚠️ Troubleshooting

**Port already in use?**
Change port in application.properties:
```properties
server.port=8081
```

**Can't connect to database?**
- Check MySQL is running: `sudo service mysql status`
- Verify credentials in application.properties

**Maven build fails?**
```bash
mvn clean install -U
```

---

## 🎉 Success Indicators

✅ Server starts without errors  
✅ Can access http://localhost:8080/api/admin/departments  
✅ Database tables created automatically  
✅ Can create and retrieve departments  

**Once these work, you're ready for Step 2: Authentication!**
