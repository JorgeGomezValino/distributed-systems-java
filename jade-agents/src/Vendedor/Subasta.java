package Vendedor;

// la clase representa una subasta de un libro en particular
public class Subasta {

    private String nombreLibro;
    private Float precioBase;
    private Integer incrementoPrecio;
    private String ganadorSubasta;
    private Integer numeroRonda;
    private Integer idSubasta;

    public Subasta(String nombreLibro, float precioBase, int incrementoPrecio, int numeroRonda, int idSubasta) {
        this.nombreLibro = nombreLibro;
        this.incrementoPrecio = incrementoPrecio;
        this.precioBase = precioBase;
        this.numeroRonda = numeroRonda;
        this.ganadorSubasta = "*";  // como el ganador inicial es indefinido, usamos "*"
        this.idSubasta = idSubasta;
    }

    public String getNombreLibro() {
        return nombreLibro;
    }

    public Integer getIdSubasta() {
        return idSubasta;
    }

    public Float getPrecioBase() {
        return precioBase;
    }

    public Integer getIncrementoPrecio() {
        return incrementoPrecio;
    }

    public String getGanadorSubasta() {
        return ganadorSubasta;
    }

    public Integer getNumeroRonda() {
        return numeroRonda;
    }

    public void setNombreLibro(String nombreLibro) {
        this.nombreLibro = nombreLibro;
    }

    public void setPrecioBase(Float precioBase) {
        this.precioBase = precioBase;
    }

    public void setIncrementoPrecio(Integer incrementoPrecio) {
        this.incrementoPrecio = incrementoPrecio;
    }

    public void setGanadorSubasta(String ganadorSubasta) {
        this.ganadorSubasta = ganadorSubasta;
    }

    public void setNumeroRonda(Integer numeroRonda) {
        this.numeroRonda = numeroRonda;
    }
}
