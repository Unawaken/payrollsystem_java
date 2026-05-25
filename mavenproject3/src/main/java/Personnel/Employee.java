package Personnel;

public class Employee {
    private String id;
    private String name;
    private String status;
    private double basicSalary;

    public Employee(String id, String name, String type, double basicSalary) {
        this.id = id;
        this.name = name;
        this.status = type;
        this.basicSalary = basicSalary;
    }
    
    public String getStatus() {
        return this.status; // Returns "Regular", "Probationary", etc.
    }
    
    public String getEmployeeId() {
        return this.id;
    }
    public String getEmployeeID() {
        return this.id;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return status; }
    public void setType(String type) { this.status = type; }

    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", id, name, status);
    }
}
