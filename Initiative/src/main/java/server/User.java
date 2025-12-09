package server;

import at.favre.lib.crypto.bcrypt.BCrypt;
import database.*;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.apache.commons.codec.binary.Hex;

public class User {

    public static final String CREDENTIAL_ADMIN = "Admin";
    private static final Logger log = Logger.getLogger(User.class.getName());
    private static final String ADMIN_PASSWORD = "ece356";
    private static final String ADMIN_ID = "admin";
    private static User superuser = null;
    public final String userid;
    public final String password;
//    private Creator creator;
//    private Updater updater;
//    private Reader reader;
    private Messenger messenger;


    private User(String userid, String password) {
        this.userid = userid;
        this.password = password;
        this.messenger = Messenger.getInstance();

    }

    public static void newUser(String usr, String pass){
        try {
            String hashedPassword = BCrypt.withDefaults().hashToString(12, pass.toCharArray());
            PreparedStatement stmt = Messenger.getInstance().prepare("INSERT INTO Voter (Id, Password) VALUES (?, ?);");
            stmt.setString(1, usr);
            stmt.setString(2, hashedPassword);
            Messenger.getInstance().update(stmt);
            Messenger.getInstance().commit();

        } catch (SQLException ex) {
            Logger.getLogger(User.class.getName()).log(Level.SEVERE, null, ex);
        }
    }


    public String getLogin() {
        return userid;
    }

    public int getId() {
        return Integer.parseInt(userid);
    }

    public String getPassword() {
        return password;
    }


/*    public Creator getCreator() {
        if (creator == null) {
            creator = new Creator(this);
        }
        return creator;
    }

    public Updater getUpdater() {
        if (updater == null) {
            updater = new Updater(this);
        }
        return updater;
    }

    public Reader getReader() {
        if (reader == null) {
            reader = new Reader(this);
        }
        return reader;
    }
*/
    public static User login(String userid, String password) {

        Messenger msgr = Messenger.getInstance();
        try {
            PreparedStatement stmt;
            stmt = msgr.prepare("SELECT Password FROM Voter WHERE ID=?");

            stmt.setString(1, userid);
            ResultSet rs = msgr.query(stmt);
            if (!rs.next()) {
                log.log(Level.WARNING,
                        "Login failed for user {0}: unknown voter",
                        new Object[]{userid});
            } else {
                BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), rs.getString(1));
                if (result.verified) {
                    log.log(Level.INFO, "Login successful for user {0}",
                            new Object[]{userid});
                    return new User(userid, password);
                }
            }
            log.log(Level.WARNING,
                    "Login failed for user {0} : password did not match",
                    new Object[]{userid});
        } catch (SQLException ex) {
            log.log(Level.SEVERE, "Password unchecked due to database error", ex);
        }
        return null;
    }

    public String sign(Initiative init) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret_key = new SecretKeySpec(init.salt.getBytes(), "HmacSHA256");
        sha256_HMAC.init(secret_key);
        return Hex.encodeHexString(sha256_HMAC.doFinal(userid.getBytes()));
    }
}
