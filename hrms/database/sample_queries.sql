-- Raporlama için örnek SQL sorguları (PostgreSQL)

-- 1) Departman bazında personel sayısı ve ortalama brüt maaş
SELECT d.name AS departman,
       COUNT(e.id)                       AS personel,
       ROUND(AVG(e.gross_salary), 2)     AS ortalama_brut
FROM departments d
LEFT JOIN employees e ON e.department_id = d.id AND e.active
GROUP BY d.name
ORDER BY personel DESC;

-- 2) Personel bazında bu yıl kullanılan yıllık izin ve kalan hak
SELECT e.first_name || ' ' || e.last_name AS personel,
       e.annual_leave_days                AS hak,
       COALESCE(SUM(l.days), 0)           AS kullanilan,
       e.annual_leave_days - COALESCE(SUM(l.days), 0) AS kalan
FROM employees e
LEFT JOIN leave_requests l
       ON l.employee_id = e.id
      AND l.type = 'ANNUAL'
      AND l.status = 'APPROVED'
      AND EXTRACT(YEAR FROM l.start_date) = EXTRACT(YEAR FROM CURRENT_DATE)
WHERE e.active
GROUP BY e.id
ORDER BY kalan ASC;

-- 3) Bugün izinli olanlar
SELECT e.first_name || ' ' || e.last_name AS personel, l.type, l.start_date, l.end_date
FROM leave_requests l
JOIN employees e ON e.id = l.employee_id
WHERE l.status = 'APPROVED'
  AND CURRENT_DATE BETWEEN l.start_date AND l.end_date;

-- 4) Aylık işveren perspektifinden toplam brüt ve net maliyet özeti
SELECT period_year, period_month,
       COUNT(*)           AS bordro,
       SUM(gross_salary)  AS toplam_brut,
       SUM(net_salary)    AS toplam_net
FROM payrolls
GROUP BY period_year, period_month
ORDER BY period_year DESC, period_month DESC;

-- 5) Çakışan izin taleplerini tespit et (veri kalitesi kontrolü)
SELECT a.id AS talep_1, b.id AS talep_2, a.employee_id
FROM leave_requests a
JOIN leave_requests b
  ON a.employee_id = b.employee_id
 AND a.id < b.id
 AND a.start_date <= b.end_date
 AND a.end_date   >= b.start_date
WHERE a.status IN ('PENDING', 'APPROVED')
  AND b.status IN ('PENDING', 'APPROVED');

-- 6) Yönetici bazında ekip büyüklüğü (öz-ilişkili join)
SELECT m.first_name || ' ' || m.last_name AS yonetici, COUNT(e.id) AS ekip
FROM employees m
JOIN employees e ON e.manager_id = m.id AND e.active
GROUP BY m.id
ORDER BY ekip DESC;
