package iuh.fit.entity;

public class ChiTietPhieuNhapPhuTung {
    private PhieuNhapPhuTung phieuNhap;
    private PhuTung phuTung;
    private int soLuong;
    private Double donGiaNhap;

    public ChiTietPhieuNhapPhuTung() {
    }

    public ChiTietPhieuNhapPhuTung(PhieuNhapPhuTung phieuNhap, PhuTung phuTung, int soLuong, Double donGiaNhap) {
        this.phieuNhap = phieuNhap;
        this.phuTung = phuTung;
        this.soLuong = soLuong;
        this.donGiaNhap = donGiaNhap;
    }

    public PhieuNhapPhuTung getPhieuNhap() {
        return phieuNhap;
    }

    public void setPhieuNhap(PhieuNhapPhuTung phieuNhap) {
        this.phieuNhap = phieuNhap;
    }

    public PhuTung getPhuTung() {
        return phuTung;
    }

    public void setPhuTung(PhuTung phuTung) {
        this.phuTung = phuTung;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public Double getDonGiaNhap() {
        return donGiaNhap;
    }

    public void setDonGiaNhap(Double donGiaNhap) {
        this.donGiaNhap = donGiaNhap;
    }
}
