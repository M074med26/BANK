import java.sql.SQLException;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {

        try {

            DataBaseCentar.connection();
            System.out.println("Database connected.");
        } catch (SQLException e) {
            System.err.println("DB Warning: " + e.getMessage());

        }
//       DataBaseCentar.deleteAll();
//        DataBaseCentar.insertEmployee("25100101","M079med","26122006","Mohamed Maher Alnimr","m0.maher02006@gmail.com","Admin","Admin","Almine");

        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
