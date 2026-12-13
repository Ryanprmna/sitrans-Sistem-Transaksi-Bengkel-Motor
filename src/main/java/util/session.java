package util;

import model.pemilik;
import model.pengguna;

public class session {
    private static pengguna penggunaAktif;

    private session() { }

    public static void setPengguna(pengguna p) { 
        penggunaAktif = p; 
    }
    
    public static pengguna getPengguna() { 
        return penggunaAktif; 
    }
    
    public static boolean isLogin() { 
        return penggunaAktif != null; 
    }

    public static boolean isPemilik() {
        return penggunaAktif instanceof pemilik;
    }

    public static boolean isKasir() {
        return penggunaAktif != null && !isPemilik();
    }

    public static Integer getIdPenggunaAktif() {
        if (penggunaAktif == null || penggunaAktif.getIdPengguna() == null) {
            return null;
        }
        try {
            return Integer.valueOf(penggunaAktif.getIdPengguna().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Mengembalikan null jika login sebagai Pemilik/Admin (akses semua data),
     * atau id_pengguna milik kasir yang sedang login.
     */
    public static Integer getFilterIdKasir() {
        if (isPemilik()) {
            return null;
        }
        return getIdPenggunaAktif();
    }
    
    public static void logout() { 
        penggunaAktif = null; 
    }
}
