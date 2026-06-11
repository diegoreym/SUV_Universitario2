package entidades;

public class PeriodoAcademico {
    private String codigo;
    private int anio;
    private int semestre;
    private boolean estado;

    public PeriodoAcademico() {
        this("NC", 0, 0);
        this.estado = false;
    }

    public PeriodoAcademico(String codigo, int anio, int semestre) {
        this.codigo = codigo;
        this.anio = anio;
        this.semestre = semestre;
        estado = true;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo() {
        this.codigo = String.valueOf(getAnio()) + "-" + String.valueOf(getSemestre());
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public int getSemestre() {
        return semestre;
    }

    public void setSemestre(int semestre) {
        this.semestre = semestre;
    }

    public boolean getEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public String toString() {
        return "\n\t\t------PERIODO ACADEMICO-----" +
                "\n\tCodigo: " + getCodigo() +
                "\n\tAnio: " + getAnio() +
                "\n\tSemestre: " + getSemestre() +
                "\n\tEstado: " + (getEstado() ? "Activo" : "Inactivo");
    }

}
