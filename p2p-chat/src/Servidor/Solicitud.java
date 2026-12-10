package Servidor;
//clase para manejar quién pide amistad a quién, almacenar y comparar peticiones pendientes.
import java.util.Objects;

public class Solicitud {
    private final String emisor;
    private final String receptor;

    public Solicitud(String emisor, String receptor) {
        this.emisor = emisor;
        this.receptor = receptor;
    }

    public String getEmisor() {
        return emisor;
    }

    public String getReceptor() {
        return receptor;
    }

    //comparar solicitudes
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Solicitud solicitud = (Solicitud) o;
        return Objects.equals(emisor, solicitud.emisor) && Objects.equals(receptor, solicitud.receptor);
    }
}
