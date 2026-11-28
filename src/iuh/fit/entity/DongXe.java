package iuh.fit.entity;

public class DongXe {
    private String maDongXe;
    private HangXe hangXe;
    private String ten;

    public DongXe() {
    }

    public DongXe(String maDongXe) {
        this.maDongXe = maDongXe;
    }

    public DongXe(String maDongXe, HangXe hangXe, String ten) {
        this.maDongXe = maDongXe;
        this.hangXe = hangXe;
        this.ten = ten;
    }

    public String getMaDongXe() {
        return maDongXe;
    }

    public void setMaDongXe(String maDongXe) {
        this.maDongXe = maDongXe;
    }

    public HangXe getHangXe() {
        return hangXe;
    }

    public void setHangXe(HangXe hangXe) {
        this.hangXe = hangXe;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    @Override
    public String toString() {
        return this.ten;
    }
}
