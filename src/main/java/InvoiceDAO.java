import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class InvoiceDAO {

    public static boolean userOwnsInvoice(int userId, String invoiceId) {
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM invoices WHERE invoice_id = ? AND user_id = ?"
            );

            ps.setString(1, invoiceId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            return rs.next(); 

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

