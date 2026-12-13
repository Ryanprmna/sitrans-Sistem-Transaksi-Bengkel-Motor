package controller;

import dao.penggunaDAO;
import java.sql.SQLException;
import model.pengguna;
import util.hashUtil;
import util.session;

public class authController {
    public static final int MAX_GAGAL = 3;   // KNF-02

    private final penggunaDAO dao = new penggunaDAO();
    private int percobaanGagal = 0;

    public pengguna login(String username, String password) throws SQLException {
        pengguna p = dao.cariByUsername(username);

        if (p == null || !p.getKataSandi().equals(hashUtil.sha256(password))) {
            percobaanGagal++;
            return null;
        }
        percobaanGagal = 0;
        session.setPengguna(p);
        return p;
    }
    
    public boolean sudahMelebihiBatas() { 
        return percobaanGagal >= MAX_GAGAL; 
    }
    
    public int getPercobaanGagal() { 
        return percobaanGagal; 
    }
    
    public int getSisaPercobaan(){ 
        return MAX_GAGAL - percobaanGagal; 
    }

    public void logout() { 
        session.logout(); 
    }
}
