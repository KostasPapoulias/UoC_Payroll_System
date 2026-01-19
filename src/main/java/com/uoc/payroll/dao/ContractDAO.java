package com.uoc.payroll.dao;

import com.uoc.payroll.Db;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Fetches active contracts for contract employees
 */
public class ContractDAO {

    private final Db db;

    public ContractDAO(Db db) {
        this.db = db;
    }

    public ContractInfo findActiveContract(int employeeId, LocalDate paymentDate) throws SQLException {
        String sql = "SELECT contract_id, salary_amount, start_date, end_date " +
                "FROM contract " +
                "WHERE employee_id = ? AND start_date <= ? AND (end_date IS NULL OR end_date >= ?) " +
                "ORDER BY (end_date IS NULL) DESC, end_date DESC LIMIT 1";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            Date payDate = Date.valueOf(paymentDate);
            ps.setInt(1, employeeId);
            ps.setDate(2, payDate);
            ps.setDate(3, payDate);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ContractInfo(
                            rs.getInt("contract_id"),
                            rs.getBigDecimal("salary_amount"),
                            rs.getDate("start_date").toLocalDate(),
                            rs.getDate("end_date") == null ? null : rs.getDate("end_date").toLocalDate()
                    );
                }
            }
        }
        return null;
    }

    
    public BigDecimal findActiveContractSalary(int employeeId, LocalDate paymentDate) throws SQLException {
        ContractInfo contract = findActiveContract(employeeId, paymentDate);
        return contract != null ? contract.getSalaryAmount() : null;
    }

    public static class ContractInfo {
        private final int contractId;
        private final BigDecimal salaryAmount;
        private final LocalDate startDate;
        private final LocalDate endDate;

        public ContractInfo(int contractId, BigDecimal salaryAmount, LocalDate startDate, LocalDate endDate) {
            this.contractId = contractId;
            this.salaryAmount = salaryAmount;
            this.startDate = startDate;
            this.endDate = endDate;
        }

        public int getContractId() { return contractId; }
        public BigDecimal getSalaryAmount() { return salaryAmount; }
        public LocalDate getStartDate() { return startDate; }
        public LocalDate getEndDate() { return endDate; }
    }
    
    
    public void saveContract(Connection conn, int employeeId, LocalDate startDate, LocalDate endDate, BigDecimal salary) throws SQLException {
        String sql = "INSERT INTO contract (employee_id, start_date, end_date, salary_amount) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setDate(2, Date.valueOf(startDate));
            ps.setDate(3, Date.valueOf(endDate));
            ps.setBigDecimal(4, salary);
            ps.executeUpdate();
        }
    }
}
