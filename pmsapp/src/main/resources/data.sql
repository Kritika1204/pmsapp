-- Insert Departments
INSERT INTO departments (name, budget) VALUES 
('Engineering', 1000000.00),
('Marketing', 500000.00),
('Sales', 750000.00),
('HR', 300000.00);

-- Insert Employees
INSERT INTO employees (name, email, department_id, date_of_joining, salary, manager_id) VALUES 
('Kritika', 'kritika.garg@company.com', 1, '2020-01-15', 95000.00, NULL),
('Manohar', 'manohar.gandhi@company.com', 1, '2021-03-10', 85000.00, 1),
('Manvi', 'manvi.jain@company.com', 1, '2022-06-01', 75000.00, 1),
('Sarah', 'sarah.jain@company.com', 2, '2020-08-20', 70000.00, NULL),
('Deepak', 'deepak.gupta@company.com', 2, '2021-11-15', 65000.00, 4),
('Hema Nayal', 'hema.nayal@company.com', 3, '2019-05-10', 80000.00, NULL),
('Vidit Tyagi', 'vidit.tyagi@company.com', 3, '2022-02-28', 60000.00, 6),
('Hartej Singh', 'hartej.singh@company.com', 4, '2021-09-05', 55000.00, NULL);

-- Insert Projects
INSERT INTO projects (name, start_date, end_date, department_id) VALUES 
('Web Platform Redesign', '2023-01-01', '2023-12-31', 1),
('Mobile App Development', '2023-03-15', '2024-03-15', 1),
('Marketing Campaign Q1', '2023-01-01', '2023-03-31', 2),
('Sales Automation', '2023-02-01', '2023-08-31', 3),
('HR Management System', '2023-04-01', '2024-01-31', 4);

-- Insert Employee-Project assignments
INSERT INTO employee_projects (employee_id, project_id, assigned_date, role) VALUES 
(1, 1, '2023-01-01', 'Tech Lead'),
(2, 1, '2023-01-01', 'Senior Developer'),
(3, 1, '2023-01-15', 'Developer'),
(1, 2, '2023-03-15', 'Architect'),
(2, 2, '2023-03-15', 'Lead Developer'),
(4, 3, '2023-01-01', 'Campaign Manager'),
(5, 3, '2023-01-01', 'Marketing Specialist'),
(6, 4, '2023-02-01', 'Sales Lead'),
(7, 4, '2023-02-01', 'Sales Representative'),
(8, 5, '2023-04-01', 'Project Manager');

-- Insert Performance Reviews
INSERT INTO performance_reviews (employee_id, review_date, score, review_comments) VALUES 
(1, '2023-01-15', 9.2, 'Excellent technical leadership and project delivery'),
(1, '2023-07-15', 9.0, 'Consistent high performance and mentoring'),
(1, '2022-07-15', 8.8, 'Strong technical skills and team collaboration'),
(2, '2023-01-15', 8.5, 'Great coding skills and reliability'),
(2, '2023-07-15', 8.7, 'Improved leadership qualities'),
(2, '2022-07-15', 8.3, 'Solid performance with room for growth'),
(3, '2023-01-15', 7.8, 'Good progress as junior developer'),
(3, '2023-07-15', 8.1, 'Showing improvement and learning quickly'),
(4, '2023-01-15', 8.9, 'Outstanding marketing campaign results'),
(4, '2023-07-15', 9.1, 'Exceptional creativity and execution'),
(5, '2023-01-15', 7.5, 'Meeting expectations with good potential'),
(5, '2023-07-15', 7.8, 'Steady improvement in campaign management'),
(6, '2023-01-15', 8.6, 'Strong sales performance and client relationships'),
(6, '2023-07-15', 8.4, 'Consistent sales targets achievement'),
(7, '2023-01-15', 7.2, 'New hire showing promise'),
(7, '2023-07-15', 7.6, 'Improving sales techniques and results'),
(8, '2023-01-15', 8.0, 'Good organizational skills and HR knowledge'),
(8, '2023-07-15', 8.2, 'Effective project management and team coordination');