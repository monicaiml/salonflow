
package dto;

import modelo.Cita;
import java.util.List;

public class CitaRequest {

    private Cita cita;
    private List<Integer> servicios;

    public CitaRequest() {

    }

    public Cita getCita() {
        return cita;
    }

    public void setCita(Cita cita) {
        this.cita = cita;
    }

    public List<Integer> getServicios() {
        return servicios;
    }

    public void setServicios(List<Integer> servicios) {
        this.servicios = servicios;
    }
}
