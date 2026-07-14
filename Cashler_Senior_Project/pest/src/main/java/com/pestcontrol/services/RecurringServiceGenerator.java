package com.pestcontrol.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

import com.pestcontrol.database.DatabaseManager;

//Class built to generate actual service orders from recurring services
public class RecurringServiceGenerator {

    public static void processDueRecurringServices() {
        try (Connection conn = DatabaseManager.getConnection()) {

        String sql = """
            SELECT RecurrID, CustomerID, ProgramID, Frequency, NextServiceDate, Price, Technician
            FROM recurringservices
            WHERE NextServiceDate BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY)
        """;

            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {

                int recurrId = rs.getInt("RecurrID");
                int customerId = rs.getInt("CustomerID");
                String program = rs.getString("ProgramID");
                String frequency = rs.getString("Frequency");
                LocalDate nextDate = LocalDate.parse(rs.getString("NextServiceDate"));
                double price = rs.getDouble("Price");
                String tech = rs.getString("Technician");

                //Create one-time service or essentially a service order
                createOneTimeService(conn, customerId, program, nextDate, tech, price);

                //Calculate next service date
                LocalDate newNextDate = switch (frequency) {
                    case "Monthly" -> nextDate.plusMonths(1);
                    case "Bi-Monthly" -> nextDate.plusMonths(2);
                    case "Quarterly" -> nextDate.plusMonths(3);
                    default -> nextDate;
                };

                //Update recurring service with new date
                updateNextServiceDate(conn, recurrId, newNextDate);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    //Class that actually creates the service order
    private static void createOneTimeService(Connection conn, int customerId, String program,
                                             LocalDate date, String tech, double price) throws Exception {

        String sql = """
            INSERT INTO onetimeservices
            (CustomerID, ServiceType, ServiceDate, ServiceTime, Technician, Price)
            VALUES (?, ?, ?, ?, ?)
        """;

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, customerId);
        stmt.setString(2, "Recurring: " + program);
        stmt.setString(3, date.toString());
        stmt.setString(4, tech);
        stmt.setDouble(5, price);

        stmt.executeUpdate();
    }
    //Class that updates when next service is
    private static void updateNextServiceDate(Connection conn, int recurrId, LocalDate newDate) throws Exception {

        String sql = """
            UPDATE recurringservices
            SET NextServiceDate = ?
            WHERE RecurrID = ?
        """;

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, newDate.toString());
        stmt.setInt(2, recurrId);

        stmt.executeUpdate();
    }
}