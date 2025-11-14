-- V2: Datos iniciales (seed data)
-- Contraseña para todos los usuarios de prueba: "password123" (BCrypt hash)

-- Usuario Admin (PM)
INSERT INTO users (email, name, password_hash, role, active) VALUES
('admin@grandline.pe', 'Carlos Admin', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqF7gDpVqh5v8g7Y8AhvLvQS0Cm8e', 'ADMIN', true);

-- Desarrolladores
INSERT INTO users (email, name, password_hash, role, active) VALUES
('dev1@grandline.pe', 'María Developer', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqF7gDpVqh5v8g7Y8AhvLvQS0Cm8e', 'DEV', true),
('dev2@grandline.pe', 'Juan Developer', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqF7gDpVqh5v8g7Y8AhvLvQS0Cm8e', 'DEV', true);

-- Clientes
INSERT INTO users (email, name, password_hash, role, active) VALUES
('cliente1@empresa.com', 'Pedro Cliente', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqF7gDpVqh5v8g7Y8AhvLvQS0Cm8e', 'CLIENT', true),
('cliente2@negocio.com', 'Ana Cliente', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqF7gDpVqh5v8g7Y8AhvLvQS0Cm8e', 'CLIENT', true);

-- Proyectos
INSERT INTO projects (name, client_code, description, active, client_owner_id) VALUES
('Ecommerce V1', 'ECO-001', 'Plataforma de comercio electrónico para Empresa S.A.', true, 4),
('Dashboard Analytics', 'DASH-002', 'Panel de métricas y reportes para Negocio S.R.L.', true, 5),
('ERP Inventarios', 'ERP-003', 'Sistema de gestión de inventarios', true, 4);

-- Tickets de ejemplo
INSERT INTO tickets (title, description, type, status, priority, project_id, reporter_id, assignee_id, sla_deadline) VALUES
('Error en carrito de compras', 'Al agregar más de 5 productos, el carrito muestra total incorrecto', 'BUG', 'NEW', 'HIGH', 1, 4, NULL, DATE_ADD(NOW(), INTERVAL 1 DAY)),
('Agregar filtro por fecha', 'Necesitamos poder filtrar los reportes por rango de fechas personalizado', 'FEATURE', 'PENDING_APPROVAL', 'NORMAL', 2, 5, NULL, NULL),
('Página de productos no carga', 'La página de listado de productos muestra error 500', 'BUG', 'IN_PROGRESS', 'CRITICAL', 1, 4, 2, DATE_ADD(NOW(), INTERVAL 4 HOUR)),
('Implementar exportar a Excel', 'Exportar reportes del dashboard a formato Excel', 'FEATURE', 'APPROVED', 'LOW', 2, 5, 3, DATE_ADD(NOW(), INTERVAL 5 DAY));

-- Historial de tickets
INSERT INTO ticket_history (old_status, new_status, comment, ticket_id, changed_by_id) VALUES
(NULL, 'NEW', 'Ticket creado', 1, 4),
(NULL, 'NEW', 'Ticket creado', 2, 5),
('NEW', 'PENDING_APPROVAL', 'Feature requiere cotización', 2, 1),
(NULL, 'NEW', 'Ticket creado', 3, 4),
('NEW', 'IN_PROGRESS', 'Asignado a María Developer', 3, 1),
(NULL, 'NEW', 'Ticket creado', 4, 5),
('NEW', 'PENDING_APPROVAL', 'Feature cotizado: 8 horas', 4, 1),
('PENDING_APPROVAL', 'APPROVED', 'Cliente aprobó presupuesto', 4, 5);
