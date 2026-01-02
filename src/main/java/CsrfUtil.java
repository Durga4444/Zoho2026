public class CsrfUtil {

    private static final int SECRET = 98765;

    public static String sign(String data) {
        int sum = 0;

        for (int i = 0; i < data.length(); i++) {
            sum += data.charAt(i);
        }
        sum = sum + SECRET;
        return String.valueOf(sum);
    }
}
