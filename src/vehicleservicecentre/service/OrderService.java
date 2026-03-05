package vehicleservicecentre.service;

import java.util.List;
import vehicleservicecentre.dao.OrderDAO;
import vehicleservicecentre.dao.VehicleDAO;
import vehicleservicecentre.model.Order;
import vehicleservicecentre.model.OrderDetail;

public class OrderService {

    public static class Result {
        private final boolean success;
        private final String message;

        public Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }

    private final OrderDAO orderDAO;
    private final VehicleDAO vehicleDAO;

    public OrderService() {
        this.orderDAO = new OrderDAO();
        this.vehicleDAO = new VehicleDAO();
    }

    public Result createOrder(Order order, List<OrderDetail> details) {
        if (order == null) {
            return new Result(false, "Invalid order request.");
        }
        if (details == null || details.isEmpty()) {
            return new Result(false, "At least one service is required.");
        }
        if (!vehicleDAO.vehicleBelongsToCustomer(order.getVehicleId(), order.getCustomerId())) {
            return new Result(false, "Selected vehicle does not belong to selected customer.");
        }

        double computedTotal = 0.0;
        for (OrderDetail detail : details) {
            if (detail.getQuantity() <= 0 || detail.getSubtotal() < 0) {
                return new Result(false, "Order detail contains invalid quantity or subtotal.");
            }
            computedTotal += detail.getSubtotal();
        }
        order.setTotalAmount(computedTotal);

        boolean ok = orderDAO.createOrder(order, details);
        return ok ? new Result(true, "Order placed successfully.")
                : new Result(false, "Failed to place order.");
    }
}
