package iuh.fit.entity;

public class DoiXe {
    private String maDoiXe;
    private DongXe dongXe;
    private int namSX;

    public DoiXe() {
    }

    public DoiXe(String maDoiXe) {
        this.maDoiXe = maDoiXe;
    }

    public DoiXe(String maDoiXe, DongXe dongXe, int namSX) {
        this.maDoiXe = maDoiXe;
        this.dongXe = dongXe;
        this.namSX = namSX;
    }

    public String getMaDoiXe() {
        return maDoiXe;
    }

    public void setMaDoiXe(String maDoiXe) {
        this.maDoiXe = maDoiXe;
    }

    public DongXe getDongXe() {
        return dongXe;
    }

    public void setDongXe(DongXe dongXe) {
        this.dongXe = dongXe;
    }

    public int getNamSX() {
        return namSX;
    }

    public void setNamSX(int namSX) {
        this.namSX = namSX;
    }

    @Override
    public String toString() {
        String ten = this.dongXe == null || this.dongXe.getTen() == null ? "" : this.dongXe.getTen();
        return ten.isEmpty() ? this.maDoiXe : ten + " - " + this.namSX;
    }
}
