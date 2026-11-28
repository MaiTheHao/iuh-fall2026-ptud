package iuh.fit.dao;

import iuh.fit.core.config.DatabaseConfig;
import iuh.fit.entity.DoiXe;
import iuh.fit.entity.DongXe;
import iuh.fit.entity.HangXe;
import iuh.fit.entity.Xe;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public final class XeDAO extends BaseDao<Xe> {

    private static final String SQL_SELECT = """
            SELECT x.bienSo, x.maDoiXe, x.odo,
                   d.maHangXe, dx.maDongXe, h.ten AS tenHangXe, d.ten AS tenDongXe, dx.namSX
            FROM Xe x
            JOIN DoiXe dx ON dx.maDoiXe = x.maDoiXe
            JOIN DongXe d ON d.maDongXe = dx.maDongXe
            JOIN HangXe h ON h.maHangXe = d.maHangXe
            """;

    public Optional<Xe> findById(String bienSo) throws SQLException {
        return this.findOne(SQL_SELECT + " WHERE bienSo = ?", bienSo);
    }

    public Optional<Xe> findById(TransactionScope scope, String bienSo) throws SQLException {
        return this.findOne(scope, SQL_SELECT + " WHERE bienSo = ?", bienSo);
    }

    public List<Xe> findAll() throws SQLException {
        return this.findAll(SQL_SELECT);
    }

    public boolean existsByBienSo(String bienSo) throws SQLException {
        String sql = """
                SELECT 1 FROM Xe
                WHERE bienSo = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bienSo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsByBienSo(TransactionScope scope, String bienSo) throws SQLException {
        String sql = """
                SELECT 1 FROM Xe
                WHERE bienSo = ?
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, bienSo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(Xe xe) throws SQLException {
        try (TransactionScope scope = TransactionScope.begin()) {
            boolean inserted = this.insert(scope, xe);
            scope.commit();
            return inserted;
        }
    }

    public boolean insert(TransactionScope scope, Xe xe) throws SQLException {
        String sql = """
                INSERT INTO Xe (bienSo, maDoiXe, odo)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, xe.getBienSo());
            ps.setString(2, xe.getDoiXe().getMaDoiXe());
            ps.setInt(3, xe.getOdo());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Xe xe) throws SQLException {
        try (TransactionScope scope = TransactionScope.begin()) {
            boolean updated = this.update(scope, xe);
            scope.commit();
            return updated;
        }
    }

    public boolean update(TransactionScope scope, Xe xe) throws SQLException {
        String sql = """
                UPDATE Xe
                SET maDoiXe = ?, odo = ?
                WHERE bienSo = ?
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, xe.getDoiXe().getMaDoiXe());
            ps.setInt(2, xe.getOdo());
            ps.setString(3, xe.getBienSo());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsInKhachHangXe(String bienSo)
            throws SQLException {
        String sql = """
                SELECT 1 FROM KhachHang_Xe
                WHERE bienSo = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bienSo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsPhieuTiepNhan(String bienSo)
            throws SQLException {
        String sql = """
                SELECT 1 FROM PhieuTiepNhan
                WHERE bienSo = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bienSo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean delete(String bienSo) throws SQLException {
        try (TransactionScope scope = TransactionScope.begin()) {
            boolean deleted = this.delete(scope, bienSo);
            scope.commit();
            return deleted;
        }
    }

    private boolean delete(TransactionScope scope, String bienSo) throws SQLException {
        String sql = """
                DELETE FROM Xe
                WHERE bienSo = ?
                """;

        try (PreparedStatement ps = scope.getConnection().prepareStatement(sql)) {
            ps.setString(1, bienSo);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    protected Xe mapRow(ResultSet rs) throws SQLException {
        HangXe hangXe = new HangXe(
                rs.getString("maHangXe"),
                rs.getString("tenHangXe"));
        DongXe dongXe = new DongXe(
                rs.getString("maDongXe"),
                hangXe,
                rs.getString("tenDongXe"));
        DoiXe doiXe = new DoiXe(
                rs.getString("maDoiXe"),
                dongXe,
                rs.getInt("namSX"));
        return new Xe(
                rs.getString("bienSo"),
                doiXe,
                rs.getInt("odo"));
    }
}
