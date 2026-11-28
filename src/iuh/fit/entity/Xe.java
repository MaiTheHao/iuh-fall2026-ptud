package iuh.fit.entity;

public class Xe {
    private String bienSo;
    private DoiXe doiXe;
    private int odo;

    public Xe() {
    }

    public Xe(String bienSo, DoiXe doiXe, int odo) {
        this.bienSo = bienSo;
        this.doiXe = doiXe;
        this.odo = odo;
    }

    public String getBienSo() {
        return bienSo;
    }

    public void setBienSo(String bienSo) {
        this.bienSo = bienSo;
    }

    public DoiXe getDoiXe() {
        return doiXe;
    }

    public void setDoiXe(DoiXe doiXe) {
        this.doiXe = doiXe;
    }

    public int getOdo() {
        return odo;
    }

    public void setOdo(int odo) {
        this.odo = odo;
    }
}
