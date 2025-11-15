/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author max
 */
// this is object creator
public class Person {

    // this is object values
    public String name, lastname;

    // this is object constructor
    public Person(String name, String lastname)
    {
        this.name = name;
        this.lastname = lastname;
    }

    public Person() {}

    // this is object method
    public void sayHello()
    {
        System.out.println("Hello World!\nI'm " + this.name + " " + this.lastname + ".");
    }
}
