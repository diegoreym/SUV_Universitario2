/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entidades;

/**
 *
 * @author Diego Reymundo
 */
public class DetalleMatricula {
    private String codigoMatricula; //6 digitos
    private String codigoCurso; //4 digitos (String)
    private int numMatricula;
    private boolean estado;

    public DetalleMatricula() {
        this("NN","NC",0);
        this.estado = false;
    }

    public DetalleMatricula(String codigoMatricula, String codigoCurso, int numMatricula) {
        this.codigoMatricula = codigoMatricula;
        this.codigoCurso = codigoCurso;
        this.numMatricula = numMatricula;
        this.estado = true;
    }

    public String getCodigoMatricula() {
        return codigoMatricula;
    }

    public void setCodigoMatricula(String codigoMatricula) {
        this.codigoMatricula = codigoMatricula;
    }

    public String getCodigoCurso() {
        return codigoCurso;
    }

    public void setCodigoCurso(String codigoCurso) {
        this.codigoCurso = codigoCurso;
    }

    public int getNumMatricula() {
        return numMatricula;
    }

    public void setNumMatricula(int numMatricula) {
        this.numMatricula = numMatricula;
    }

    public boolean getEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Codigo de matricula : " + getCodigoMatricula() + "\n" +
               "Codigo de curso :" + getCodigoCurso() + "\n" +
               "Numero de matricula : " + getNumMatricula() + "\n" +
               "Estado : " + (getEstado()?"Activo?":"Inactivo");
    }
    
}
    
    

