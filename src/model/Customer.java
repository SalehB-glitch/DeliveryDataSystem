package model;

import utils.StringValidationUtils;

public class Customer implements HasCodeField, Comparable<Customer> {
    private final String code;
    private String firstName,lastName,email,phoneNumber,street,city,zipCode;
    private double balance;
    private static int count=0;

    public Customer(String firstName,String lastName,String email,String phoneNumber,double balance,String street,String city,String zipCode){
        this(generateCode(),firstName,lastName,email,phoneNumber,balance,street,city,zipCode);
    }
    public Customer(String code,String firstName,String lastName,String email,String phoneNumber,double balance,String street,String city,String zipCode){
        if(code==null||code.trim().isEmpty()) throw new IllegalArgumentException("Customer code cannot be empty");
        validateText(firstName,"First name"); validateText(lastName,"Last name");
        if(!StringValidationUtils.isValidEmail(email)) throw new IllegalArgumentException("Invalid email");
        if(!StringValidationUtils.isValidPhoneNumber(phoneNumber)) throw new IllegalArgumentException("Invalid phone");
        if(balance<0) throw new IllegalArgumentException("Balance cannot be negative");
        validateText(street,"Street"); validateText(city,"City"); validateText(zipCode,"Zip code");
        this.code=code; this.firstName=firstName.trim(); this.lastName=lastName.trim(); this.email=email.trim(); this.phoneNumber=phoneNumber.trim();
        this.balance=balance; this.street=street.trim(); this.city=city.trim(); this.zipCode=zipCode.trim(); syncCounter(code);
    }
    private static String generateCode(){return String.format("C%04d",++count);}    
    private static void syncCounter(String code){try{if(code.startsWith("C")) count=Math.max(count,Integer.parseInt(code.substring(1)));}catch(Exception ignored){}}
    private static void validateText(String v,String n){if(v==null||v.trim().isEmpty()) throw new IllegalArgumentException(n+" cannot be empty");}
    public String getCode(){return code;} public String getFirstName(){return firstName;} public String getLastName(){return lastName;} public String getEmail(){return email;} public String getPhoneNumber(){return phoneNumber;} public double getBalance(){return balance;} public String getStreet(){return street;} public String getCity(){return city;} public String getZipCode(){return zipCode;}
    public String getAddress(){return street+", "+city+", "+zipCode;}
    public void setFirstName(String v){validateText(v,"First name");firstName=v.trim();}
    public void setLastName(String v){validateText(v,"Last name");lastName=v.trim();}
    public void setEmail(String v){if(!StringValidationUtils.isValidEmail(v)) throw new IllegalArgumentException("Invalid email format");email=v.trim();}
    public void setPhoneNumber(String v){if(!StringValidationUtils.isValidPhoneNumber(v)) throw new IllegalArgumentException("Invalid phone number");phoneNumber=v.trim();}
    public void setBalance(double v){if(v<0) throw new IllegalArgumentException("Balance cannot be negative");balance=v;}
    public void setStreet(String v){validateText(v,"Street");street=v.trim();}
    public void setCity(String v){validateText(v,"City");city=v.trim();}
    public void setZipCode(String v){validateText(v,"Zip code");zipCode=v.trim();}
    @Override public int compareTo(Customer other){return Double.compare(other.balance,balance);}
    @Override public String toString(){return "Customer\n  Code: "+code+"\n  Name: "+firstName+" "+lastName+"\n  Email: "+email+"\n  Phone: "+phoneNumber+"\n  Balance: "+String.format("%.2f",balance)+"\n  Address: "+getAddress();}
    @Override public boolean equals(Object o){return o instanceof Customer && code.equals(((Customer)o).code);} @Override public int hashCode(){return code.hashCode();}
}
