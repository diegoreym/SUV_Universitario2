/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entidades;

/**
 *
 *
 */
public class Estudiante extends Persona {
    private String codigo;
    private boolean estado;

    public Estudiante() {
        super();
        codigo = "NC";
        estado = false;
    }

    public Estudiante(String dni, String nombre, String apellido, String direccion, String codigo) {
        super(dni, nombre, apellido, direccion);
        this.codigo = codigo;
        this.estado = true;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public boolean getEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return 
                (super.toString() +
                "\t\tCodigo : " + getCodigo() + "\n" +
                "\t\tEestado : " + (getEstado()?"Activo":"Inactivo") + "\n") ;
    }

}
