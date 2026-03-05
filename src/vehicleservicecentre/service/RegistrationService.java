package vehicleservicecentre.service;

import vehicleservicecentre.dao.CustomerDAO;
import vehicleservicecentre.model.Customer;
import vehicleservicecentre.util.InputValidator;

public class RegistrationService {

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

    private final CustomerDAO customerDAO;

    public RegistrationService() {
        this.customerDAO = new CustomerDAO();
    }

    public Result registerCustomer(String name, String phone, String email, String address, String username, String password) {
        if (!InputValidator.isNonEmpty(name) || !InputValidator.isPhoneValid(phone)
                || !InputValidator.isUsernameValid(username) || !InputValidator.isPasswordValid(password)
                || !InputValidator.isEmailValid(email)) {
            return new Result(false, "Please enter valid input values.");
        }

        if (customerDAO.isUsernameTaken(username.trim())) {
            return new Result(false, "Username is already taken.");
        }

        Customer customer = new Customer(0, name.trim(), phone.trim(),
                email == null ? "" : email.trim(),
                address == null ? "" : address.trim());
        customer.setUsername(username.trim());
        customer.setPassword(password);
        customer.setUserType("CUSTOMER");

        boolean inserted = customerDAO.addCustomer(customer);
        if (!inserted) {
            return new Result(false, "Unable to complete registration.");
        }
        return new Result(true, "Registration successful.");
    }
}
