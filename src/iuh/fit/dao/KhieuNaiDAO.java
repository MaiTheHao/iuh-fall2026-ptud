package iuh.fit.dao;

import iuh.fit.entity.KhachHang;
import iuh.fit.entity.KhieuNai;
import iuh.fit.entity.PhieuTiepNhan;
import iuh.fit.entity.Xe;
import iuh.fit.enumeration.TrangThaiKhieuNai;
import iuh.fit.enumeration.TrangThaiPhieuTiepNhan;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public final class KhieuNaiDAO extends BaseDao<KhieuNai> {

    private static final String SQL_SELECT = """
            SELECT k.maKhieuNai, k.noiDung, k.trangThai, k.ngayTao,
                   kh.maKhachHang, kh.sdt, kh.hoTen, kh.ngayTao AS ngayTaoKhachHang,
                   p.maPhieuTiepNhan, p.ngayTao AS ngayTaoPhieu, p.moTa AS moTaPhieu,
                   p.trangThai AS trangThaiPhieu, p.bienSo
            FROM KhieuNai k
            JOIN KhachHang kh ON kh.maKhachHang = k.maKhachHang
            JOIN PhieuTiepNhan p ON p.maPhieuTiepNhan = k.maPhieuTiepNhan
            """;

    @Override
    protected KhieuNai mapRow(ResultSet rs) throws SQLException {
        KhachHang khachHang = new KhachHang(
                rs.getString("maKhachHang"),
                rs.getString("sdt"),
                rs.getString("hoTen"),
                rs.getObject("ngayTaoKhachHang", LocalDateTime.class));

        PhieuTiepNhan phieuTiepNhan = new PhieuTiepNhan();
        phieuTiepNhan.setMaPhieuTiepNhan(rs.getString("maPhieuTiepNhan"));
        phieuTiepNhan.setNgayTao(rs.getObject("ngayTaoPhieu", LocalDateTime.class));
        phieuTiepNhan.setMoTa(rs.getString("moTaPhieu"));
        phieuTiepNhan.setTrangThai(TrangThaiPhieuTiepNhan.valueOf(rs.getString("trangThaiPhieu")));
        Xe xe = new Xe();
        xe.setBienSo(rs.getString("bienSo"));
        phieuTiepNhan.setXe(xe);
        phieuTiepNhan.setKhachHang(khachHang);

        KhieuNai khieuNai = new KhieuNai();
        khieuNai.setMaKhieuNai(rs.getString("maKhieuNai"));
        khieuNai.setKhachHang(khachHang);
        khieuNai.setPhieuTiepNhan(phieuTiepNhan);
        khieuNai.setNoiDung(rs.getString("noiDung"));
        khieuNai.setTrangThai(TrangThaiKhieuNai.valueOf(rs.getString("trangThai")));
        khieuNai.setNgayTao(rs.getObject("ngayTao", LocalDateTime.class));
        return khieuNai;
    }

    public List<KhieuNai> findAll() throws SQLException {
        return this.findAll(SQL_SELECT);
    }

    public Optional<KhieuNai> findById(String maKhieuNai) throws SQLException {
        return this.findOne(SQL_SELECT + " WHERE k.maKhieuNai = ?", maKhieuNai);
    }

    public boolean insert(KhieuNai khieuNai) throws SQLException {
        try (TransactionScope scope = TransactionScope.begin()) {
            boolean inserted = this.insert(scope, khieuNai);
            scope.commit();
            return inserted;
        }
    }

    private boolean insert(TransactionScope scope, KhieuNai khieuNai) throws SQLException {
        String sql = """
                INSERT INTO KhieuNai (maKhieuNai, maKhachHang, maPhieuTiepNhan, noiDung, trangThai, ngayTao)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, khieuNai.getMaKhieuNai());
            ps.setString(2, khieuNai.getKhachHang().getMaKhachHang());
            ps.setString(3, khieuNai.getPhieuTiepNhan().getMaPhieuTiepNhan());
            ps.setString(4, khieuNai.getNoiDung());
            ps.setString(5, khieuNai.getTrangThai().name());
            ps.setObject(6, khieuNai.getNgayTao() != null ? khieuNai.getNgayTao() : LocalDateTime.now());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(KhieuNai khieuNai) throws SQLException {
        try (TransactionScope scope = TransactionScope.begin()) {
            boolean updated = this.update(scope, khieuNai);
            scope.commit();
            return updated;
        }
    }

    private boolean update(TransactionScope scope, KhieuNai khieuNai) throws SQLException {
        String sql = """
                UPDATE KhieuNai
                SET noiDung = ?, trangThai = ?
                WHERE maKhieuNai = ?
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, khieuNai.getNoiDung());
            ps.setString(2, khieuNai.getTrangThai().name());
            ps.setString(3, khieuNai.getMaKhieuNai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String maKhieuNai) throws SQLException {
        try (TransactionScope scope = TransactionScope.begin()) {
            boolean deleted = this.delete(scope, maKhieuNai);
            scope.commit();
            return deleted;
        }
    }

    private boolean delete(TransactionScope scope, String maKhieuNai) throws SQLException {
        String sql = """
                DELETE FROM KhieuNai
                WHERE maKhieuNai = ?
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, maKhieuNai);
            return ps.executeUpdate() > 0;
        }
    }
}
