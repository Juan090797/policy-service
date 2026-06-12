INSERT INTO policies (policy_number, insured_name, insured_document, coverage_type, premium, start_date, end_date, status)
SELECT 'POL-2026-0001', 'Juan Marquina Ventura', '70037932', 'AUTO', 1250.00, '2026-01-01', '2026-12-31', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM policies WHERE policy_number = 'POL-2026-0001');

INSERT INTO policies (policy_number, insured_name, insured_document, coverage_type, premium, start_date, end_date, status)
SELECT 'POL-2026-0002', 'Clara Ventura', '78912345', 'LIFE', 3400.50, '2026-03-15', '2027-03-14', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM policies WHERE policy_number = 'POL-2026-0002');

INSERT INTO policies (policy_number, insured_name, insured_document, coverage_type, premium, start_date, end_date, status)
SELECT 'POL-2025-0099', 'Piero Ventura', '70045454', 'HEALTH', 890.00, '2025-06-01', '2026-05-31', 'EXPIRED'
WHERE NOT EXISTS (SELECT 1 FROM policies WHERE policy_number = 'POL-2025-0099');
