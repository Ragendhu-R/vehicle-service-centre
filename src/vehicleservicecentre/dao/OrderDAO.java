package vehicleservicecentre.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import vehicleservicecentre.model.Order;
import vehicleservicecentre.model.OrderDetail;
import vehicleservicecentre.util.DatabaseConnection;

public class OrderDAO {

    public boolean createOrder(Order order, List<OrderDetail> details) {
        String sqlOrder = "INSERT INTO Orders (order_id, customer_id, vehicle_id, order_date, total_amount) VALUES (order_seq.NEXTVAL, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO Order_Details (order_detail_id, order_id, service_id, quantity, subtotal) VALUES (order_detail_seq.NEXTVAL, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // 1. Insert Order and retrieve generated order_id
            int newOrderId = -1;
            try (PreparedStatement pstmtOrder = conn.prepareStatement(sqlOrder, new String[]{"order_id"})) {
                pstmtOrder.setInt(1, order.getCustomerId());
                pstmtOrder.setInt(2, order.getVehicleId());
                pstmtOrder.setDate(3, Date.valueOf(order.getOrderDate()));
                pstmtOrder.setDouble(4, order.getTotalAmount());
                pstmtOrder.executeUpdate();

                try (ResultSet rs = pstmtOrder.getGeneratedKeys()) {
                    if (rs.next()) {
                        newOrderId = rs.getInt(1); // Oracle standard approach for returning into
                    } else {
                        // fallback for specific drivers if getGeneratedKeys doesn't return the ID correctly
                        String idQuery = "SELECT order_seq.CURRVAL FROM DUAL";
                        try (Statement stmtId = conn.createStatement();
                             ResultSet rsId = stmtId.executeQuery(idQuery)) {
                            if (rsId.next()) {
                                newOrderId = rsId.getInt(1);
                            }
                        }
                    }
                }
            }

            if (newOrderId == -1) {
                conn.rollback();
                return false;
            }

            // 2. Insert Order Details
            try (PreparedStatement pstmtDetail = conn.prepareStatement(sqlDetail)) {
                for (OrderDetail detail : details) {
                    pstmtDetail.setInt(1, newOrderId);
                    pstmtDetail.setInt(2, detail.getServiceId());
                    pstmtDetail.setInt(3, detail.getQuantity());
                    pstmtDetail.setDouble(4, detail.getSubtotal());
                    pstmtDetail.addBatch();
                }
                pstmtDetail.executeBatch();
            }

            conn.commit(); // Commit transaction
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM Orders ORDER BY order_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                orders.add(new Order(
                        rs.getInt("order_id"),
                        rs.getInt("customer_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("order_date").toLocalDate(),
                        rs.getDouble("total_amount")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public List<Order> getOrdersByCustomer(int customerId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM Orders WHERE customer_id = ? ORDER BY order_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(new Order(
                            rs.getInt("order_id"),
                            rs.getInt("customer_id"),
                            rs.getInt("vehicle_id"),
                            rs.getDate("order_date").toLocalDate(),
                            rs.getDouble("total_amount")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public boolean deleteOrder(int orderId) {
        String sql = "DELETE FROM Orders WHERE order_id=?";
        // Order_Details are deleted automatically due to ON DELETE CASCADE
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<OrderDetail> getOrderDetailsByOrderId(int orderId) {
        List<OrderDetail> details = new ArrayList<>();
        String sql = "SELECT * FROM Order_Details WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    details.add(new OrderDetail(
                            rs.getInt("order_detail_id"),
                            rs.getInt("order_id"),
                            rs.getInt("service_id"),
                            rs.getInt("quantity"),
                            rs.getDouble("subtotal")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return details;
    }
    
    public boolean updateOrder(Order order, List<OrderDetail> newDetails) {
        String sqlUpdateOrder = "UPDATE Orders SET customer_id = ?, vehicle_id = ?, total_amount = ? WHERE order_id = ?";
        String sqlDeleteDetails = "DELETE FROM Order_Details WHERE order_id = ?";
        String sqlInsertDetail = "INSERT INTO Order_Details (order_detail_id, order_id, service_id, quantity, subtotal) VALUES (order_detail_seq.NEXTVAL, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Update the main order
            try (PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdateOrder)) {
                pstmtUpdate.setInt(1, order.getCustomerId());
                pstmtUpdate.setInt(2, order.getVehicleId());
                pstmtUpdate.setDouble(3, order.getTotalAmount());
                pstmtUpdate.setInt(4, order.getOrderId());
                pstmtUpdate.executeUpdate();
            }

            // 2. Delete existing order details
            try (PreparedStatement pstmtDelete = conn.prepareStatement(sqlDeleteDetails)) {
                pstmtDelete.setInt(1, order.getOrderId());
                pstmtDelete.executeUpdate();
            }

            // 3. Insert new order details
            try (PreparedStatement pstmtDetail = conn.prepareStatement(sqlInsertDetail)) {
                for (OrderDetail detail : newDetails) {
                    pstmtDetail.setInt(1, order.getOrderId());
                    pstmtDetail.setInt(2, detail.getServiceId());
                    pstmtDetail.setInt(3, detail.getQuantity());
                    pstmtDetail.setDouble(4, detail.getSubtotal());
                    pstmtDetail.addBatch();
                }
                pstmtDetail.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
