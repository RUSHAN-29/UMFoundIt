/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FoundItem;

/**
 *
 * @author along
 */
//An item that a user has found
public class FoundItem extends CampusItem{
    //where the item is kept now
    private String storedAt; 
    public FoundItem(String itemId,String itemName,String description,String category,
                     String location,String date,String reporterId,String storedAt){
        super(itemId,itemName,description,category,location,date,reporterId);
        this.storedAt=storedAt;
    }

    @Override
    public String getDisplayInfo(){
        return "===== FOUND ITEM =====\n"
             +commonDisplayInfo()
             +"Stored at   : "+storedAt+"\n";
    }
    @Override
    public String toFileString(){
        return "FOUND"+SEPARATOR+commonFileString()+SEPARATOR+storedAt;
    }
    //Valuable items are HIGH, food/drink or bottles are MEDIUM (should be returned soon)
    @Override
    public int calculateUrgency(){
        String c=category.toLowerCase();
        if (isValuableCategory()){
            return 3;
        } 
        else if(c.equals("food") || c.equals("bottle") || c.equals("clothing")){
            return 2;
        } 
        else{
            return 1;
        }
    }

    public String getStoredAt(){
        return storedAt;
    }

    public void setStoredAt(String storedAt){
        this.storedAt = storedAt;
    }
}
