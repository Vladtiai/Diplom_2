package ru.praktikum;

public class Users {
    private String email;
    private String password;
    private String name;

    public Users(String email,
                 String password,
                 String name){
        this.email = email;
        this.password = password;
        this.name = name;
    }

    public Users(){
    }

    //login
    public void setEmail(String email){
        this.email = email;
    }

    public String getEmail(){
        return email;
    }

    //password
    public void setPassword(String password){
        this.password = password;
    }

    public String getPassword(){
        return password;
    }

    //name
    public void setName(String name){
        this.name = name;
    }

    public String getName(){
        return name;
    }
}
