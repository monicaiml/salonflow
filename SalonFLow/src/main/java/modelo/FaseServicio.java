
package modelo;

public class FaseServicio {

    private int id_fase;
    private int id_servicio;
    private String nombre;
    private int orden;
    private int duracion_minutos;
    private boolean requiere_peluquero;

    public FaseServicio() {
    }

    public FaseServicio(int id_fase, int id_servicio, String nombre,
                        int orden, int duracion_minutos,
                        boolean requiere_peluquero) {
        this.id_fase = id_fase;
        this.id_servicio = id_servicio;
        this.nombre = nombre;
        this.orden = orden;
        this.duracion_minutos = duracion_minutos;
        this.requiere_peluquero = requiere_peluquero;
    }

    public int getId_fase() {
        return id_fase;
    }

    public void setId_fase(int id_fase) {
        this.id_fase = id_fase;
    }

    public int getId_servicio() {
        return id_servicio;
    }

    public void setId_servicio(int id_servicio) {
        this.id_servicio = id_servicio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getOrden() {
        return orden;
    }

    public void setOrden(int orden) {
        this.orden = orden;
    }

    public int getDuracion_minutos() {
        return duracion_minutos;
    }

    public void setDuracion_minutos(int duracion_minutos) {
        this.duracion_minutos = duracion_minutos;
    }

    public boolean isRequiere_peluquero() {
        return requiere_peluquero;
    }

    public void setRequiere_peluquero(boolean requiere_peluquero) {
        this.requiere_peluquero = requiere_peluquero;
    }
}
