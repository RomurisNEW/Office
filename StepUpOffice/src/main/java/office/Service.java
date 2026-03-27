package office;

import java.sql.*;

public class Service {

    public static String DB_URL = "jdbc:h2:.\\Office";

    public static void createDB() {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            Statement stm = con.createStatement();
            stm.executeUpdate("DROP TABLE DEPARTMENT IF EXISTS");
            stm.executeUpdate("CREATE TABLE DEPARTMENT(ID INT PRIMARY KEY, NAME VARCHAR(255))");
            stm.executeUpdate("INSERT INTO DEPARTMENT VALUES(1,'Accounting')");
            stm.executeUpdate("INSERT INTO DEPARTMENT VALUES(2,'IT')");
            stm.executeUpdate("INSERT INTO DEPARTMENT VALUES(3,'HR')");

            stm.executeUpdate("DROP TABLE EMPLOYEE IF EXISTS");
            stm.executeUpdate("CREATE TABLE EMPLOYEE(" +
                    "ID INT PRIMARY KEY, " +
                    "NAME VARCHAR(255), " +
                    "DEPARTMENTID INT," +
                    "FOREIGN KEY (DEPARTMENTID) REFERENCES DEPARTMENT(ID) on delete cascade)");
            stm.executeUpdate("INSERT INTO EMPLOYEE VALUES(1,'Pete',1)");
            stm.executeUpdate("INSERT INTO EMPLOYEE VALUES(2,'Ann',1)");

            stm.executeUpdate("INSERT INTO EMPLOYEE VALUES(3,'Liz',2)");
            stm.executeUpdate("INSERT INTO EMPLOYEE VALUES(4,'Tom',2)");

            stm.executeUpdate("INSERT INTO EMPLOYEE VALUES(5,'Todd',3)");

        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public static void addDepartment(Department d) {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            PreparedStatement stm = con.prepareStatement("INSERT INTO DEPARTMENT VALUES(?,?)");
            stm.setInt(1, d.departmentID);
            stm.setString(2, d.getName());
            stm.executeUpdate();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public static void removeDepartment(Department d) {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            PreparedStatement stm = con.prepareStatement("DELETE FROM DEPARTMENT WHERE ID=?");
            stm.setInt(1, d.departmentID);
            stm.executeUpdate();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public static void addEmployee(Employee empl) {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            PreparedStatement stm = con.prepareStatement("INSERT INTO EMPLOYEE VALUES(?,?,?)");
            stm.setInt(1, empl.getEmployeeId());
            stm.setString(2, empl.getName());
            stm.setInt(3, empl.getDepartmentId());
            stm.executeUpdate();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public static void removeEmployee(Employee empl) {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            PreparedStatement stm = con.prepareStatement("DELETE FROM EMPLOYEE WHERE ID=?");
            stm.setInt(1, empl.getEmployeeId());
            stm.executeUpdate();
        } catch (Exception e) {
            System.out.println(e);
        }
    }


    public static void moveAnnToHr() {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            PreparedStatement pst = con.prepareStatement(
                    "select ID from EMPLOYEE where NAME like ?"
            );
            pst.setString(1, "Ann%");
            ResultSet rs = pst.executeQuery();

            int count = 0;
            int id = -1;

            while (rs.next()) {
                id = rs.getInt("ID");
                count++;
            }

            if (count == 1) {
                PreparedStatement update = con.prepareStatement(
                        "update EMPLOYEE set DEPARTMENTID = (select ID from DEPARTMENT where NAME = ?) where ID = ?"
                );
                update.setString(1, "HR");
                update.setInt(2, id);
                update.executeUpdate();

                System.out.println("Сотрудник с началом имени Ann переведен в отдел HR");
            } else if (count == 0) {
                System.out.println("Сотрудников с началом имени Ann не обнаружено");
            } else System.out.println("Сотрудников с началом имени Ann больше 1, их: " + count);


        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public static void fixNameToUpper() {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            Statement stm = con.createStatement(
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_UPDATABLE
            );

            ResultSet rs = stm.executeQuery("select ID, NAME from EMPLOYEE");
            int countFixedName = 0;

            while (rs.next()) {
                String name = rs.getString("NAME");
                if (Character.isLowerCase(name.charAt(0))) {
                    name = Character.toUpperCase(name.charAt(0)) + name.substring(1);

                    rs.updateString("NAME", name);
                    rs.updateRow();

                    countFixedName++;
                }
            }
            System.out.println("Исправлено имен: " + countFixedName);

        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public static void countEmployeeWithIT() {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            PreparedStatement pst = con.prepareStatement(
                    "select count(*) from EMPLOYEE where DEPARTMENTID = (select ID from DEPARTMENT where NAME = ?)"
            );

            pst.setString(1, "IT");
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int countIt = rs.getInt(1);
                System.out.println("Сотрудников в отделе IT: " + countIt);
            }

        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public static void testDeleteDepartment(int depId){
        try (Connection con = DriverManager.getConnection(DB_URL)){
            PreparedStatement ps = con.prepareStatement(
                    "select count(*) from EMPLOYEE where DEPARTMENTID = ?"
            );

            ps.setInt(1, depId);

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                int count = rs.getInt(1);

                if(count == 0){
                    System.out.println("Требование выполняется. Сотрудники удалены.");
                    System.out.println("");
                } else {
                    System.out.println("Требование не выполняется. Найдено сотрудников: " + count);
                    System.out.println("");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
