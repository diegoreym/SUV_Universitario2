/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entidades;

/**
 *
 * 
 */
public class Asignatura {
    private String codigo;
    private String nombre;
    private int ciclo;
    private int vacantes;
    private int creditos;
    private boolean estado;
    

    public Asignatura() {
        this("0000000000","NC",0,0,0);
        estado = false;
    }

    public Asignatura(String codigo, String nombre, int ciclo, int vacantes, int creditos) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.ciclo = ciclo;
        this.vacantes = vacantes;
        this.creditos = creditos;
        this.estado = true;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getCiclo() {
        return ciclo;
    }

    public void setCiclo(int ciclo) {
        this.ciclo = ciclo;
    }

    public int getVacantes() {
        return vacantes;
    }

    public void setVacantes(int creditos) {
        this.vacantes = creditos;
    }

    public boolean getEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }
    
    public int getCreditos(){
        return creditos;
    }
    
    public void setCreditos(int creditos){
        this.creditos = creditos;
    }

    @Override
    public String toString() {
        return "\t\tCodigo : " + getCodigo() + "\n" + 
               "\t\tNombre : " + getNombre() + "\n" +
               "\t\tCiclo : " + getCiclo() + "\n" + 
               "\t\tVacantes : " + getVacantes() + "\n" +
               "\t\tCreditos: " + getCreditos() + "\n" +
               "\t\tEstado : " + (getEstado()?"Activo":"Inactivo") + "\n";
    }
}