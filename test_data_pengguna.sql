-- =====================================================
-- Data Testing untuk Tabel Pengguna
-- =====================================================

USE db_siap;

-- Hapus data lama (jika ada)
DELETE FROM pengguna;

-- Insert data pengguna testing
INSERT INTO pengguna (id_pengguna, username, password, nama_lengkap, email, no_telepon, role, aktif) VALUES
('a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'admin1', MD5('admin123'), 'Administrator Utama', 'admin@siap.com', '08123456789', 'ADMIN_OPERATOR', TRUE),
('b2c3d4e5-f6a7-8901-bcde-f12345678901', 'operator1', MD5('operator123'), 'Operator PPDB', 'operator@siap.com', '08234567890', 'ADMIN_OPERATOR', TRUE),
('c3d4e5f6-a7b8-9012-cdef-123456789012', 'kepala', MD5('kepala123'), 'Kepala Madrasah', 'kepala@siap.com', '08345678901', 'KEPALA_MADRASAH', TRUE),
('d4e5f6a7-b8c9-0123-def1-234567890123', 'admin2', MD5('admin123'), 'Administrator Backup', 'admin2@siap.com', '08456789012', 'ADMIN_OPERATOR', FALSE),
('e5f6a7b8-c9d0-1234-ef12-345678901234', 'operator2', MD5('operator123'), 'Operator Absensi', 'operator2@siap.com', '08567890123', 'ADMIN_OPERATOR', TRUE);

-- Verifikasi data
SELECT 
    username, 
    nama_lengkap, 
    role, 
    CASE WHEN aktif = 1 THEN 'Aktif' ELSE 'Nonaktif' END as status
FROM pengguna 
ORDER BY nama_lengkap;
