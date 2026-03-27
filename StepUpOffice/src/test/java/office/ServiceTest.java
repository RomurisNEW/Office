package office;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ServiceTest {
    @BeforeEach
    void setup(){
        Service.DB_URL = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1";
        Service.createDB();
    }

    @Test
    @DisplayName("Добавление отдела")
    void testAddDepartment(){
        Service.addDepartment(new Department(10, "QA"));

        try (Connection con = DriverManager.getConnection(Service.DB_URL)) {
            PreparedStatement ps = con.prepareStatement(
                    "select count(*) from DEPARTMENT where ID = ?"
            );

            ps.setInt(1, 10);

            ResultSet rs = ps.executeQuery();
            rs.next();
            assertEquals(1,rs.getInt(1));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Добавление сотрудника")
    void testAddEmployee(){
        Service.addDepartment(new Department(10, "QA"));
        Service.addEmployee(new Employee(30, "Name", 10));

        try (Connection con = DriverManager.getConnection(Service.DB_URL)) {
            PreparedStatement ps = con.prepareStatement(
                    "select count(*) from EMPLOYEE where ID = ?"
            );

            ps.setInt(1, 30);

            ResultSet rs = ps.executeQuery();
            rs.next();
            assertEquals(1, rs.getInt(1));

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Удаление сотрудника")
    void testRemoveEmployee(){
        Service.addDepartment(new Department(10, "QA"));
        Service.addEmployee(new Employee(30, "Name", 10));
        Service.removeEmployee(new Employee(30, "Name", 10));

        try (Connection con = DriverManager.getConnection(Service.DB_URL)) {
            PreparedStatement ps = con.prepareStatement(
                    "select count(*) from EMPLOYEE where ID = 30"
            );

            ResultSet rs = ps.executeQuery();
            rs.next();
            assertEquals(0, rs.getInt(1));

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Удаление отдела")
    void testRemoveDepartment(){
        Service.addDepartment(new Department(10, "QA"));
        Service.removeDepartment(new Department(10, "QA"));

        try (Connection con = DriverManager.getConnection(Service.DB_URL)) {
            PreparedStatement ps = con.prepareStatement(
                    "select count(*) from DEPARTMENT where ID = 10"
            );

            ResultSet rs = ps.executeQuery();
            rs.next();
            assertEquals(0, rs.getInt(1));

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Удаление отдела и всех его сотрудников")
    void testRemoveDepartmentWithEmployees(){
        Service.addDepartment(new Department(10, "QA"));
        Service.addEmployee(new Employee(30, "Name1", 10));
        Service.addEmployee(new Employee(31, "Name2", 10));
        Service.removeDepartment(new Department(10, "QA"));

        try (Connection con = DriverManager.getConnection(Service.DB_URL)) {
            PreparedStatement ps = con.prepareStatement(
                    "select count(*) from EMPLOYEE where DEPARTMENTID = 10"
            );

            ResultSet rs = ps.executeQuery();
            rs.next();
            assertEquals(0, rs.getInt(1));

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
