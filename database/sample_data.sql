-- =====================================================================
-- Sample Seed Data for Logistics Shipment and Delivery Tracking System
-- =====================================================================
USE logistics_db;

-- Customers
INSERT INTO customers (customer_id, customer_code, name, phone, email, customer_type) VALUES
(1, 'CUST-1001', 'L&T Heavy Civil Infrastructure', '+91-9876543210', 'civil.logistics@larsentoubro.com', 'CORPORATE'),
(2, 'CUST-1002', 'UltraTech Concrete Supplies', '+91-9876543211', 'dispatch@ultratech.com', 'CORPORATE'),
(3, 'CUST-1003', 'Metro Rail Engineering Corp', '+91-9876543212', 'materials@metrorail.gov.in', 'GOVERNMENT'),
(4, 'CUST-1004', 'Apex Fasteners & Steel Traders', '+91-9876543213', 'sales@apexfasteners.in', 'WHOLESALE'),
(5, 'CUST-1005', 'Rajesh Buildcon Private Ltd', '+91-9876543214', 'rajesh@buildcon.org', 'RETAIL');

-- Drivers
INSERT INTO drivers (driver_id, driver_code, full_name, phone, licence_number, availability_status) VALUES
(1, 'DRV-2001', 'Ramesh Kumar Verma', '+91-9123456701', 'MH-02-2015-0098471', 'AVAILABLE'),
(2, 'DRV-2002', 'Suresh Babu Nair', '+91-9123456702', 'TN-09-2017-0043128', 'ON_DUTY'),
(3, 'DRV-2003', 'Vikramjeet Singh', '+91-9123456703', 'DL-04-2018-0081290', 'ON_DUTY'),
(4, 'DRV-2004', 'Anand Mohan Patil', '+91-9123456704', 'KA-05-2019-0034562', 'AVAILABLE'),
(5, 'DRV-2005', 'Manish Sharma', '+91-9123456705', 'WB-01-2020-0012984', 'INACTIVE');

-- Hubs
INSERT INTO hubs (hub_id, hub_code, hub_name, city, address, contact_number) VALUES
(1, 'HUB-3001', 'Mumbai Central Logistics Hub', 'Mumbai', 'Plot 44, MIDC Industrial Area, Andheri East', '+91-22-28491001'),
(2, 'HUB-3002', 'Chennai South Distribution Center', 'Chennai', 'Guindy Industrial Estate, Road No 7', '+91-44-22501002'),
(3, 'HUB-3003', 'Delhi NCR Regional Hub', 'Gurugram', 'Sector 37, Pace City II', '+91-124-4901003'),
(4, 'HUB-3004', 'Bengaluru Electronic City Hub', 'Bengaluru', 'Phase 1, Hosur Main Road', '+91-80-28521004'),
(5, 'HUB-3005', 'Kolkata Port Terminal Hub', 'Kolkata', 'Taratala Transport Depot', '+91-33-24011005');

-- Shipments
-- 1) DELIVERED shipment
INSERT INTO shipments (shipment_id, tracking_number, customer_id, driver_id, origin_hub_id, destination_address, destination_city, created_date, expected_delivery_date, shipment_status, weight) VALUES
(1, 'TRK-2026-0001', 1, 1, 1, 'Site 12, Coastal Road Project, Worli Sea Face', 'Mumbai', '2026-11-15', '2026-11-18', 'DELIVERED', 1250.50);

-- 2) IN_TRANSIT shipment (On schedule)
INSERT INTO shipments (shipment_id, tracking_number, customer_id, driver_id, origin_hub_id, destination_address, destination_city, created_date, expected_delivery_date, shipment_status, weight) VALUES
(2, 'TRK-2026-0002', 2, 2, 2, 'Metro Pillar 148, OMR Expressway', 'Chennai', '2026-11-24', '2026-11-28', 'IN_TRANSIT', 3400.00);

-- 3) OUT_FOR_DELIVERY shipment
INSERT INTO shipments (shipment_id, tracking_number, customer_id, driver_id, origin_hub_id, destination_address, destination_city, created_date, expected_delivery_date, shipment_status, weight) VALUES
(3, 'TRK-2026-0003', 3, 3, 3, 'Cyber Park, Sector 62', 'Noida', '2026-11-23', '2026-11-27', 'OUT_FOR_DELIVERY', 820.75);

-- 4) BOOKED shipment (Pending driver assignment)
INSERT INTO shipments (shipment_id, tracking_number, customer_id, driver_id, origin_hub_id, destination_address, destination_city, created_date, expected_delivery_date, shipment_status, weight) VALUES
(4, 'TRK-2026-0004', 4, NULL, 4, 'Whitefield Tech Zone, Block B', 'Bengaluru', '2026-11-26', '2026-11-30', 'BOOKED', 450.00);

-- 5) OVERDUE Shipment 1: In transit, expected delivery was yesterday (past expected date)
INSERT INTO shipments (shipment_id, tracking_number, customer_id, driver_id, origin_hub_id, destination_address, destination_city, created_date, expected_delivery_date, shipment_status, weight) VALUES
(5, 'TRK-2026-0005', 1, 2, 1, 'L&T Special Bridge Site, Thane Creek', 'Navi Mumbai', '2026-11-18', '2026-11-22', 'IN_TRANSIT', 2100.00);

-- 6) OVERDUE Shipment 2: Picked up but delayed at origin hub
INSERT INTO shipments (shipment_id, tracking_number, customer_id, driver_id, origin_hub_id, destination_address, destination_city, created_date, expected_delivery_date, shipment_status, weight) VALUES
(6, 'TRK-2026-0006', 5, 4, 5, 'Howrah Industrial Complex, Shed 9', 'Howrah', '2026-11-19', '2026-11-23', 'PICKED_UP', 670.25);

-- Tracking Events for Milestone Histories
-- Shipment 1 timeline (Delivered)
INSERT INTO tracking_events (event_id, shipment_id, event_date_time, event_status, hub_id, remarks, updated_by) VALUES
(1, 1, '2026-11-15 09:30:00', 'BOOKED', 1, 'Shipment booked and consignment manifest generated', 'Admin S. Sharma'),
(2, 1, '2026-11-15 14:00:00', 'PICKED_UP', 1, 'Cargo picked up from supplier warehouse by Driver Ramesh', 'Dispatch Coord R. Patil'),
(3, 1, '2026-11-16 08:15:00', 'IN_TRANSIT', 1, 'Dispatched on primary transit route NH48', 'Hub Supv K. Rao'),
(4, 1, '2026-11-17 11:45:00', 'OUT_FOR_DELIVERY', 1, 'Loaded on final mile transport truck for project site delivery', 'Delivery Coord A. Joshi'),
(5, 1, '2026-11-18 16:30:00', 'DELIVERED', 1, 'Delivered and signed by Site Engineer Mr. Kulkarni', 'Driver Ramesh Verma');

-- Shipment 2 timeline (In Transit)
INSERT INTO tracking_events (event_id, shipment_id, event_date_time, event_status, hub_id, remarks, updated_by) VALUES
(6, 2, '2026-11-24 10:00:00', 'BOOKED', 2, 'Consignment registered for batch delivery', 'Operator M. Sundaram'),
(7, 2, '2026-11-24 16:30:00', 'PICKED_UP', 2, 'Heavy concrete components verified and picked up', 'Driver Suresh Nair'),
(8, 2, '2026-11-25 09:00:00', 'IN_TRANSIT', 2, 'Vehicle crossed toll plaza en route to project site', 'Hub Supv N. Pillai');

-- Shipment 3 timeline (Out for Delivery)
INSERT INTO tracking_events (event_id, shipment_id, event_date_time, event_status, hub_id, remarks, updated_by) VALUES
(9, 3, '2026-11-23 11:20:00', 'BOOKED', 3, 'Booking confirmed under Government Fast-track pass', 'Admin P. Gupta'),
(10, 3, '2026-11-24 10:15:00', 'PICKED_UP', 3, 'Structural brackets handed over to driver Vikramjeet', 'Dispatch Coord T. Yadav'),
(11, 3, '2026-11-25 15:40:00', 'IN_TRANSIT', 3, 'Transferred through Regional sorting hub', 'Hub Supv H. Singh'),
(12, 3, '2026-11-26 08:30:00', 'OUT_FOR_DELIVERY', 3, 'Out on delivery vehicle DL-01-AB-1234', 'Delivery Supv V. Sharma');

-- Shipment 4 timeline (Booked only)
INSERT INTO tracking_events (event_id, shipment_id, event_date_time, event_status, hub_id, remarks, updated_by) VALUES
(13, 4, '2026-11-26 14:10:00', 'BOOKED', 4, 'Initial consignment booked; awaiting driver assignment', 'Desk Operator S. Murthy');

-- Shipment 5 timeline (Overdue In Transit)
INSERT INTO tracking_events (event_id, shipment_id, event_date_time, event_status, hub_id, remarks, updated_by) VALUES
(14, 5, '2026-11-18 10:00:00', 'BOOKED', 1, 'Heavy bridge reinforcement steel booked', 'Admin S. Sharma'),
(15, 5, '2026-11-19 12:30:00', 'PICKED_UP', 1, 'Heavy trailer loaded at Yard 4', 'Driver Suresh Nair'),
(16, 5, '2026-11-20 07:00:00', 'IN_TRANSIT', 1, 'En route; delayed due to highway oversize vehicle restrictions', 'Transit Controller D. More');

-- Shipment 6 timeline (Overdue Picked Up)
INSERT INTO tracking_events (event_id, shipment_id, event_date_time, event_status, hub_id, remarks, updated_by) VALUES
(17, 6, '2026-11-19 15:00:00', 'BOOKED', 5, 'Commercial fasteners consignment recorded', 'Operator B. Banerjee'),
(18, 6, '2026-11-20 11:00:00', 'PICKED_UP', 5, 'Picked up; awaiting customs verification clearance', 'Driver Anand Patil');
