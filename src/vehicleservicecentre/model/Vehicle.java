package vehicleservicecentre.model;

public class Vehicle {
    private int vehicleId;
    private int customerId;
    private String vehicleType;
    private String brand;
    private String model;
    private int year;

    public Vehicle() {
    }

    public Vehicle(int vehicleId, int customerId, String vehicleType, String brand, String model, int year) {
        this.vehicleId = vehicleId;
        this.customerId = customerId;
        this.vehicleType = vehicleType;
        this.brand = brand;
        this.model = model;
        this.year = year;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    @Override
    public String toString() {
        return brand + " " + model + " (" + year + ")";
    }
}
