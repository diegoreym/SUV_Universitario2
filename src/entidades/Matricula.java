/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entidades;
import java.util.GregorianCalendar;

/**
 *
 * @author Diego Reymundo
 */
public class Matricula {
    private String codigoMatricula;
    private GregorianCalendar fecha;
    private String codigoEstudiante;
    private String codigoPeriodoAcad;
    private String tipoMatricula;
    private boolean estado;

    public Matricula() {
        this("000000",new GregorianCalendar(),"0000000000","NN","NN"); //Inicialización de una variable de tipo gregorian calendar
        estado = false;
    }
    
    public Matricula(String codigo, GregorianCalendar fecha, String codigoEstudiante, String codidoPeriodoAcad, String tipoMatricula) {
        this.codigoMatricula = codigo;
        this.fecha = fecha;
        this.codigoEstudiante = codigoEstudiante;
        this.codigoPeriodoAcad = codidoPeriodoAcad;
        this.tipoMatricula = tipoMatricula;
        this.estado = true;
    }

    public String getCodigoMatricula() {
        return codigoMatricula;
    }

    public void setCodigo(String codigoMatricula) {
        this.codigoMatricula = codigoMatricula;
    }

    public GregorianCalendar getFecha() {
        return fecha;
    }

    public void setFecha(GregorianCalendar fecha) {
        this.fecha = fecha;
    }

    public String getCodigoEstudiante() {
        return codigoEstudiante;
    }

    public void setCodigoEstudiante(String codigoEstudiante) {
        this.codigoEstudiante = codigoEstudiante;
    }

    public String getCodigoPeriodoAcad() {
        return codigoPeriodoAcad;
    }

    public void setCodidoPeriodoAcad(String codigoPeriodoAcad) {
        this.codigoPeriodoAcad = codigoPeriodoAcad;
    }

    public boolean getEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public String getTipoMatricula() {
        return tipoMatricula;
    }

    public void setTipoMatricula(String tipoMatricula) {
        this.tipoMatricula = tipoMatricula;
    }
    
    @Override
    public String toString() {
        return "\t\tCodigo de matricula : " + getCodigoMatricula() + "\n" +
               "\t\tFecha de matricula : " + getFecha() + "\n" + 
               "\t\tCodigo de estudiante : " + getCodigoEstudiante() + "\n" + 
               "\t\tCodido de Periodo Academico : " + getCodigoPeriodoAcad() + 
               "\t\tEstado : " + (getEstado()?"Activo":"Inactivo") +
               "\t\tTipo de Matricula: " + getTipoMatricula();
    }

}
