package model;

public class pemilik extends pengguna {
    public pemilik() { }
    
    public pemilik(String id, String nama, String user, String sandi) {
        super(id, nama, user, sandi);
    }
    
    @Override
    public String getPeran() { return "Pemilik"; }
}
