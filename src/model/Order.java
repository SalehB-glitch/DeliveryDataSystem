package model;

import java.time.LocalDate; import java.time.format.DateTimeFormatter; import java.time.format.DateTimeParseException;
import restaurant.Restaurant;

public class Order implements HasCodeField {
    private final String code; private String customerCode; private Restaurant restaurant; private String restaurantCode,riderCode,orderedDate,deliveredDate,status; private double basicPrice,finalPrice; private static int count=0;
    private static final DateTimeFormatter F=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public Order(String customerCode,Restaurant restaurant,String riderCode,String orderedDate,double basicPrice){this(generateCode(),customerCode,restaurant,riderCode,orderedDate,"0",basicPrice,"pending");}
    public Order(String customerCode,Restaurant restaurant,String orderedDate,double basicPrice){this(customerCode,restaurant,null,orderedDate,basicPrice);}
    public Order(String code,String customerCode,Restaurant restaurant,String riderCode,String orderedDate,String deliveredDate,double basicPrice,String status){
        if(code==null||code.trim().isEmpty()||customerCode==null||customerCode.trim().isEmpty()||restaurant==null)throw new IllegalArgumentException("Invalid order data");
        validateDate(orderedDate); if(!"0".equals(deliveredDate))validateDate(deliveredDate); if(basicPrice<0)throw new IllegalArgumentException("Basic price cannot be negative");
        if(!isValidStatus(status))throw new IllegalArgumentException("Invalid status"); if(!"0".equals(deliveredDate)&&isBefore(deliveredDate,orderedDate))throw new IllegalArgumentException("Delivered date cannot be before ordered date");
        this.code=code;this.customerCode=customerCode;this.restaurant=restaurant;this.restaurantCode=restaurant.getCode();this.riderCode=(riderCode==null||"none".equalsIgnoreCase(riderCode))?null:riderCode;this.orderedDate=orderedDate;this.deliveredDate=deliveredDate;this.basicPrice=basicPrice;this.finalPrice=restaurant.calculateFinalPrice(basicPrice);this.status=status;syncCounter(code);
    }
    private static String generateCode(){return String.format("O%04d",++count);} private static void syncCounter(String c){try{if(c.startsWith("O"))count=Math.max(count,Integer.parseInt(c.substring(1)));}catch(Exception ignored){}}
    private static void validateDate(String d){try{LocalDate.parse(d,F);}catch(Exception e){throw new IllegalArgumentException("Date must be dd/MM/yyyy");}}
    private static boolean isBefore(String a,String b){return LocalDate.parse(a,F).isBefore(LocalDate.parse(b,F));}
    private static boolean isValidStatus(String s){return "pending".equals(s)||"sent".equals(s)||"on_the_way".equals(s)||"delivered".equals(s);}
    public String getCode(){return code;} public String getCustomerCode(){return customerCode;} public Restaurant getRestaurant(){return restaurant;} public String getRestaurantCode(){return restaurantCode;} public String getRiderCode(){return riderCode;} public String getOrderedDate(){return orderedDate;} public String getDeliverdDate(){return deliveredDate;} public String getDeliveredDate(){return deliveredDate;} public double getBasicPrice(){return basicPrice;} public double getFinalPrice(){return finalPrice;} public String getStatus(){return status;}
    public void setCustomerCode(String v){if(v==null||v.trim().isEmpty())throw new IllegalArgumentException("Customer code cannot be empty");customerCode=v.trim();}
    public void setRestaurant(Restaurant r){if(r==null)throw new IllegalArgumentException("Restaurant cannot be null");restaurant=r;restaurantCode=r.getCode();finalPrice=r.calculateFinalPrice(basicPrice);}
    public void setRiderCode(String v){riderCode=(v==null||v.trim().isEmpty())?null:v.trim();} public void setOrderedDate(String v){validateDate(v);if(deliveredDate!=null&&!"0".equals(deliveredDate)&&isBefore(deliveredDate,v))throw new IllegalArgumentException("Invalid date order");orderedDate=v;}
    public void setDeliveredDate(String v){if(v==null||"0".equals(v)){deliveredDate="0";return;}validateDate(v);if(isBefore(v,orderedDate))throw new IllegalArgumentException("Delivered date cannot be before ordered date");deliveredDate=v;}
    public void setBasicPrice(double v){if(v<0)throw new IllegalArgumentException("Basic price cannot be negative");basicPrice=v;finalPrice=restaurant.calculateFinalPrice(v);} public void setStatus(String v){if(!isValidStatus(v))throw new IllegalArgumentException("Invalid status");if("delivered".equals(status)&&!"delivered".equals(v))throw new IllegalArgumentException("Delivered order cannot move backwards");status=v;}
    public boolean isDeliveredStatus(){return "delivered".equals(status);} public boolean isActiveDeliveryStatus(){return "sent".equals(status)||"on_the_way".equals(status);}
    public String toString(){return "Order\n  Code: "+code+"\n  Customer: "+customerCode+"\n  Restaurant: "+restaurantCode+"\n  Status: "+status+"\n  Final price: "+String.format("%.2f",finalPrice);}
    public boolean equals(Object o){return o instanceof Order&&code.equals(((Order)o).code);} public int hashCode(){return code.hashCode();}
}
