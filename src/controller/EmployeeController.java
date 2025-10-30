package controller;

import dao.EmployeeDAO;
import model.Employee;


import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.*;

public class EmployeeController {
    private final EmployeeDAO dao = new EmployeeDAO();
    private final ExecutorService executor = Executors.newFixedThreadPool(4); // multiple threads to run different database operations (CRUD)

    // handles running, scheduling, and reusing threads - executors
    public Future<Long> addEmployeeAsync(Employee emp) {
        return executor.submit(() -> dao.addEmployee(emp)); //defines the task that will be executed by the thread
    }


    public Future<Employee> getEmployeeAsync(long id) {
        return executor.submit(() -> dao.getEmployee(id));
    }


    public Future<List<Employee>> getAllEmployeesAsync() {
        return executor.submit(() -> dao.getAllEmployees());
    }


    public Future<Boolean> updateEmployeeAsync(Employee emp) {
        return executor.submit(() -> dao.updateEmployee(emp));
    }


    public Future<Boolean> deleteEmployeeAsync(long id) {
        return executor.submit(() -> dao.deleteEmployee(id));
    }


    public void shutdown() { // shutdowns all threads when the user exits the program
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
