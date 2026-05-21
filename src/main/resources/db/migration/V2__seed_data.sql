-- Password for all users: "password123"
INSERT INTO users (id, name, email, password, role) VALUES
                                                        ('a1b2c3d4-0000-0000-0000-000000000001', 'Admin Manager',   'manager@company.com',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'MANAGER'),
                                                        ('a1b2c3d4-0000-0000-0000-000000000002', 'Budi Santoso',    'budi@company.com',     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'EMPLOYEE'),
                                                        ('a1b2c3d4-0000-0000-0000-000000000003', 'Siti Rahayu',     'siti@company.com',     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'EMPLOYEE'),
                                                        ('a1b2c3d4-0000-0000-0000-000000000004', 'Andi Wijaya',     'andi@company.com',     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'EMPLOYEE');

INSERT INTO leave_balances (employee_id, year, total_quota, used_days, remaining_days) VALUES
                                                                                           ('a1b2c3d4-0000-0000-0000-000000000002', 2026, 12, 0, 12),
                                                                                           ('a1b2c3d4-0000-0000-0000-000000000003', 2026, 12, 0, 12),
                                                                                           ('a1b2c3d4-0000-0000-0000-000000000004', 2026, 12, 0, 12);