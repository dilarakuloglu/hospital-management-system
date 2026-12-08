-- Haftada 2-3 gün çalışan 7 örnek hekimi hafta içi her gün çalışır yapar (bir kerelik).
-- Sadece eksik günler eklenir; saatler hekimin mevcut bir gününden kopyalanır. Var olan kayıtlara dokunulmaz,
-- bu yüzden iki kez çalıştırmak zararsızdır.
INSERT INTO doctor_schedules (doctor_id, day_of_week, start_time, end_time, slot_minutes)
SELECT s.doctor_id, d.day, s.start_time, s.end_time, s.slot_minutes
FROM doctor_schedules s
JOIN (SELECT doctor_id, MIN(id) AS id FROM doctor_schedules GROUP BY doctor_id) first_day ON first_day.id = s.id
JOIN doctors doc ON doc.id = s.doctor_id
JOIN users u ON u.id = doc.user_id
CROSS JOIN (SELECT 'MONDAY' AS day UNION ALL SELECT 'TUESDAY' UNION ALL SELECT 'WEDNESDAY'
            UNION ALL SELECT 'THURSDAY' UNION ALL SELECT 'FRIDAY') d
WHERE u.email IN ('mehmet.kaya@hastane.test', 'gizem.aksoy@hastane.test', 'nur.erdem@hastane.test',
                  'hakan.sen@hastane.test', 'ali.celik@hastane.test', 'can.ozturk@hastane.test',
                  'kerem.tas@hastane.test')
  AND NOT EXISTS (SELECT 1 FROM doctor_schedules x WHERE x.doctor_id = s.doctor_id AND x.day_of_week = d.day);
