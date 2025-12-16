USE new_billing_system;

-- Optional reset
DELETE FROM customers;

INSERT INTO customers (
    customer_id,
    customer_name,
    address,
    phone_number,
    previous_reading,
    current_reading,
    units_consumed,
    total_bill,
    payment_status,
    bill_date,
    payment_date
) VALUES
('C0001','Juan Dela Cruz','Cagayan de Oro City, Misamis Oriental','09170000001',1000,1080,80,1000.00,'PAID',NOW(),'2025-12-01'),
('C0002','Maria Santos','Gingoog City, Misamis Oriental','09170000002',850,920,70,875.00,'PAID',NOW(),'2025-12-02'),
('C0003','Pedro Reyes','El Salvador City, Misamis Oriental','09170000003',600,660,60,750.00,'PAID',NOW(),'2025-12-03'),
('C0004','Ana Lopez','Tagoloan, Misamis Oriental','09170000004',420,500,80,1000.00,'PAID',NOW(),'2025-12-04'),
('C0005','Jose Ramirez','Villanueva, Misamis Oriental','09170000005',900,970,70,875.00,'PAID',NOW(),'2025-12-05'),

('C0006','Liza Mendoza','Malaybalay City, Bukidnon','09170000006',300,370,70,875.00,'PAID',NOW(),'2025-12-06'),
('C0007','Mark Villanueva','Valencia City, Bukidnon','09170000007',520,600,80,1000.00,'PAID',NOW(),'2025-12-07'),
('C0008','Grace Flores','Maramag, Bukidnon','09170000008',680,750,70,875.00,'PAID',NOW(),'2025-12-08'),
('C0009','Ryan Bautista','Quezon, Bukidnon','09170000009',410,470,60,750.00,'PAID',NOW(),'2025-12-09'),
('C0010','Jenny Cruz','Manolo Fortich, Bukidnon','09170000010',900,980,80,1000.00,'PAID',NOW(),'2025-12-10'),

('C0011','Alfred Garcia','Opol, Misamis Oriental','09170000011',700,760,60,750.00,'PAID',NOW(),'2025-12-11'),
('C0012','Nina Perez','Alubijid, Misamis Oriental','09170000012',640,720,80,1000.00,'PAID',NOW(),'2025-12-12'),
('C0013','Carlo Aquino','Balingasag, Misamis Oriental','09170000013',560,630,70,875.00,'PAID',NOW(),'2025-12-13'),
('C0014','Faith Navarro','Jasaan, Misamis Oriental','09170000014',300,360,60,750.00,'PAID',NOW(),'2025-12-14'),
('C0015','Paolo Lim','Claveria, Misamis Oriental','09170000015',450,520,70,875.00,'PAID',NOW(),'2025-12-15'),

('C0016','Shane Ramos','Don Carlos, Bukidnon','09170000016',720,800,80,1000.00,'PAID',NOW(),'2025-12-16'),
('C0017','Erwin Salazar','Kibawe, Bukidnon','09170000017',500,560,60,750.00,'PAID',NOW(),'2025-12-17'),
('C0018','Mia Castillo','Talakag, Bukidnon','09170000018',660,730,70,875.00,'PAID',NOW(),'2025-12-18'),
('C0019','Leo Fernandez','Baungon, Bukidnon','09170000019',820,900,80,1000.00,'PAID',NOW(),'2025-12-19'),
('C0020','Kaye Ortega','Sumilao, Bukidnon','09170000020',580,640,60,750.00,'PAID',NOW(),'2025-12-20'),

-- continuing PAID customers …

('C0021','Noel Padilla','Cagayan de Oro City, Misamis Oriental','09170000021',760,840,80,1000.00,'PAID',NOW(),'2025-12-21'),
('C0022','Aileen Torres','Gingoog City, Misamis Oriental','09170000022',680,740,60,750.00,'PAID',NOW(),'2025-12-22'),
('C0023','Rodel Dizon','El Salvador City, Misamis Oriental','09170000023',400,470,70,875.00,'PAID',NOW(),'2025-12-23'),
('C0024','Kim Alvarez','Valencia City, Bukidnon','09170000024',910,990,80,1000.00,'PAID',NOW(),'2025-12-24'),
('C0025','Ivy Soriano','Malaybalay City, Bukidnon','09170000025',530,600,70,875.00,'PAID',NOW(),'2025-12-25'),

-- UNPAID (last 20%)

('C0081','Dennis Uy','Manolo Fortich, Bukidnon','09170000081',300,360,60,750.00,'UNPAID',NOW(),NULL),
('C0082','Hazel Ong','Maramag, Bukidnon','09170000082',470,550,80,1000.00,'UNPAID',NOW(),NULL),
('C0083','Jomar Pineda','Quezon, Bukidnon','09170000083',620,690,70,875.00,'UNPAID',NOW(),NULL),
('C0084','Rhea Molina','Villanueva, Misamis Oriental','09170000084',800,860,60,750.00,'UNPAID',NOW(),NULL),
('C0085','Allan Sy','Tagoloan, Misamis Oriental','09170000085',950,1020,70,875.00,'UNPAID',NOW(),NULL),

('C0086','Patrick Go','Opol, Misamis Oriental','09170000086',700,770,70,875.00,'UNPAID',NOW(),NULL),
('C0087','Sheila Tan','Alubijid, Misamis Oriental','09170000087',500,560,60,750.00,'UNPAID',NOW(),NULL),
('C0088','Ronnie Chua','Valencia City, Bukidnon','09170000088',880,960,80,1000.00,'UNPAID',NOW(),NULL),
('C0089','Marites Cruz','Malaybalay City, Bukidnon','09170000089',610,680,70,875.00,'UNPAID',NOW(),NULL),
('C0090','Edwin Lim','Cagayan de Oro City, Misamis Oriental','09170000090',740,800,60,750.00,'UNPAID',NOW(),NULL);

-- RUN AFTER INSERTING DATA (OPTIONAL)
-- SELECT COUNT(*) FROM customers;
-- 
-- SELECT payment_status, COUNT(*)
-- FROM customers
-- GROUP BY payment_status;
-- 
-- SELECT address, COUNT(*)
-- FROM customers
-- GROUP BY address;
-- 
