package vehicleservicecentre.service;

import vehicleservicecentre.dao.UserDAO;
import vehicleservicecentre.model.User;
import vehicleservicecentre.util.InputValidator;

public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public User login(String username, String password) {
        if (!InputValidator.isNonEmpty(username) || !InputValidator.isNonEmpty(password)) {
            return null;
        }
        return userDAO.authenticate(username.trim(), password);
    }
}
