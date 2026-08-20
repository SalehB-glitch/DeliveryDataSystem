package model;

import java.util.ArrayList;
import utils.StringValidationUtils;

public class Rider implements HasCodeField {
    private final String id; private String firstName,lastName,phoneNumber,vehicle; private boolean isAvailable=true; private final ArrayList<Order> assignedOrders=new ArrayList<>(); private static int count=0;
    public static final String[] VALID_VEHICLES={"car","motorcycle","bicycle"};
    public Rider(String firstName,String lastName,String phoneNumber,String vehicle){this(generateCode(),firstName,lastName,phoneNumber,vehicle,true);}
    public Rider(String id,String firstName,String lastName,String phoneNumber,String vehicle,boolean available){
        if(id==null||id.trim().isEmpty()) throw new IllegalArgumentException("Rider code cannot be empty");
        if(firstName==null||firstName.trim().isEmpty()||lastName==null||lastName.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be empty");
        if(!StringValidationUtils.isValidPhoneNumber(phoneNumber)) throw new IllegalArgumentException("Invalid phone number");
        if(!isValidVehicle(vehicle)) throw new IllegalArgumentException("Invalid vehicle");
        this.id=id;this.firstName=firstName.trim();this.lastName=lastName.trim();this.phoneNumber=phoneNumber.trim();this.vehicle=vehicle.toLowerCase();this.isAvailable=available;syncCounter(id);
    }
    private static String generateCode(){return String.format("Ri%04d",++count);} private static void syncCounter(String id){try{if(id.startsWith("Ri"))count=Math.max(count,Integer.parseInt(id.substring(2)));}catch(Exception ignored){}}
    public String getId(){return id;} public String getCode(){return id;} public String getFirstName(){return firstName;} public String getLastName(){return lastName;} public String getPhoneNumber(){return phoneNumber;} public String getVehicle(){return vehicle;} public boolean isAvailable(){return isAvailable;} public ArrayList<Order> getAssignedOrders(){return assignedOrders;}
    public void setFirstName(String v){if(v==null||v.trim().isEmpty())throw new IllegalArgumentException("First name cannot be empty");firstName=v.trim();} public void setLastName(String v){if(v==null||v.trim().isEmpty())throw new IllegalArgumentException("Last name cannot be empty");lastName=v.trim();} public void setPhoneNumber(String v){if(!StringValidationUtils.isValidPhoneNumber(v))throw new IllegalArgumentException("Invalid phone number");phoneNumber=v.trim();}
    public void setVehicle(String v){if(!isValidVehicle(v))throw new IllegalArgumentException("Invalid vehicle");vehicle=v.toLowerCase();} private static boolean isValidVehicle(String v){if(v==null)return false;for(String x:VALID_VEHICLES)if(x.equalsIgnoreCase(v.trim()))return true;return false;}
    public boolean addAssignedOrder(Order o){if(o==null||assignedOrders.contains(o))return false;assignedOrders.add(o);isAvailable=false;return true;} public void setAvailable(boolean v){isAvailable=v;}
    public String toString(){return "Rider\n  Code: "+id+"\n  Name: "+firstName+" "+lastName+"\n  Phone: "+phoneNumber+"\n  Vehicle: "+vehicle+"\n  Available: "+isAvailable+"\n  Assigned orders: "+assignedOrders.size();}
    public boolean equals(Object o){return o instanceof Rider&&id.equals(((Rider)o).id);} public int hashCode(){return id.hashCode();}
}
