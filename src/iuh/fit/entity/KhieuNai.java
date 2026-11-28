package iuh.fit.entity;

import iuh.fit.enumeration.TrangThaiKhieuNai;

import java.time.LocalDateTime;

public class KhieuNai {
    private String maKhieuNai;
    private KhachHang khachHang;
    private PhieuTiepNhan phieuTiepNhan;
    private String noiDung;
    private TrangThaiKhieuNai trangThai;
    private LocalDateTime ngayTao;

    public KhieuNai() {
    }

    public KhieuNai(String maKhieuNai, KhachHang khachHang, PhieuTiepNhan phieuTiepNhan, String noiDung,
            TrangThaiKhieuNai trangThai, LocalDateTime ngayTao) {
        this.maKhieuNai = maKhieuNai;
        this.khachHang = khachHang;
        this.phieuTiepNhan = phieuTiepNhan;
        this.noiDung = noiDung;
        this.trangThai = trangThai;
        this.ngayTao = ngayTao;
    }

    public String getMaKhieuNai() {
        return maKhieuNai;
    }

    public void setMaKhieuNai(String maKhieuNai) {
        this.maKhieuNai = maKhieuNai;
    }

    public KhachHang getKhachHang() {
        return khachHang;
    }

    public void setKhachHang(KhachHang khachHang) {
        this.khachHang = khachHang;
    }

    public PhieuTiepNhan getPhieuTiepNhan() {
        return phieuTiepNhan;
    }

    public void setPhieuTiepNhan(PhieuTiepNhan phieuTiepNhan) {
        this.phieuTiepNhan = phieuTiepNhan;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public TrangThaiKhieuNai getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiKhieuNai trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }
}
