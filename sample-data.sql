-- Sample data for testing CivicFix Backend
-- Run these queries after the application creates the tables

-- Insert a test citizen user
INSERT INTO users (email, password, name, role, is_active, created_at, updated_at) 
VALUES ('citizen@test.com', 'password123', 'Test Citizen', 'CITIZEN', true, NOW(), NOW());

-- Insert a test admin user
INSERT INTO users (email, password, name, role, is_active, created_at, updated_at) 
VALUES ('admin@civicfix.com', 'admin123', 'System Admin', 'ADMIN', true, NOW(), NOW());

-- Insert departments
INSERT INTO departments (name, description, is_active, created_at, updated_at) VALUES
('Roads & Infrastructure', 'Handles road repairs, potholes, streetlights', true, NOW(), NOW()),
('Sanitation', 'Manages garbage collection and drainage', true, NOW(), NOW()),
('Water Supply', 'Water pipeline and supply issues', true, NOW(), NOW());

-- Insert location zones
INSERT INTO location_zones (name, boundaries, created_at, updated_at) VALUES
('Zone 1 - North District', '{"type":"Polygon","coordinates":[[[0,0],[0,1],[1,1],[1,0],[0,0]]]}', NOW(), NOW()),
('Zone 2 - South District', '{"type":"Polygon","coordinates":[[[1,1],[1,2],[2,2],[2,1],[1,1]]]}', NOW(), NOW()),
('Zone 3 - East District', '{"type":"Polygon","coordinates":[[[2,0],[2,1],[3,1],[3,0],[2,0]]]}', NOW(), NOW());

-- Insert issue categories
INSERT INTO issue_categories (name, department_id, sla_hours, icon, color, created_at, updated_at) VALUES
('Pothole', 1, 48, 'road', '#FF5722', NOW(), NOW()),
('Street Light', 1, 72, 'light', '#FFC107', NOW(), NOW()),
('Garbage Overflow', 2, 24, 'trash', '#4CAF50', NOW(), NOW()),
('Drain Blockage', 2, 48, 'drain', '#2196F3', NOW(), NOW()),
('Water Leakage', 3, 24, 'water', '#00BCD4', NOW(), NOW());

-- Note: To create officers, you'll need the user IDs generated after inserting officer users
-- Example (run after creating officer users through the API):
-- INSERT INTO officers (user_id, department_id, location_zone_id, created_at, updated_at) 
-- VALUES (3, 1, 1, NOW(), NOW());
