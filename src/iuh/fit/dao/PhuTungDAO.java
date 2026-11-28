package iuh.fit.dao;

import iuh.fit.core.config.DatabaseConfig;
import iuh.fit.entity.NhaCungCap;
import iuh.fit.entity.PhuTung;
import iuh.fit.enumeration.TrangThaiNhaCungCap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public final class PhuTungDAO extends BaseDao<PhuTung> {

    private static final String SQL_SELECT = """
            SELECT p.maPhuTung, p.tenPhuTung, p.moTa, p.anhUrl,
                   p.donGiaNhap, p.soLuongTon,
                   n.maNhaCungCap, n.tenNhaCungCap, n.sdt, n.email, n.diaChi,
                   n.trangThai AS trangThaiNhaCungCap, n.ghiChu AS ghiChuNhaCungCap,
                   n.ngayTao AS ngayTaoNhaCungCap
            FROM PhuTung p
            JOIN NhaCungCap n ON n.maNhaCungCap = p.maNhaCungCap
            """;

    public Optional<PhuTung> findById(String maPhuTung)
            throws SQLException {
        return findOne(
                SQL_SELECT + " WHERE maPhuTung = ?",
                maPhuTung);
    }

    public List<PhuTung> findAll() throws SQLException {
        return findAll(SQL_SELECT);
    }

    public void insert(PhuTung phuTung) throws SQLException {
        String sql = """
                INSERT INTO PhuTung (maPhuTung, tenPhuTung, moTa, anhUrl, donGiaNhap, soLuongTon, maNhaCungCap)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, phuTung.getMaSanPham());
            ps.setString(2, phuTung.getTenSanPham());
            ps.setString(3, phuTung.getMoTa());
            ps.setString(4, phuTung.getAnhUrl());
            ps.setDouble(5, phuTung.getDonGiaNhap());
            ps.setInt(6, phuTung.getSoLuongTon());
            ps.setString(7, phuTung.getNhaCungCap().getMaNhaCungCap());

            ps.executeUpdate();
        }
    }

    public void update(PhuTung phuTung) throws SQLException {
        String sql = """
                UPDATE PhuTung
                SET tenPhuTung = ?,
                    moTa = ?,
                    anhUrl = ?,
                    donGiaNhap = ?,
                    maNhaCungCap = ?
                WHERE maPhuTung = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, phuTung.getTenSanPham());
            ps.setString(2, phuTung.getMoTa());
            ps.setString(3, phuTung.getAnhUrl());
            ps.setDouble(4, phuTung.getDonGiaNhap());
            ps.setString(5, phuTung.getNhaCungCap().getMaNhaCungCap());
            ps.setString(6, phuTung.getMaSanPham());

            ps.executeUpdate();
        }
    }

    public void delete(String maPhuTung) throws SQLException {
        String sql = """
                DELETE FROM PhuTung
                WHERE maPhuTung = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maPhuTung);
            ps.executeUpdate();
        }
    }

    public boolean increaseStock(TransactionScope scope, String maPhuTung, int soLuong) throws SQLException {
        String sql = """
                UPDATE PhuTung
                SET soLuongTon = soLuongTon + ?
                WHERE maPhuTung = ?
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setInt(1, soLuong);
            ps.setString(2, maPhuTung);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean decreaseStock(TransactionScope scope, String maPhuTung, int soLuong) throws SQLException {
        String sql = """
                UPDATE PhuTung
                SET soLuongTon = soLuongTon - ?
                WHERE maPhuTung = ? AND soLuongTon >= ?
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setInt(1, soLuong);
            ps.setString(2, maPhuTung);
            ps.setInt(3, soLuong);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsChiTietHoaDon(String maPhuTung) throws SQLException {
        String sql = """
                SELECT 1 FROM ChiTietHoaDon
                WHERE loaiSanPham = 'PHU_TUNG' AND maSanPham = ?
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhuTung);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsChiTietPhieuNhap(String maPhuTung) throws SQLException {
        String sql = """
                SELECT 1 FROM ChiTietPhieuNhapPhuTung
                WHERE maPhuTung = ?
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhuTung);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    protected PhuTung mapRow(ResultSet rs) throws SQLException {
        NhaCungCap nhaCungCap = new NhaCungCap(
                rs.getString("maNhaCungCap"),
                rs.getString("tenNhaCungCap"),
                rs.getString("sdt"),
                rs.getString("email"),
                rs.getString("diaChi"),
                TrangThaiNhaCungCap.valueOf(rs.getString("trangThaiNhaCungCap")),
                rs.getString("ghiChuNhaCungCap"),
                rs.getObject("ngayTaoNhaCungCap", LocalDateTime.class));
        return new PhuTung(
                rs.getString("maPhuTung"),
                rs.getString("tenPhuTung"),
                rs.getString("moTa"),
                rs.getString("anhUrl"),
                rs.getDouble("donGiaNhap"),
                rs.getInt("soLuongTon"),
                nhaCungCap);
    }
}
