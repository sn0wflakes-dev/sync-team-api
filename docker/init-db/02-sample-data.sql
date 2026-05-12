--
-- SyncTeam Sample Data (Optional)
-- This script populates the database with sample data for development/testing
--

SET search_path TO syncteam;

--
-- Sample Users
--
INSERT INTO syncteam.users (user_id, first_name, last_name, username, password, email, is_verified) VALUES
('072df530-471a-42bb-90aa-d6e298d4ea7d', 'Test', 'User', 'testuser123', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'testuser@example.com', true),
('bd5b8a05-7bb5-4a41-897d-19e186da76ae', 'Demo', 'User', 'testuser456', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'demouser@example.com', true),
('f47ac10b-58cc-4372-a567-0e02b2c3d479', 'John', 'Doe', 'johndoe', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'john.doe@example.com', true),
('6ba7b810-9dad-11d1-80b4-00c04fd430c8', 'Jane', 'Smith', 'janesmith', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'jane.smith@example.com', true),
('6ba7b811-9dad-11d1-80b4-00c04fd430c8', 'Alice', 'Johnson', 'alicejohnson', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'alice.johnson@example.com', true)
ON CONFLICT (user_id) DO NOTHING;

--
-- Sample Profiles
--
INSERT INTO syncteam.profiles (profile_id, bio, role) VALUES
('072df530-471a-42bb-90aa-d6e298d4ea7d', 'Full-stack developer with 5+ years experience in Spring Boot and React', 'Full-stack Developer'),
('bd5b8a05-7bb5-4a41-897d-19e186da76ae', 'UI/UX designer passionate about creating beautiful user experiences', 'UI/UX Designer'),
('f47ac10b-58cc-4372-a567-0e02b2c3d479', 'DevOps engineer specializing in cloud infrastructure and CI/CD', 'DevOps Engineer'),
('6ba7b810-9dad-11d1-80b4-00c04fd430c8', 'Product manager with background in agile methodologies', 'Product Manager'),
('6ba7b811-9dad-11d1-80b4-00c04fd430c8', 'Data scientist focused on machine learning and analytics', 'Data Scientist')
ON CONFLICT (profile_id) DO NOTHING;

--
-- Sample Teams
--
INSERT INTO syncteam.teams (team_id, team_name, description, max_members, owner_id, tags) VALUES
('a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'Web Development Team', 'Building modern web applications using React and Spring Boot', 5, '072df530-471a-42bb-90aa-d6e298d4ea7d', 'React,Spring Boot,JavaScript,Java'),
('b2c3d4e5-f6g7-8901-bcde-f23456789012', 'Mobile App Team', 'Creating cross-platform mobile applications', 4, 'bd5b8a05-7bb5-4a41-897d-19e186da76ae', 'React Native,Flutter,Mobile Development'),
('c3d4e5f6-g7h8-9012-cdef-345678901234', 'Data Analytics Team', 'Working on data science and machine learning projects', 6, '6ba7b811-9dad-11d1-80b4-00c04fd430c8', 'Python,Machine Learning,Data Science,Analytics')
ON CONFLICT (team_id) DO NOTHING;

--
-- Sample Team Members
--
INSERT INTO syncteam.team_members (team_id, user_id, status) VALUES
-- Web Development Team
('a1b2c3d4-e5f6-7890-abcd-ef1234567890', '072df530-471a-42bb-90aa-d6e298d4ea7d', 'joined'), -- Owner
('a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'f47ac10b-58cc-4372-a567-0e02b2c3d479', 'joined'), -- DevOps member
('a1b2c3d4-e5f6-7890-abcd-ef1234567890', '6ba7b810-9dad-11d1-80b4-00c04fd430c8', 'requested'), -- Pending request

-- Mobile App Team
('b2c3d4e5-f6g7-8901-bcde-f23456789012', 'bd5b8a05-7bb5-4a41-897d-19e186da76ae', 'joined'), -- Owner
('b2c3d4e5-f6g7-8901-bcde-f23456789012', '072df530-471a-42bb-90aa-d6e298d4ea7d', 'joined'), -- Cross-team member

-- Data Analytics Team  
('c3d4e5f6-g7h8-9012-cdef-345678901234', '6ba7b811-9dad-11d1-80b4-00c04fd430c8', 'joined'), -- Owner
('c3d4e5f6-g7h8-9012-cdef-345678901234', '6ba7b810-9dad-11d1-80b4-00c04fd430c8', 'joined') -- Product Manager
ON CONFLICT (team_id, user_id) DO NOTHING;

--
-- Success message
--
DO $$
BEGIN
    RAISE NOTICE 'Sample data inserted successfully!';
    RAISE NOTICE 'Users: 5 sample users created';
    RAISE NOTICE 'Teams: 3 sample teams created'; 
    RAISE NOTICE 'Team Members: Sample memberships established';
    RAISE NOTICE 'Note: All sample users have password "password" (hashed)';
END $$;