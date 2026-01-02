package model;

public class encodeHTML {
    public static String encodeHTML(String inp) {
        if(inp == null) return null;
        return inp.replace("<", "&lt;")
                  .replace(">", "&gt;");
       
    }
}
