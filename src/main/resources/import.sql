-- sedes
INSERT INTO locations (id, name, city, address, opening_time, closing_time) VALUES (1, 'Sede Centro', 'Bogota', 'Calle 10 # 5-20', '07:00:00', '21:00:00');
INSERT INTO locations (id, name, city, address, opening_time, closing_time) VALUES (2, 'Sede Cabecera', 'Bucaramanga', 'Carrera 35 # 48-12', '08:00:00', '20:00:00');
-- equipamiento
INSERT INTO equipment (id, name) VALUES (1, 'Proyector');
INSERT INTO equipment (id, name) VALUES (2, 'Tablero');
INSERT INTO equipment (id, name) VALUES (3, 'Videoconferencia');
INSERT INTO equipment (id, name) VALUES (4, 'Monitor externo');
-- salas, la 6 esta inactiva
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (1, 'Sala Andes', 'MEETING_ROOM', 8, 40000.00, 1, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (2, 'Sala Caribe', 'MEETING_ROOM', 12, 60000.00, 1, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (3, 'Oficina Pacifico', 'PRIVATE_OFFICE', 4, 30000.00, 1, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (4, 'Puesto Flexible', 'DESK', 1, 8000.00, 1, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (5, 'Sala Nevado', 'MEETING_ROOM', 6, 40000.00, 1, 2);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (6, 'Oficina Llanos', 'PRIVATE_OFFICE', 3, 25000.00, 0, 2);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (7, 'Puesto Ventana', 'DESK', 1, 7000.00, 1, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (2, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (2, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (2, 3);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (3, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (4, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 3);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (6, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (7, 4);
-- servicios adicionales
INSERT INTO additional_services (id, name, unit_price) VALUES (1, 'Cafe', 5000.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (2, 'Refrigerio', 12000.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (3, 'Impresion', 500.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (4, 'Parqueadero', 8000.00);
-- planes
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (1, 'Basico', 5, 10, 3);
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (2, 'Profesional', 10, 20, 8);
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (3, 'Empresarial', 30, 30, 20);
-- cuentas, claves en BCrypt: admin123, recep123, ana123, luis123
INSERT INTO user_accounts (id, username, password, role) VALUES (1, 'admin', '$2a$10$vsTEtMUsjFbW.tr.Zu6fBubaY/BVdYHY2GZvdjpL5VjZZSkurwTCa', 'ADMIN');
INSERT INTO user_accounts (id, username, password, role) VALUES (2, 'recepcion', '$2a$10$hkfjLXli5Gc26M3rC8CI8esAU9a/j33VIK1kZ9VbTYUK5XBPQZXMO', 'RECEPTIONIST');
INSERT INTO user_accounts (id, username, password, role) VALUES (3, 'ana', '$2a$10$VHNmiTZrDdCZ7UKormjG8OFr5.BW429PFrRWgjpmm8TQWrS8Tneou', 'MEMBER');
INSERT INTO user_accounts (id, username, password, role) VALUES (4, 'luis', '$2a$10$TdFiwNkYTwMgi70az0oaiecvPZ5eNqYRFhhTrVv1f76dk30kWs6WO', 'MEMBER');
-- miembros, el 4 esta suspendido
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (1, '1001', 'Ana Gomez', 'ana@correo.com', 'ACTIVE', 2, 3);
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (2, '1002', 'Luis Perez', 'luis@correo.com', 'ACTIVE', 1, 4);
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (3, '1003', 'Carlos Rojas', 'carlos@correo.com', 'ACTIVE', 3, NULL);
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (4, '1004', 'Diana Torres', 'diana@correo.com', 'SUSPENDED', 1, NULL);
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (5, '1005', 'Elena Castro', 'elena@correo.com', 'ACTIVE', 1, NULL);
-- reservas 1 a 3: cancelacion con 30 horas, 5 horas y 1 hora de anticipacion
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (1, TIMESTAMPADD(HOUR, 30, NOW()), TIMESTAMPADD(HOUR, 31, NOW()), 3, 'CONFIRMED', 40000.00, 0.00, 40000.00, 0.00, NULL, 5, 5);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (2, TIMESTAMPADD(HOUR, 5, NOW()), TIMESTAMPADD(HOUR, 7, NOW()), 4, 'CONFIRMED', 80000.00, 0.00, 80000.00, 0.00, NULL, 5, 5);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (3, TIMESTAMPADD(MINUTE, 60, NOW()), TIMESTAMPADD(MINUTE, 120, NOW()), 2, 'CONFIRMED', 40000.00, 0.00, 40000.00, 0.00, NULL, 5, 3);
-- reserva 4 cancelada
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (4, TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '15:00:00'), TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '16:00:00'), 4, 'CANCELLED', 0.00, 0.00, 0.00, 0.00, NOW(), 1, 3);
-- reserva 5 es de Luis, Ana no la puede ver
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (5, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '11:00:00'), 4, 'CONFIRMED', 0.00, 10000.00, 10000.00, 0.00, NULL, 1, 2);
-- reservas futuras
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (6, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '10:00:00'), 6, 'PENDING', 0.00, 24000.00, 24000.00, 0.00, NULL, 2, 1);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (7, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '14:00:00'), TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '16:00:00'), 3, 'CONFIRMED', 0.00, 0.00, 0.00, 0.00, NULL, 3, 1);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (8, TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '12:00:00'), 10, 'PENDING', 0.00, 0.00, 0.00, 0.00, NULL, 2, 3);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (9, TIMESTAMP(CURDATE() + INTERVAL 5 DAY, '08:00:00'), TIMESTAMP(CURDATE() + INTERVAL 5 DAY, '09:30:00'), 1, 'PENDING', 0.00, 1000.00, 1000.00, 0.00, NULL, 4, 2);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (10, TIMESTAMP(CURDATE() + INTERVAL 6 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 6 DAY, '13:00:00'), 1, 'CONFIRMED', 0.00, 0.00, 0.00, 0.00, NULL, 7, 3);
-- reservas pasadas
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (11, TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '11:00:00'), 5, 'COMPLETED', 0.00, 15000.00, 15000.00, 0.00, NULL, 1, 1);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (12, TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '14:00:00'), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '15:00:00'), 2, 'COMPLETED', 0.00, 0.00, 0.00, 0.00, NULL, 3, 2);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (13, TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '10:00:00'), TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '12:00:00'), 8, 'COMPLETED', 0.00, 0.00, 0.00, 0.00, NULL, 2, 3);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (14, TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '16:00:00'), TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '18:00:00'), 1, 'CANCELLED', 16000.00, 0.00, 16000.00, 8000.00, TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '08:00:00'), 4, 5);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (15, TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '12:00:00'), 4, 'COMPLETED', 0.00, 24000.00, 24000.00, 0.00, NULL, 5, 2);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, cancelled_at, room_id, member_id) VALUES (16, TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '11:00:00'), TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '12:00:00'), 1, 'COMPLETED', 0.00, 0.00, 0.00, 0.00, NULL, 7, 1);
-- detalle de las reservas
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, service_id) VALUES (1, 2, 5000.00, 5, 1);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, service_id) VALUES (2, 2, 12000.00, 6, 2);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, service_id) VALUES (3, 2, 500.00, 9, 3);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, service_id) VALUES (4, 3, 5000.00, 11, 1);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, service_id) VALUES (5, 2, 12000.00, 15, 2);
-- pagos de ejemplo. las reservas 11 y 16 de Ana quedan sin pagar para probar
INSERT INTO payments (id, method, amount, created_at, booking_id) VALUES (1, 'CASH', 0.00, TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '15:05:00'), 12);
INSERT INTO payments (id, method, amount, created_at, booking_id) VALUES (2, 'CARD', 24000.00, TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '12:10:00'), 15);
INSERT INTO payments (id, method, amount, created_at, booking_id) VALUES (3, 'TRANSFER', 0.00, TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '12:15:00'), 13);
