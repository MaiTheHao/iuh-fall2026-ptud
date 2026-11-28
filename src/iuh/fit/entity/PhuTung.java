package iuh.fit.entity;

import iuh.fit.enumeration.LoaiSanPham;

public class PhuTung extends SanPham {
    private Double donGiaNhap;
    private int soLuongTon;
    private NhaCungCap nhaCungCap;

    public PhuTung() {
    }

    public PhuTung(String maSanPham) {
        super(maSanPham, null, null, null);
    }

    public PhuTung(String maSanPham, String tenSanPham, String moTa, String anhUrl, Double donGiaNhap, int soLuongTon, NhaCungCap nhaCungCap) {
        super(maSanPham, tenSanPham, moTa, anhUrl);
        this.donGiaNhap = donGiaNhap;
        this.soLuongTon = soLuongTon;
        this.nhaCungCap = nhaCungCap;
    }

    @Override
    public LoaiSanPham getLoaiSanPham() {
        return LoaiSanPham.PHU_TUNG;
    }

    public Double getDonGiaNhap() {
        return donGiaNhap;
    }

    public void setDonGiaNhap(Double donGiaNhap) {
        this.donGiaNhap = donGiaNhap;
    }

    public int getSoLuongTon() {
        return soLuongTon;
    }

    public void setSoLuongTon(int soLuongTon) {
        this.soLuongTon = soLuongTon;
    }

    public NhaCungCap getNhaCungCap() {
        return nhaCungCap;
    }

    public void setNhaCungCap(NhaCungCap nhaCungCap) {
        this.nhaCungCap = nhaCungCap;
    }
}
