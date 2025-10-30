package view;

import controller.EmployeeController;
import model.Employee;

import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutionException;

public class ConsoleView {
    private final EmployeeController controller = new EmployeeController();
    private final Scanner sc = new Scanner(System.in);

    public void start() {
        boolean running = true;
        while (running) {
            showMenu();
            int choice = Integer.parseInt(sc.nextLine().trim());
            try {
                switch (choice) {
                    case 1 -> createEmployee();
                    case 2 -> listEmployees();
                    case 3 -> viewEmployee();
                    case 4 -> updateEmployee();
                    case 5 -> deleteEmployee();
                    case 0 -> {
                        running = false;
                        controller.shutdown();
                    }
                    default -> System.out.println("Invalid choice");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void showMenu() {
        System.out.println("\nEmployee Management System");
        System.out.println("1. Add Employee");
        System.out.println("2. List All Employees");
        System.out.println("3. View Employee by ID");
        System.out.println("4. Update Employee");
        System.out.println("5. Delete Employee");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }
    private void createEmployee() throws ExecutionException, InterruptedException {
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Department: ");
        String dept = sc.nextLine().trim();
        System.out.print("Salary: ");
        double sal = Double.parseDouble(sc.nextLine().trim());
        Employee emp = new Employee(name, dept, sal);
        long id = controller.addEmployeeAsync(emp).get();
        System.out.println("Added with ID: " + id);
    }


    private void listEmployees() throws ExecutionException, InterruptedException {
        List<Employee> list = controller.getAllEmployeesAsync().get();
        System.out.println("-- Employees --");
        list.forEach(System.out::println);
    }


    private void viewEmployee() throws ExecutionException, InterruptedException {
        System.out.print("Enter ID: ");
        long id = Long.parseLong(sc.nextLine().trim());
        Employee emp = controller.getEmployeeAsync(id).get();
        System.out.println(emp == null ? "Not found" : emp);
    }

    private void updateEmployee() throws ExecutionException, InterruptedException {
        System.out.print("Enter ID to update: ");
        long id = Long.parseLong(sc.nextLine().trim());
        Employee emp = controller.getEmployeeAsync(id).get();
        if (emp == null) {
            System.out.println("Employee not found");
            return;
        }
        System.out.print("New name (" + emp.getName() + "): ");
        String name = sc.nextLine().trim();
        if (!name.isEmpty()) emp.setName(name);
        System.out.print("New department (" + emp.getDepartment() + "): ");
        String dept = sc.nextLine().trim();
        if (!dept.isEmpty()) emp.setDepartment(dept);
        System.out.print("New salary (" + emp.getSalary() + "): ");
        String salaryStr = sc.nextLine().trim();
        if (!salaryStr.isEmpty()) emp.setSalary(Double.parseDouble(salaryStr));
        boolean ok = controller.updateEmployeeAsync(emp).get();
        System.out.println(ok ? "Updated" : "Update failed");
    }
    private void deleteEmployee() throws ExecutionException, InterruptedException {
        System.out.print("Enter ID to delete: ");
        long id = Long.parseLong(sc.nextLine().trim());
        boolean ok = controller.deleteEmployeeAsync(id).get();
        System.out.println(ok ? "Deleted" : "Delete failed");
    }

}
