-- ============================================================
-- V16: Gop thanh toan vao HoaDon, bo bang ThanhToan
-- LY DO: moi hoa don chi co mot lan thu; thong tin thu duoc
-- luu truc tiep tren HoaDon de don gian hoa truy van/in an.
-- PHAM VI: them cot/rang buoc/index cho HoaDon, sau do drop
-- bang ThanhToan. Khong backfill du lieu thanh toan cu.
-- ROLLBACK (thu cong): tao lai bang ThanhToan rong theo V14,
-- khong the khoi phuc du lieu da drop.
-- CANH BAO: V16 la apply-once: khong sua file nay sau khi da apply.
-- ============================================================
SET XACT_ABORT ON;
BEGIN TRANSACTION;

IF COL_LENGTH(N'HoaDon', N'phuongThucThanhToan') IS NULL
BEGIN
    ALTER TABLE HoaDon ADD phuongThucThanhToan varchar(20) NULL;
END

IF COL_LENGTH(N'HoaDon', N'soTienThanhToan') IS NULL
BEGIN
    ALTER TABLE HoaDon ADD soTienThanhToan decimal(18,2) NULL;
END

IF COL_LENGTH(N'HoaDon', N'maNhanVienThuTien') IS NULL
BEGIN
    ALTER TABLE HoaDon ADD maNhanVienThuTien varchar(64) NULL;
END

IF COL_LENGTH(N'HoaDon', N'ghiChuThanhToan') IS NULL
BEGIN
    ALTER TABLE HoaDon ADD ghiChuThanhToan nvarchar(255) NULL;
END

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_HoaDon_NhanVienThuTien')
BEGIN
    EXEC(N'ALTER TABLE HoaDon ADD CONSTRAINT FK_HoaDon_NhanVienThuTien
        FOREIGN KEY (maNhanVienThuTien) REFERENCES NhanVien(maNhanVien)');
END

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_HoaDon_phuongThucThanhToan')
BEGIN
    EXEC(N'ALTER TABLE HoaDon ADD CONSTRAINT CK_HoaDon_phuongThucThanhToan
        CHECK (phuongThucThanhToan IN (''CHUYEN_KHOAN'', ''TIEN_MAT''))');
END

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_HoaDon_soTienThanhToan')
BEGIN
    EXEC(N'ALTER TABLE HoaDon ADD CONSTRAINT CK_HoaDon_soTienThanhToan
        CHECK (soTienThanhToan >= 0)');
END

IF NOT EXISTS (SELECT 1 FROM sys.indexes
               WHERE name = N'IX_HoaDon_thoiGianThanhToan'
                 AND object_id = OBJECT_ID(N'HoaDon'))
BEGIN
    CREATE INDEX IX_HoaDon_thoiGianThanhToan ON HoaDon(thoiGianThanhToan);
END

IF EXISTS (SELECT 1 FROM sys.indexes
           WHERE name = N'IX_ThanhToan_thoiGian'
             AND object_id = OBJECT_ID(N'ThanhToan'))
BEGIN
    DROP INDEX IX_ThanhToan_thoiGian ON ThanhToan;
END

IF EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_ThanhToan_HoaDon')
BEGIN
    ALTER TABLE ThanhToan DROP CONSTRAINT FK_ThanhToan_HoaDon;
END

IF EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_ThanhToan_NhanVien')
BEGIN
    ALTER TABLE ThanhToan DROP CONSTRAINT FK_ThanhToan_NhanVien;
END

IF OBJECT_ID(N'ThanhToan', N'U') IS NOT NULL
BEGIN
    DROP TABLE ThanhToan;
END

COMMIT TRANSACTION;
