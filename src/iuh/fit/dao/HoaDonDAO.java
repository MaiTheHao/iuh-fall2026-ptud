package iuh.fit.dao;

import iuh.fit.core.config.DatabaseConfig;
import iuh.fit.entity.ChiTietHoaDon;
import iuh.fit.entity.DichVu;
import iuh.fit.entity.HoaDon;
import iuh.fit.entity.NhaCungCap;
import iuh.fit.entity.NhanVien;
import iuh.fit.entity.PhieuTiepNhan;
import iuh.fit.entity.PhuTung;
import iuh.fit.entity.SanPham;
import iuh.fit.entity.Voucher;
import iuh.fit.enumeration.LoaiSanPham;
import iuh.fit.enumeration.PhuongThucThanhToan;
import iuh.fit.enumeration.TrangThaiHoaDon;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class HoaDonDAO extends BaseDao<HoaDon> {

    private static final String SQL_SELECT = """
            SELECT hd.maHoaDon, hd.maPhieuTiepNhan, hd.maVoucher, hd.trangThaiHoaDon,
                   hd.lyDoHuy, hd.ghiChu, hd.ngayTao, hd.thoiGianThanhToan, hd.mucGiamApDung,
                   hd.phuongThucThanhToan, hd.soTienThanhToan, hd.maNhanVienThuTien,
                   hd.ghiChuThanhToan, nv.hoTen AS tenNhanVienThuTien
            FROM HoaDon hd
            LEFT JOIN NhanVien nv ON nv.maNhanVien = hd.maNhanVienThuTien
            """;

    private static final String SQL_SELECT_CHI_TIET = """
            SELECT cthd.maHoaDon, cthd.loaiSanPham, cthd.maSanPham, cthd.soLuong, cthd.donGia,
                   pt.tenPhuTung, pt.moTa AS ptMoTa, pt.anhUrl AS ptAnhUrl,
                   pt.donGiaNhap, pt.soLuongTon, pt.maNhaCungCap,
                   dv.tenDichVu, dv.moTa AS dvMoTa, dv.anhUrl AS dvAnhUrl, dv.donGia AS dvDonGia
            FROM ChiTietHoaDon cthd
            LEFT JOIN PhuTung pt ON cthd.loaiSanPham = 'PHU_TUNG' AND pt.maPhuTung = cthd.maSanPham
            LEFT JOIN DichVu dv ON cthd.loaiSanPham = 'DICH_VU' AND dv.maDichVu = cthd.maSanPham
            """;

    public Optional<HoaDon> findById(String maHoaDon) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            Optional<HoaDon> found = findOne(connection, SQL_SELECT + " WHERE hd.maHoaDon = ?", maHoaDon);
            if (found.isEmpty()) {
                return Optional.empty();
            }
            HoaDon hoaDon = found.get();
            hoaDon.setDanhSachChiTietHoaDon(loadDanhSachChiTiet(connection, maHoaDon));
            return Optional.of(hoaDon);
        }
    }

    public Optional<HoaDon> findByPhieuTiepNhan(String maPhieuTiepNhan) throws SQLException {
        if (maPhieuTiepNhan == null || maPhieuTiepNhan.isBlank()) {
            return Optional.empty();
        }
        try (Connection connection = DatabaseConfig.getConnection()) {
            Optional<HoaDon> found = findOne(connection,
                    SQL_SELECT + " WHERE hd.maPhieuTiepNhan = ? ORDER BY hd.ngayTao DESC", maPhieuTiepNhan);
            if (found.isEmpty()) {
                return Optional.empty();
            }
            HoaDon hoaDon = found.get();
            hoaDon.setDanhSachChiTietHoaDon(loadDanhSachChiTiet(connection, hoaDon.getMaHoaDon()));
            return Optional.of(hoaDon);
        }
    }

    public List<HoaDon> findAllWithDetails() throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            List<HoaDon> hoaDons;
            try (PreparedStatement ps = connection.prepareStatement(SQL_SELECT);
                    ResultSet rs = ps.executeQuery()) {
                hoaDons = this.mapRows(rs);
            }

            Map<String, List<ChiTietHoaDon>> chiTietTheoHoaDon = this.loadChiTietTheoHoaDon(connection);
            for (HoaDon hoaDon : hoaDons) {
                hoaDon.setDanhSachChiTietHoaDon(
                        chiTietTheoHoaDon.getOrDefault(hoaDon.getMaHoaDon(), new ArrayList<>()));
            }
            return hoaDons;
        }
    }

    public void insert(TransactionScope scope, HoaDon hoaDon, List<ChiTietHoaDon> chiTiets)
            throws SQLException {
        String sqlHoaDon = """
                INSERT INTO HoaDon (maHoaDon, maPhieuTiepNhan, maVoucher, trangThaiHoaDon,
                                    lyDoHuy, ghiChu, ngayTao, thoiGianThanhToan, mucGiamApDung)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = scope.getConnection().prepareStatement(sqlHoaDon)) {
            ps.setString(1, hoaDon.getMaHoaDon());
            ps.setString(2, hoaDon.getPhieuTiepNhan() == null ? null
                    : hoaDon.getPhieuTiepNhan().getMaPhieuTiepNhan());
            ps.setString(3, hoaDon.getVoucher() == null ? null : hoaDon.getVoucher().getMaVoucher());
            ps.setString(4, hoaDon.getTrangThaiHoaDon().name());
            ps.setString(5, hoaDon.getLyDoHuy());
            ps.setString(6, hoaDon.getGhiChu());
            LocalDateTime ngayTao = hoaDon.getNgayTao() != null ? hoaDon.getNgayTao() : LocalDateTime.now();
            ps.setTimestamp(7, Timestamp.valueOf(ngayTao));
            if (hoaDon.getThoiGianThanhToan() != null) {
                ps.setTimestamp(8, Timestamp.valueOf(hoaDon.getThoiGianThanhToan()));
            } else {
                ps.setNull(8, Types.TIMESTAMP);
            }
            if (hoaDon.getMucGiamApDung() != null) {
                ps.setDouble(9, hoaDon.getMucGiamApDung());
            } else {
                ps.setNull(9, Types.DECIMAL);
            }
            ps.executeUpdate();
        }

        this.insertChiTiet(scope, hoaDon.getMaHoaDon(), chiTiets);
    }

    public void insertChiTiet(TransactionScope scope, String maHoaDon, List<ChiTietHoaDon> chiTiets)
            throws SQLException {
        if (chiTiets == null || chiTiets.isEmpty()) {
            return;
        }
        String sql = """
                INSERT INTO ChiTietHoaDon (maHoaDon, loaiSanPham, maSanPham, soLuong, donGia)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            for (ChiTietHoaDon ct : chiTiets) {
                ps.setString(1, maHoaDon);
                ps.setString(2, ct.getSanPham().getLoaiSanPham().name());
                ps.setString(3, ct.getSanPham().getMaSanPham().trim());
                ps.setInt(4, ct.getSoLuong());
                if (ct.getDonGia() != null) {
                    ps.setDouble(5, ct.getDonGia());
                } else {
                    ps.setNull(5, Types.DOUBLE);
                }
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public void deleteChiTiet(TransactionScope scope, String maHoaDon) throws SQLException {
        String sql = "DELETE FROM ChiTietHoaDon WHERE maHoaDon = ?";
        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, maHoaDon);
            ps.executeUpdate();
        }
    }

    public boolean updateThongTin(TransactionScope scope, String maHoaDon, String maVoucher, String ghiChu,
            Double mucGiamApDung) throws SQLException {
        String sql = """
                UPDATE HoaDon
                SET maVoucher = ?, ghiChu = ?, mucGiamApDung = ?
                WHERE maHoaDon = ? AND trangThaiHoaDon = ?
                """;
        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            if (maVoucher == null || maVoucher.isBlank()) {
                ps.setNull(1, Types.VARCHAR);
            } else {
                ps.setString(1, maVoucher);
            }
            if (ghiChu == null || ghiChu.isBlank()) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, ghiChu);
            }
            if (mucGiamApDung == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setDouble(3, mucGiamApDung);
            }
            ps.setString(4, maHoaDon);
            ps.setString(5, TrangThaiHoaDon.CHO_THANH_TOAN.name());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(TransactionScope scope, String maHoaDon) throws SQLException {
        this.deleteChiTiet(scope, maHoaDon);
        String sql = "DELETE FROM HoaDon WHERE maHoaDon = ?";
        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, maHoaDon);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean huy(TransactionScope scope, String maHoaDon, String lyDoHuy,
            TrangThaiHoaDon trangThaiNguon) throws SQLException {
        String sql = """
                UPDATE HoaDon
                SET trangThaiHoaDon = ?, lyDoHuy = ?
                WHERE maHoaDon = ? AND trangThaiHoaDon = ?
                """;
        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, TrangThaiHoaDon.DA_HUY.name());
            ps.setString(2, lyDoHuy);
            ps.setString(3, maHoaDon);
            ps.setString(4, trangThaiNguon.name());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean capNhatThanhToan(TransactionScope scope, HoaDon hoaDon, LocalDateTime thoiGian,
            Double mucGiamApDung) throws SQLException {
        String sql = """
                UPDATE HoaDon
                SET trangThaiHoaDon = ?, thoiGianThanhToan = ?, mucGiamApDung = ?,
                    phuongThucThanhToan = ?, soTienThanhToan = ?, maNhanVienThuTien = ?,
                    ghiChuThanhToan = ?
                WHERE maHoaDon = ? AND trangThaiHoaDon = ?
                """;
        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, TrangThaiHoaDon.DA_THANH_TOAN.name());
            ps.setTimestamp(2, Timestamp.valueOf(thoiGian != null ? thoiGian : LocalDateTime.now()));
            if (mucGiamApDung == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setDouble(3, mucGiamApDung);
            }

            if (hoaDon.getPhuongThucThanhToan() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, hoaDon.getPhuongThucThanhToan().name());
            }

            BigDecimal soTien = hoaDon.getSoTienThanhToan();
            if (soTien == null) {
                ps.setNull(5, Types.DECIMAL);
            } else {
                ps.setBigDecimal(5, soTien);
            }

            String maNhanVien = hoaDon.getNhanVienThuTien() == null
                    ? null
                    : hoaDon.getNhanVienThuTien().getMaNhanVien();
            if (maNhanVien == null) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, maNhanVien);
            }

            if (hoaDon.getGhiChuThanhToan() == null) {
                ps.setNull(7, Types.NVARCHAR);
            } else {
                ps.setString(7, hoaDon.getGhiChuThanhToan());
            }

            ps.setString(8, hoaDon.getMaHoaDon());
            ps.setString(9, TrangThaiHoaDon.CHO_THANH_TOAN.name());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    protected HoaDon mapRow(ResultSet rs) throws SQLException {
        HoaDon hoaDon = new HoaDon();
        hoaDon.setMaHoaDon(rs.getString("maHoaDon"));
        hoaDon.setPhieuTiepNhan(new PhieuTiepNhan(rs.getString("maPhieuTiepNhan")));
        String maVoucher = rs.getString("maVoucher");
        hoaDon.setVoucher(maVoucher == null ? null : new Voucher(maVoucher));
        hoaDon.setTrangThaiHoaDon(TrangThaiHoaDon.valueOf(rs.getString("trangThaiHoaDon")));
        hoaDon.setLyDoHuy(rs.getString("lyDoHuy"));
        hoaDon.setGhiChu(rs.getString("ghiChu"));
        hoaDon.setNgayTao(rs.getObject("ngayTao", LocalDateTime.class));
        hoaDon.setThoiGianThanhToan(rs.getObject("thoiGianThanhToan", LocalDateTime.class));
        double mucGiamApDung = rs.getDouble("mucGiamApDung");
        hoaDon.setMucGiamApDung(rs.wasNull() ? null : mucGiamApDung);

        String phuongThuc = rs.getString("phuongThucThanhToan");
        hoaDon.setPhuongThucThanhToan(phuongThuc == null
                ? null
                : PhuongThucThanhToan.valueOf(phuongThuc));

        hoaDon.setSoTienThanhToan(rs.getBigDecimal("soTienThanhToan"));

        String maNhanVienThuTien = rs.getString("maNhanVienThuTien");
        if (maNhanVienThuTien != null) {
            NhanVien nhanVien = new NhanVien(maNhanVienThuTien);
            nhanVien.setHoTen(rs.getString("tenNhanVienThuTien"));
            hoaDon.setNhanVienThuTien(nhanVien);
        }

        hoaDon.setGhiChuThanhToan(rs.getString("ghiChuThanhToan"));
        return hoaDon;
    }

    private Map<String, List<ChiTietHoaDon>> loadChiTietTheoHoaDon(Connection connection) throws SQLException {
        Map<String, List<ChiTietHoaDon>> chiTietTheoHoaDon = new HashMap<>();
        try (PreparedStatement ps = connection.prepareStatement(SQL_SELECT_CHI_TIET);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ChiTietHoaDon chiTiet = this.mapChiTiet(rs);
                chiTietTheoHoaDon
                        .computeIfAbsent(chiTiet.getHoaDon().getMaHoaDon(), ma -> new ArrayList<>())
                        .add(chiTiet);
            }
        }
        return chiTietTheoHoaDon;
    }

    private List<ChiTietHoaDon> loadDanhSachChiTiet(Connection connection, String maHoaDon) throws SQLException {
        List<ChiTietHoaDon> chiTietList = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(SQL_SELECT_CHI_TIET + " WHERE cthd.maHoaDon = ?")) {
            ps.setString(1, maHoaDon);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    chiTietList.add(this.mapChiTiet(rs));
                }
            }
        }
        return chiTietList;
    }

    private ChiTietHoaDon mapChiTiet(ResultSet rs) throws SQLException {
        ChiTietHoaDon chiTiet = new ChiTietHoaDon();
        chiTiet.setHoaDon(new HoaDon(rs.getString("maHoaDon")));
        chiTiet.setSanPham(this.mapSanPham(rs));
        chiTiet.setSoLuong(rs.getInt("soLuong"));
        chiTiet.setDonGia(rs.getDouble("donGia"));
        return chiTiet;
    }

    private SanPham mapSanPham(ResultSet rs) throws SQLException {
        LoaiSanPham loaiSanPham = LoaiSanPham.valueOf(rs.getString("loaiSanPham"));
        String maSanPham = rs.getString("maSanPham");
        if (loaiSanPham == LoaiSanPham.PHU_TUNG) {
            String tenPhuTung = rs.getString("tenPhuTung");
            if (tenPhuTung == null) {
                // Sản phẩm đã bị xoá khỏi danh mục: chỉ còn tham chiếu theo mã.
                return new PhuTung(maSanPham);
            }
            String maNhaCungCap = rs.getString("maNhaCungCap");
            return new PhuTung(maSanPham, tenPhuTung, rs.getString("ptMoTa"), rs.getString("ptAnhUrl"),
                    rs.getDouble("donGiaNhap"), rs.getInt("soLuongTon"),
                    maNhaCungCap == null ? null : new NhaCungCap(maNhaCungCap));
        }
        String tenDichVu = rs.getString("tenDichVu");
        if (tenDichVu == null) {
            return new DichVu(maSanPham);
        }
        return new DichVu(maSanPham, tenDichVu, rs.getString("dvMoTa"), rs.getString("dvAnhUrl"),
                rs.getDouble("dvDonGia"));
    }
}