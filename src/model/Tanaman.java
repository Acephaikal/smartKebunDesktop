package model;

public abstract class Tanaman implements RekomendasiTindakan {
    private String idTanaman;
    private String namaTanaman;
    private int umurHari;
    private double luasLahan; // dalam m2
    private KondisiLingkungan lingkungan;

    public Tanaman(String idTanaman, String namaTanaman, int umurHari, double luasLahan, KondisiLingkungan lingkungan) {
        setIdTanaman(idTanaman);
        setNamaTanaman(namaTanaman);
        setUmurHari(umurHari);
        setLuasLahan(luasLahan);
        setLingkungan(lingkungan);
    }

    // Method abstrak yang wajib di-override oleh subclass (Polymorphism)
    public abstract String getJenisTanaman();
    public abstract boolean isButuhTindakanSegera();

    public String getIdTanaman() {
        return idTanaman;
    }

    public final void setIdTanaman(String idTanaman) {
        if (idTanaman == null || idTanaman.trim().isEmpty()) {
            throw new IllegalArgumentException("ID tanaman tidak boleh kosong.");
        }
        this.idTanaman = idTanaman.trim();
    }

    public String getNamaTanaman() {
        return namaTanaman;
    }

    public final void setNamaTanaman(String namaTanaman) {
        if (namaTanaman == null || namaTanaman.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tanaman tidak boleh kosong.");
        }
        this.namaTanaman = namaTanaman.trim();
    }

    public int getUmurHari() {
        return umurHari;
    }

    public final void setUmurHari(int umurHari) {
        if (umurHari < 0) {
            throw new IllegalArgumentException("Umur tanaman tidak boleh negatif.");
        }
        this.umurHari = umurHari;
    }

    public double getLuasLahan() {
        return luasLahan;
    }

    public final void setLuasLahan(double luasLahan) {
        if (luasLahan <= 0) {
            throw new IllegalArgumentException("Luas lahan harus lebih dari 0 m².");
        }
        this.luasLahan = luasLahan;
    }

    public KondisiLingkungan getLingkungan() {
        return lingkungan;
    }

    public final void setLingkungan(KondisiLingkungan lingkungan) {
        if (lingkungan == null) {
            throw new IllegalArgumentException("Data kondisi lingkungan tidak boleh kosong.");
        }
        this.lingkungan = lingkungan;
    }
}