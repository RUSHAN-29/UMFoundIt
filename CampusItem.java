/**
 *
 * @author Zhang Zheng (25007525)
 */
//Abstract superclass for all lost and found items on campus
public abstract class CampusItem {
    //Status values
    public static final String STATUS_OPEN="OPEN";
    public static final String STATUS_CLAIMED="CLAIMED";
    public static final String SEPARATOR="|";

    //unique ID of the item
    protected String itemId;   
    //name of the item
    protected String itemName;   
    //details such as colour, brand, contents
    protected String description; 
    //type of the item
    protected String category;  
    //where the item was lost or found
    protected String location;  
    //date the item was lost or found
    protected String date;  
    //matric number of the person who reported it
    protected String reporterId; 
    //OPEN or CLAIMED
    protected String status;     
    //matric number of the person who claimed it
    protected String claimedBy;    

    public CampusItem(String itemId, String itemName, String description, String category,
            String location, String date, String reporterId) {        
        this.itemId=itemId;
        this.itemName=itemName;
        this.description=description;
        this.category=category;
        this.location=location;
        this.date=date;
        this.reporterId=reporterId;
        this.status=STATUS_OPEN;
        this.claimedBy="-";
    }

    //Abstract methods(overridden in LostItem and FoundItem)
    
    

    //Text shown to the user (console/GUI)
    public abstract String getDisplayInfo();
    //One line saved into items.txt
    public abstract String toFileString();
    //Urgency level:3=HIGH,2=MEDIUM,1=LOW
    public abstract int calculateUrgency();
    public abstract String getItemType();
    public String toFileFormat() { return toFileString(); }
    public String getDisplayDetails() { return getDisplayInfo(); }
    public int getUrgencyScore() { return calculateUrgency(); }

    //Claim this item
    public void claim(String userId) throws ItemClaimException {
        if (userId==null||userId.trim().isEmpty()){
            throw new ItemClaimException("User ID cannot be empty.");
        }
        if (status.equals(STATUS_CLAIMED)){
            throw new ItemClaimException("Item "+itemId+"has already been claimed.");
        }
        status=STATUS_CLAIMED;
        claimedBy=userId;
    }
    public boolean isClaimed(){
        return status.equals(STATUS_CLAIMED);
    }

    //Turn urgency number into text
    public String getUrgencyLabel(){
        int urgency=calculateUrgency();
        if (urgency==3) {
            return"HIGH";
        }
        else if(urgency==2){
            return"MEDIUM";
        }
        else{
            return"LOW";
        }
    }

    //Common part of the file line(used by subclasses)
    protected String commonFileString(){
        return itemId+SEPARATOR+itemName+SEPARATOR+description+SEPARATOR+category+SEPARATOR+location
                +SEPARATOR+date+SEPARATOR+reporterId+SEPARATOR+status+SEPARATOR+claimedBy;
    }

    //Common part of the display text(used by subclasses)
    protected String commonDisplayInfo(){
        return "Item ID     : "+itemId+"\n"
             + "Name        : "+itemName+"\n"
             + "Description : "+description+"\n"
             + "Category    : "+category+"\n"
             + "Location    : "+location+"\n"
             + "Date        : "+date+"\n"
             + "Reported by : "+reporterId+"\n"
             + "Status      : "+status+"\n"
             + "Urgency     : "+getUrgencyLabel()+"\n";
    }

    //Check if a category is a valuable one
    protected boolean isValuableCategory(){
        String c=category.toLowerCase();
        return c.equals("electronics")||c.equals("wallet")||c.equals("id card")
                ||c.equals("keys")||c.equals("laptop")||c.equals("phone");
    }

    @Override
    public String toString(){
        return getDisplayInfo();
    }
    //Getters and setters
    public String getItemId(){
        return itemId;
    }
    public String getItemName(){
        return itemName;
    }
    public void setItemName(String itemName){
        this.itemName=itemName;
    }
    public String getDescription(){
        return description;
    }
    public void setDescription(String description){
        this.description=description;
    }
    public String getCategory(){
        return category;
    }
    public void setCategory(String category){
        this.category=category;
    }
    public String getLocation(){
        return location;
    }
    public void setLocation(String location){
        this.location=location;
    }
    public String getDate(){
        return date;
    }
    public void setDate(String date){
        this.date = date;
    }
    public String getReporterId(){
        return reporterId;
    }
    public String getStatus(){
        return status;
    }
    //Used by FileHandler when loading from items.txt
    public void setStatus(String status){
        this.status=status;
    }
    public String getClaimedBy(){
        return claimedBy;
    }
    //Used by FileHandler when loading from items.txt
    public void setClaimedBy(String claimedBy){
        this.claimedBy=claimedBy;
    }
}
