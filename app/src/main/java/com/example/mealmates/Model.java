package com.example.mealmates;

public class Model {
    String Id, Name, Address, Mobile;

    public Model() {
    }

    public Model(String id, String name, String address, String mobile) {
        Id = id;
        Name = name;
        Address = address;
        Mobile = mobile;
    }

    public String getId() {
        return Id;
    }

    public String getName() {
        return Name;
    }

    public String getAddress() {
        return Address;
    }

    public String getMobile() {
        return Mobile;
    }
}
