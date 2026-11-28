package iuh.fit.service;

import iuh.fit.core.context.AppContext;
import iuh.fit.dao.KhachHangDAO;
import iuh.fit.dao.PhieuTiepNhanDAO;
import iuh.fit.dao.TransactionScope;
import iuh.fit.dao.XeDAO;
import iuh.fit.dto.DanhSachPhieuTiepNhanCriteria;
import iuh.fit.dto.PaginatedResult;
import iuh.fit.dto.PhieuTiepNhanView;
import iuh.fit.entity.HoaDon;
import iuh.fit.entity.KhachHang;
import iuh.fit.entity.NhanVien;
import iuh.fit.entity.PhieuTiepNhan;
import iuh.fit.entity.Xe;
import iuh.fit.enumeration.LoaiMa;
import iuh.fit.enumeration.TrangThaiHoaDon;
import iuh.fit.enumeration.TrangThaiPhieuTiepNhan;
import iuh.fit.util.TextNormalizerUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PhieuTiepNhanService {

    private static final String ERROR_DU_LIEU = "app.phieuTiepNhan.loiDuLieu";
    private static final String ERROR_NHAN_VIEN = "app.phieuTiepNhan.loiNhanVien";
    private static final String ERROR_KHACH_HANG = "app.phieuTiepNhan.loiKhachHang";
    private static final String ERROR_BIEN_SO = "app.phieuTiepNhan.loiBienSo";
    private static final String ERROR_KHACH_HANG_NOT_FOUND = "app.phieuTiepNhan.loiKhachHangKhongTonTai";
    private static final String ERROR_BIEN_SO_NOT_FOUND = "app.phieuTiepNhan.loiBienSoKhongTonTai";
    private static final String ERROR_TRANG_THAI_CUOI = "app.phieuTiepNhan.loiTrangThaiCuoi";
    private static final String ERROR_TRANG_THAI_KHONG_HOP_LE = "app.phieuTiepNhan.loiTrangThaiKhongHopLe";
    private static final String ERROR_MO_TA_TRONG = "app.phieuTiepNhan.loiMoTaTrong";
    private static final String ERROR_GHI_DU_LIEU = "app.phieuTiepNhan.loiGhiDuLieu";
    private static final String ERROR_PHIEU_NOT_FOUND = "app.phieuTiepNhan.khongTonTai";
    private static final String ERROR_CHI_SUA_KHI_DA_KET_THUC = "app.phieuTiepNhan.chiSuaKhiDaKetThuc";

    private final PhieuTiepNhanDAO phieuTiepNhanDAO = new PhieuTiepNhanDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final XeDAO xeDAO = new XeDAO();
    private final MaService maService = new MaService();
    private final HoaDonService hoaDonService = new HoaDonService();

    public PhieuTiepNhan create(PhieuTiepNhan phieu) throws SQLException {
        try (TransactionScope scope = TransactionScope.begin()) {
            PhieuTiepNhan ketQua = this.create(scope, phieu);
            scope.commit();
            return ketQua;
        }
    }

    public PhieuTiepNhan create(TransactionScope scope, PhieuTiepNhan phieu) throws SQLException {
        if (phieu != null) {
            NhanVien nguoiDung = AppContext.getInstance().getCurrentUser();
            phieu.setNhanVien(nguoiDung);
        }

        this.validate(scope, phieu);

        String moTa = phieu.getMoTa() == null ? "" : phieu.getMoTa().trim();
        if (moTa.isBlank()) {
            throw new IllegalArgumentException(ERROR_MO_TA_TRONG);
        }
        phieu.setMoTa(moTa);

        LocalDateTime now = LocalDateTime.now();

        if (phieu.getNgayTao() == null) {
            phieu.setNgayTao(now);
        }

        if (phieu.getTrangThai() == null) {
            phieu.setTrangThai(TrangThaiPhieuTiepNhan.TIEP_NHAN);
        }

        phieu.setMaPhieuTiepNhan(this.maService.genMa(scope, LoaiMa.PTN));
        if (!this.phieuTiepNhanDAO.insert(scope, phieu)) {
            throw new SQLException(ERROR_GHI_DU_LIEU);
        }

        return phieu;
    }

    public void update(PhieuTiepNhan phieu) throws SQLException {
        String ma = phieu == null ? null : phieu.getMaPhieuTiepNhan();
        if (ma == null || ma.isBlank()) {
            throw new IllegalArgumentException(ERROR_PHIEU_NOT_FOUND);
        }

        PhieuTiepNhan hienTai = this.phieuTiepNhanDAO.findById(ma)
                .orElseThrow(() -> new IllegalArgumentException(ERROR_PHIEU_NOT_FOUND));

        if (hienTai.getTrangThai() == TrangThaiPhieuTiepNhan.HOAN_THANH
                || hienTai.getTrangThai() == TrangThaiPhieuTiepNhan.DA_HUY) {
            throw new IllegalStateException(ERROR_CHI_SUA_KHI_DA_KET_THUC);
        }

        this.kiemTraChuyenTrangThai(hienTai.getTrangThai(), phieu.getTrangThai());
        if (phieu.getTrangThai() == TrangThaiPhieuTiepNhan.DA_HUY) {
            throw new IllegalArgumentException("app.phieuTiepNhan.huyBangNut");
        }

        String moTa = phieu.getMoTa() == null ? "" : phieu.getMoTa().trim();
        if (moTa.isBlank()) {
            throw new IllegalArgumentException(ERROR_MO_TA_TRONG);
        }
        phieu.setMoTa(moTa);

        if (!this.phieuTiepNhanDAO.update(phieu, hienTai.getTrangThai())) {
            throw new IllegalStateException(ERROR_TRANG_THAI_KHONG_HOP_LE);
        }
    }

    public List<TrangThaiPhieuTiepNhan> trangThaiKeTiep(TrangThaiPhieuTiepNhan hienTai) {
        if (hienTai == null || hienTai == TrangThaiPhieuTiepNhan.DA_HUY) {
            return List.of();
        }

        List<TrangThaiPhieuTiepNhan> keTiep = new ArrayList<>();
        for (TrangThaiPhieuTiepNhan trangThai : TrangThaiPhieuTiepNhan.values()) {
            if (trangThai != TrangThaiPhieuTiepNhan.DA_HUY
                    && trangThai.ordinal() == hienTai.ordinal() + 1) {
                keTiep.add(trangThai);
            }
        }
        return keTiep;
    }

    public void chuyenTrangThai(String maPhieuTiepNhan, TrangThaiPhieuTiepNhan moi) throws SQLException {
        String ma = maPhieuTiepNhan == null ? "" : maPhieuTiepNhan.trim();
        if (ma.isEmpty()) {
            throw new IllegalArgumentException(ERROR_PHIEU_NOT_FOUND);
        }

        PhieuTiepNhan hienTai = this.phieuTiepNhanDAO.findById(ma)
                .orElseThrow(() -> new IllegalArgumentException(ERROR_PHIEU_NOT_FOUND));

        if (moi == null) {
            throw new IllegalArgumentException(ERROR_DU_LIEU);
        }
        if (moi == TrangThaiPhieuTiepNhan.DA_HUY) {
            throw new IllegalArgumentException("app.phieuTiepNhan.huyBangNut");
        }

        this.kiemTraChuyenTrangThai(hienTai.getTrangThai(), moi);

        PhieuTiepNhan phieuMoi = new PhieuTiepNhan();
        phieuMoi.setMaPhieuTiepNhan(hienTai.getMaPhieuTiepNhan());
        phieuMoi.setMoTa(hienTai.getMoTa());
        phieuMoi.setTrangThai(moi);

        try (TransactionScope scope = TransactionScope.begin()) {
            if (!this.phieuTiepNhanDAO.update(scope, phieuMoi, hienTai.getTrangThai())) {
                throw new IllegalStateException(ERROR_TRANG_THAI_KHONG_HOP_LE);
            }
            scope.commit();
        }
    }

    public void huyPhieu(String maPhieuTiepNhan, String lyDoHuy) throws SQLException {
        PhieuTiepNhan phieu = this.getById(maPhieuTiepNhan);
        if (phieu.getTrangThai() == TrangThaiPhieuTiepNhan.DA_HUY) {
            throw new IllegalArgumentException(ERROR_TRANG_THAI_CUOI);
        }

        Optional<HoaDon> hoaDon = this.hoaDonService.timTheoPhieuTiepNhan(phieu.getMaPhieuTiepNhan());
        if (hoaDon.isPresent() && hoaDon.get().getTrangThaiHoaDon() == TrangThaiHoaDon.DA_THANH_TOAN) {
            throw new IllegalArgumentException("app.phieuTiepNhan.loiHoaDonDaThanhToan");
        }
        boolean huyHoaDon = hoaDon.isPresent()
                && hoaDon.get().getTrangThaiHoaDon() == TrangThaiHoaDon.CHO_THANH_TOAN;
        if (huyHoaDon && this.isBlank(lyDoHuy)) {
            throw new IllegalArgumentException("app.hoaDon.loiLyDoHuy");
        }

        TrangThaiPhieuTiepNhan trangThaiCu = phieu.getTrangThai();
        try (TransactionScope scope = TransactionScope.begin()) {
            if (huyHoaDon) {
                this.hoaDonService.huy(scope, hoaDon.get(), lyDoHuy);
            }
            phieu.setTrangThai(TrangThaiPhieuTiepNhan.DA_HUY);
            if (!this.phieuTiepNhanDAO.update(scope, phieu, trangThaiCu)) {
                throw new IllegalStateException(ERROR_TRANG_THAI_KHONG_HOP_LE);
            }
            scope.commit();
        }
    }

    public PhieuTiepNhan getById(String maPhieuTiepNhan) throws SQLException {
        String ma = maPhieuTiepNhan == null ? "" : maPhieuTiepNhan.trim();
        if (ma.isEmpty()) {
            throw new IllegalArgumentException(ERROR_PHIEU_NOT_FOUND);
        }
        return this.phieuTiepNhanDAO.findById(ma)
                .orElseThrow(() -> new IllegalArgumentException(ERROR_PHIEU_NOT_FOUND));
    }

    public PaginatedResult<PhieuTiepNhanView> search(DanhSachPhieuTiepNhanCriteria criteria) throws SQLException {
        DanhSachPhieuTiepNhanCriteria filter = criteria == null
                ? DanhSachPhieuTiepNhanCriteria.macDinh()
                : criteria;

        Map<String, String> tenKhachHangTheoMa = new HashMap<>();
        Map<String, String> sdtTheoMa = new HashMap<>();
        for (KhachHang khachHang : this.khachHangDAO.findAll()) {
            String maKhachHang = khachHang.getMaKhachHang();
            tenKhachHangTheoMa.putIfAbsent(maKhachHang, khachHang.getHoTen() == null ? "" : khachHang.getHoTen());
            sdtTheoMa.putIfAbsent(maKhachHang, khachHang.getSdt() == null ? "" : khachHang.getSdt());
        }

        List<PhieuTiepNhanView> views = new ArrayList<>();
        for (PhieuTiepNhan phieu : this.phieuTiepNhanDAO.findAll()) {
            String tenKhachHang = tenKhachHangTheoMa.get(this.maKhachHangCua(phieu));
            if (tenKhachHang == null) {
                tenKhachHang = "";
            }
            String sdt = sdtTheoMa.get(this.maKhachHangCua(phieu));
            if (sdt == null) {
                sdt = "";
            }
            if (this.matches(phieu, tenKhachHang, sdt, filter)) {
                views.add(new PhieuTiepNhanView(
                        phieu.getMaPhieuTiepNhan(),
                        phieu.getXe().getBienSo(),
                        tenKhachHang,
                        sdt,
                        phieu.getMoTa(),
                        phieu.getTrangThai(),
                        phieu.getNgayTao()));
            }
        }

        views.sort(Comparator.comparing(
                PhieuTiepNhanView::ngayTao,
                Comparator.nullsLast(Comparator.reverseOrder())));

        return PaginatedResult.of(views, filter);
    }

    public List<PhieuTiepNhan> getDanhSachTheoKhachHang(String maKhachHang) throws SQLException {
        return this.phieuTiepNhanDAO.findAll().stream()
                .filter(p -> maKhachHang != null && maKhachHang.equals(this.maKhachHangCua(p)))
                .filter(p -> p.getTrangThai() != TrangThaiPhieuTiepNhan.DA_HUY)
                .sorted(Comparator.comparing(
                        PhieuTiepNhan::getNgayTao,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private String maNhanVienCua(PhieuTiepNhan phieu) {
        if (phieu == null || phieu.getNhanVien() == null || phieu.getNhanVien().getMaNhanVien() == null) {
            return "";
        }
        return phieu.getNhanVien().getMaNhanVien();
    }

    private String maKhachHangCua(PhieuTiepNhan phieu) {
        if (phieu == null || phieu.getKhachHang() == null || phieu.getKhachHang().getMaKhachHang() == null) {
            return "";
        }
        return phieu.getKhachHang().getMaKhachHang();
    }

    private void validate(TransactionScope scope, PhieuTiepNhan phieu) throws SQLException {
        if (phieu == null) {
            throw new IllegalArgumentException(ERROR_DU_LIEU);
        }
        if (this.maNhanVienCua(phieu).isBlank()) {
            throw new IllegalArgumentException(ERROR_NHAN_VIEN);
        }
        if (this.maKhachHangCua(phieu).isBlank()) {
            throw new IllegalArgumentException(ERROR_KHACH_HANG);
        }
        if (phieu.getXe() == null || phieu.getXe().getBienSo() == null
                || phieu.getXe().getBienSo().isBlank()) {
            throw new IllegalArgumentException(ERROR_BIEN_SO);
        }
        if (this.khachHangDAO.findById(scope, this.maKhachHangCua(phieu)).isEmpty()) {
            throw new IllegalArgumentException(ERROR_KHACH_HANG_NOT_FOUND);
        }
        Xe xe = this.xeDAO.findById(scope, phieu.getXe().getBienSo())
                .orElseThrow(() -> new IllegalArgumentException(ERROR_BIEN_SO_NOT_FOUND));
        phieu.setXe(xe);
    }

    private void kiemTraChuyenTrangThai(TrangThaiPhieuTiepNhan hienTai, TrangThaiPhieuTiepNhan moi) {
        if (moi == null) {
            throw new IllegalArgumentException(ERROR_DU_LIEU);
        }
        if (moi == hienTai) {
            return;
        }
        if (hienTai == TrangThaiPhieuTiepNhan.DA_HUY) {
            throw new IllegalArgumentException(ERROR_TRANG_THAI_CUOI);
        }
        if (moi == TrangThaiPhieuTiepNhan.DA_HUY) {
            return;
        }
        if (!this.trangThaiKeTiep(hienTai).contains(moi)) {
            throw new IllegalArgumentException(ERROR_TRANG_THAI_KHONG_HOP_LE);
        }
    }

    private boolean matches(PhieuTiepNhan phieu, String tenKhachHang, String sdt, DanhSachPhieuTiepNhanCriteria filter) {
        if (!this.containsText(filter.maPhieuTiepNhan(), phieu.getMaPhieuTiepNhan())) {
            return false;
        }
        if (!this.containsText(filter.bienSo(), phieu.getXe().getBienSo())) {
            return false;
        }
        if (!this.containsText(filter.tenKhachHang(), tenKhachHang)) {
            return false;
        }
        if (!this.containsText(filter.sdt(), sdt)) {
            return false;
        }
        if (!this.containsText(filter.moTa(), phieu.getMoTa())) {
            return false;
        }
        if (filter.trangThai() != null && filter.trangThai() != phieu.getTrangThai()) {
            return false;
        }
        if (this.isEarlierThan(phieu.getNgayTao(), filter.ngayTaoTu())) {
            return false;
        }
        if (this.isLaterThan(phieu.getNgayTao(), filter.ngayTaoDen())) {
            return false;
        }
        if (!this.isBlank(filter.timNhanh())) {
            String combined = phieu.getMaPhieuTiepNhan() + " " + phieu.getXe().getBienSo() + " "
                    + tenKhachHang + " " + sdt + " " + phieu.getMoTa();
            if (!TextNormalizerUtil.normalize(combined)
                    .contains(TextNormalizerUtil.normalize(filter.timNhanh()))) {
                return false;
            }
        }
        return true;
    }

    private boolean containsText(String filterValue, String value) {
        if (this.isBlank(filterValue)) {
            return true;
        }
        return TextNormalizerUtil.normalize(value)
                .contains(TextNormalizerUtil.normalize(filterValue));
    }

    private boolean isEarlierThan(LocalDateTime ngayTao, LocalDate bound) {
        return bound != null && (ngayTao == null || ngayTao.toLocalDate().isBefore(bound));
    }

    private boolean isLaterThan(LocalDateTime ngayTao, LocalDate bound) {
        return bound != null && (ngayTao == null || ngayTao.toLocalDate().isAfter(bound));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public List<PhieuTiepNhan> findAll() throws SQLException {
        return this.phieuTiepNhanDAO.findAll();
    }
}
