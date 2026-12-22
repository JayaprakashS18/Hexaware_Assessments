package com.telehealth.entity;
public class Speciality {
    private int specialityId; private String specialityName; private String description;
    public Speciality() {}
    public Speciality(int specialityId,String specialityName,String description){this.specialityId=specialityId;this.specialityName=specialityName;this.description=description;}
    public int getSpecialityId(){return specialityId;} public void setSpecialityId(int specialityId){this.specialityId=specialityId;}
    public String getSpecialityName(){return specialityName;} public void setSpecialityName(String specialityName){this.specialityName=specialityName;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    @Override public String toString(){return specialityId+" | "+specialityName;}
}
