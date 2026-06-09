public class Auth {

    public static final String MANAGER = "manager";
    public static final String EMPLOYEE = "employee";

    public static String login(String username, String password) {
        if ("manager".equals(username) && "manager123".equals(password)) {
            return MANAGER;
        }

        if ("employee".equals(username) && "employee123".equals(password)) {
            return EMPLOYEE;
        }

        return null;
    }

    public static boolean isManager(String role) {
        return MANAGER.equals(role);
    }

    public static boolean isEmployee(String role) {
        return EMPLOYEE.equals(role);
    }

    public static boolean canScheduleResupply(String role) {
        return isManager(role);
    }

    public static String displayRole(String role) {
        if (isManager(role)) {
            return "Manager";
        }

        if (isEmployee(role)) {
            return "Employee";
        }

        return "Guest";
    }
}
