package iuh.fit.entity;

import iuh.fit.enumeration.TrangThaiPhieuTiepNhan;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PhieuTiepNhan {
    private String maPhieuTiepNhan;
    private LocalDateTime ngayTao;
    private String moTa;
    private TrangThaiPhieuTiepNhan trangThai;
    private NhanVien nhanVien;
    private KhachHang khachHang;
    private Xe xe;
    private List<VanDeKyThuat> danhSachVanDeKyThuat = new ArrayList<>();

    public PhieuTiepNhan() {
    }

    public PhieuTiepNhan(String maPhieuTiepNhan) {
        this.maPhieuTiepNhan = maPhieuTiepNhan;
    }

    public PhieuTiepNhan(String maPhieuTiepNhan, LocalDateTime ngayTao, String moTa, TrangThaiPhieuTiepNhan trangThai,
            NhanVien nhanVien, KhachHang khachHang, Xe xe) {
        this.maPhieuTiepNhan = maPhieuTiepNhan;
        this.ngayTao = ngayTao;
        this.moTa = moTa;
        this.trangThai = trangThai;
        this.nhanVien = nhanVien;
        this.khachHang = khachHang;
        this.xe = xe;
    }

    public String getMaPhieuTiepNhan() {
        return maPhieuTiepNhan;
    }

    public void setMaPhieuTiepNhan(String maPhieuTiepNhan) {
        this.maPhieuTiepNhan = maPhieuTiepNhan;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public TrangThaiPhieuTiepNhan getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiPhieuTiepNhan trangThai) {
        this.trangThai = trangThai;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
    }

    public KhachHang getKhachHang() {
        return khachHang;
    }

    public void setKhachHang(KhachHang khachHang) {
        this.khachHang = khachHang;
    }

    public Xe getXe() {
        return xe;
    }

    public void setXe(Xe xe) {
        this.xe = xe;
    }

    public List<VanDeKyThuat> getDanhSachVanDeKyThuat() {
        return danhSachVanDeKyThuat;
    }

    public void setDanhSachVanDeKyThuat(List<VanDeKyThuat> danhSachVanDeKyThuat) {
        this.danhSachVanDeKyThuat = danhSachVanDeKyThuat;
    }
}
