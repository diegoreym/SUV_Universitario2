/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entidades;

/**
 *
 * @author Diego Reymundo
 */
public abstract class Persona {
    private String dni;
    private String nombre;
    private String apellido;
    private String direccion;

    public Persona() {
        this("00000000","NN","NA","ND");
    }

    public Persona(String dni, String nombre, String apellido, String direccion) {
        this.dni = dni;
        this.nombre = nombre;
        this.apellido = apellido;
        this.direccion = direccion;
    }
    
    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    @Override
    public String toString() {
        return ("\t\tDni :" + getDni() + "\n" + 
                "\t\tNombres : " + getNombre() + "\n" + 
                "\t\tApellidos : " + getApellido() +"\n" + 
                "\t\tDireccion:" + getDireccion() + "\n") ;
    }

}
