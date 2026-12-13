package model;

public class mekanik {
    private int idMekanik;
    private String namaMekanik;

    public mekanik() { }

    public mekanik(int idMekanik, String namaMekanik) {
        this.idMekanik = idMekanik;
        this.namaMekanik = namaMekanik;
    }

    public int getIdMekanik() {
        return idMekanik;
    }

    public void setIdMekanik(int idMekanik) {
        this.idMekanik = idMekanik;
    }

    public String getNamaMekanik() {
        return namaMekanik;
    }

    public void setNamaMekanik(String namaMekanik) {
        this.namaMekanik = namaMekanik;
    }
}
