package org.example;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class InvoiceRepository {

    private final Connection connection;

    public InvoiceRepository(Connection connection) {
        this.connection = connection;
    }


    // Q1 - Total par facture
    public List<InvoiceTotal> findInvoiceTotals() throws SQLException {

        String sql = """
            SELECT i.id, i.customer_name, i.status,
                   SUM(il.quantity * il.unit_price) AS total
            FROM invoice i
            JOIN invoice_line il ON i.id = il.invoice_id
            GROUP BY i.id, i.customer_name, i.status
            ORDER BY i.id
        """;

        List<InvoiceTotal> list = new ArrayList<>();

        PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            list.add(new InvoiceTotal(
                    rs.getInt("id"),
                    rs.getString("customer_name"),
                    InvoiceStatus.valueOf(rs.getString("status")),
                    rs.getBigDecimal("total")
            ));
        }

        return list;
    }


    // Q2 - Confirmed & Paid
    public List<InvoiceTotal> findConfirmedAndPaidInvoiceTotals() throws SQLException {

        String sql = """
            SELECT i.id, i.customer_name, i.status,
                   SUM(il.quantity * il.unit_price) AS total
            FROM invoice i
            JOIN invoice_line il ON i.id = il.invoice_id
            WHERE i.status IN ('CONFIRMED', 'PAID')
            GROUP BY i.id, i.customer_name, i.status
            ORDER BY i.id
        """;

        List<InvoiceTotal> list = new ArrayList<>();

        PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            list.add(new InvoiceTotal(
                    rs.getInt("id"),
                    rs.getString("customer_name"),
                    InvoiceStatus.valueOf(rs.getString("status")),
                    rs.getBigDecimal("total")
            ));
        }

        return list;
    }

    // Q3 - Totaux par statut
    public InvoiceStatusTotals computeStatusTotals() throws SQLException {

        String sql = """
            SELECT
                SUM(CASE WHEN i.status = 'PAID' THEN il.quantity * il.unit_price ELSE 0 END) AS total_paid,
                SUM(CASE WHEN i.status = 'CONFIRMED' THEN il.quantity * il.unit_price ELSE 0 END) AS total_confirmed,
                SUM(CASE WHEN i.status = 'DRAFT' THEN il.quantity * il.unit_price ELSE 0 END) AS total_draft
            FROM invoice i
            JOIN invoice_line il ON i.id = il.invoice_id
        """;

        PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        rs.next();

        return new InvoiceStatusTotals(
                rs.getBigDecimal("total_paid"),
                rs.getBigDecimal("total_confirmed"),
                rs.getBigDecimal("total_draft")
        );
    }

    // Q4 - Chiffre d’affaires pondéré HT
    public BigDecimal computeWeightedTurnover() throws SQLException {

        String sql = """
            SELECT
                SUM(
                    (il.quantity * il.unit_price) *
                    CASE
                        WHEN i.status = 'PAID' THEN 1
                        WHEN i.status = 'CONFIRMED' THEN 0.5
                        ELSE 0
                    END
                ) AS weighted_turnover
            FROM invoice i
            JOIN invoice_line il ON i.id = il.invoice_id
        """;

        PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        rs.next();

        return rs.getBigDecimal("weighted_turnover");
    }


    // Q5-A - HT / TVA / TTC
    public List<InvoiceTaxSummary> findInvoiceTaxSummaries() throws SQLException {

        String sql = """
            SELECT
                i.id,
                SUM(il.quantity * il.unit_price) AS total_ht,
                SUM(il.quantity * il.unit_price) * (t.rate / 100) AS total_tva,
                SUM(il.quantity * il.unit_price) * (1 + t.rate / 100) AS total_ttc
            FROM invoice i
            JOIN invoice_line il ON i.id = il.invoice_id
            CROSS JOIN tax_config t
            GROUP BY i.id, t.rate
            ORDER BY i.id
        """;

        List<InvoiceTaxSummary> list = new ArrayList<>();

        PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            list.add(new InvoiceTaxSummary(
                    rs.getInt("id"),
                    rs.getBigDecimal("total_ht"),
                    rs.getBigDecimal("total_tva"),
                    rs.getBigDecimal("total_ttc")
            ));
        }

        return list;
    }


    // Q5-B - CA TTC pondéré
    public BigDecimal computeWeightedTurnoverTtc() throws SQLException {

        String sql = """
            SELECT
                SUM(
                    (il.quantity * il.unit_price) *
                    (1 + t.rate / 100) *
                    CASE
                        WHEN i.status = 'PAID' THEN 1
                        WHEN i.status = 'CONFIRMED' THEN 0.5
                        ELSE 0
                    END
                ) AS weighted_turnover_ttc
            FROM invoice i
            JOIN invoice_line il ON i.id = il.invoice_id
            CROSS JOIN tax_config t
        """;

        PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        rs.next();

        return rs.getBigDecimal("weighted_turnover_ttc");
    }
}

