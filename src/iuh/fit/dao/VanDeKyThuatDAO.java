package iuh.fit.dao;

import iuh.fit.core.config.DatabaseConfig;
import iuh.fit.entity.PhieuTiepNhan;
import iuh.fit.entity.VanDeKyThuat;
import iuh.fit.entity.Xe;
import iuh.fit.enumeration.TrangThaiPhieuTiepNhan;
import iuh.fit.enumeration.TrangThaiVanDeKyThuat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public final class VanDeKyThuatDAO extends BaseDao<VanDeKyThuat> {

    private static final String SQL_SELECT = """
            SELECT v.maVanDe, v.tieuDe, v.moTa, v.mucDoUuTien, v.giaiPhap, v.khachHangDongY, v.ngayTao,
                   p.maPhieuTiepNhan, p.ngayTao AS ngayTaoPhieu, p.moTa AS moTaPhieu,
                   p.trangThai AS trangThaiPhieu, p.bienSo
            FROM VanDeKyThuat v
            JOIN PhieuTiepNhan p ON p.maPhieuTiepNhan = v.maPhieuTiepNhan
            """;

    public List<VanDeKyThuat> findAll() throws SQLException {
        return this.findAll(SQL_SELECT);
    }

    public Optional<VanDeKyThuat> findById(String maVanDe) throws SQLException {
        return this.findOne(SQL_SELECT + " WHERE v.maVanDe = ?", maVanDe);
    }

    public List<VanDeKyThuat> findByPhieuTiepNhan(String maPhieuTiepNhan) throws SQLException {
        String sql = SQL_SELECT + " WHERE v.maPhieuTiepNhan = ?";

        try (Connection connection = DatabaseConfig.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, maPhieuTiepNhan);
            try (ResultSet rs = ps.executeQuery()) {
                return this.mapRows(rs);
            }
        }
    }

    public List<VanDeKyThuat> findByPhieuTiepNhan(TransactionScope scope, String maPhieuTiepNhan)
            throws SQLException {
        String sql = SQL_SELECT + " WHERE v.maPhieuTiepNhan = ?";

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, maPhieuTiepNhan);
            try (ResultSet rs = ps.executeQuery()) {
                return this.mapRows(rs);
            }
        }
    }

    public boolean insert(TransactionScope scope, VanDeKyThuat vanDe) throws SQLException {
        String sql = """
                INSERT INTO VanDeKyThuat (maVanDe, maPhieuTiepNhan, tieuDe, moTa, mucDoUuTien, giaiPhap, khachHangDongY, ngayTao)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, vanDe.getMaVanDe());
            ps.setString(2, vanDe.getPhieuTiepNhan().getMaPhieuTiepNhan());
            ps.setString(3, vanDe.getTieuDe());
            ps.setString(4, vanDe.getMoTa());
            ps.setInt(5, vanDe.getMucDoUuTien());
            ps.setString(6, vanDe.getGiaiPhap());
            ps.setString(7, vanDe.getKhachHangDongY().name());
            ps.setObject(8, vanDe.getNgayTao() != null ? vanDe.getNgayTao() : LocalDateTime.now());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(TransactionScope scope, VanDeKyThuat vanDe) throws SQLException {
        String sql = """
                UPDATE VanDeKyThuat
                SET tieuDe = ?, moTa = ?, mucDoUuTien = ?, giaiPhap = ?, khachHangDongY = ?
                WHERE maVanDe = ?
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, vanDe.getTieuDe());
            ps.setString(2, vanDe.getMoTa());
            ps.setInt(3, vanDe.getMucDoUuTien());
            ps.setString(4, vanDe.getGiaiPhap());
            ps.setString(5, vanDe.getKhachHangDongY().name());
            ps.setString(6, vanDe.getMaVanDe());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateTrangThaiDongY(TransactionScope scope,
            String maVanDe,
            TrangThaiVanDeKyThuat trangThai) throws SQLException {
        String sql = """
                UPDATE VanDeKyThuat
                SET khachHangDongY = ?
                WHERE maVanDe = ?
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, trangThai.name());
            ps.setString(2, maVanDe);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(TransactionScope scope, String maVanDe) throws SQLException {
        String sql = """
                DELETE FROM VanDeKyThuat
                WHERE maVanDe = ?
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, maVanDe);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    protected VanDeKyThuat mapRow(ResultSet rs) throws SQLException {
        String trangThai = rs.getString("khachHangDongY");
        LocalDateTime ngayTao = rs.getObject("ngayTao", LocalDateTime.class);

        PhieuTiepNhan phieuTiepNhan = new PhieuTiepNhan();
        phieuTiepNhan.setMaPhieuTiepNhan(rs.getString("maPhieuTiepNhan"));
        phieuTiepNhan.setNgayTao(rs.getObject("ngayTaoPhieu", LocalDateTime.class));
        phieuTiepNhan.setMoTa(rs.getString("moTaPhieu"));
        phieuTiepNhan.setTrangThai(TrangThaiPhieuTiepNhan.valueOf(rs.getString("trangThaiPhieu")));
        Xe xe = new Xe();
        xe.setBienSo(rs.getString("bienSo"));
        phieuTiepNhan.setXe(xe);

        return new VanDeKyThuat(
                rs.getString("maVanDe"),
                phieuTiepNhan,
                rs.getString("tieuDe"),
                rs.getString("moTa"),
                rs.getInt("mucDoUuTien"),
                rs.getString("giaiPhap"),
                trangThai != null ? TrangThaiVanDeKyThuat.valueOf(trangThai) : TrangThaiVanDeKyThuat.CHUA_XAC_NHAN,
                ngayTao);
    }
}
