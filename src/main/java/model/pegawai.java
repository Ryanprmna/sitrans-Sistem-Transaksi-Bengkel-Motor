package model;


public class pegawai extends pengguna {
    public pegawai() { }
    
    public pegawai(String id, String nama, String user, String sandi) {
        super(id, nama, user, sandi);
    }
    
    @Override
    public String getPeran() { return "Pegawai"; }
}
