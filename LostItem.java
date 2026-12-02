/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LostItem;

/**
 *
 * @author along
 */
//An item that a user has lost
public class LostItem extends CampusItem{
    //owner's phone number
    private String contactNumber; 
    //reward offered (RM), 0 if none
    private double reward;       

    public LostItem(String itemId,String itemName,String description,String category,String location, 
                    String date,String reporterId,String contactNumber,double reward){
        super(itemId,itemName,description,category,location,date,reporterId);
        this.contactNumber=contactNumber;
        this.reward=reward;
    }
    @Override
    public String getDisplayInfo(){
        return "===== LOST ITEM =====\n"
             +commonDisplayInfo()
             +"Contact     : "+contactNumber+"\n"
             +"Reward      : RM "+String.format("%.2f", reward)+"\n";
    }
    @Override
    public String toFileString(){
        return "LOST"+SEPARATOR+commonFileString()+SEPARATOR
                + contactNumber+SEPARATOR+reward;
    }

    //Valuable items or items with a big reward are more urgent
    @Override
    public int calculateUrgency() {
        if (isValuableCategory() || reward >= 50) {
            return 3;
        }
        else if (reward > 0){
            return 2;
        }
        else{
            return 1;
        }
    }

    public String getContactNumber(){
        return contactNumber;
    }
    public void setContactNumber(String contactNumber){
        this.contactNumber=contactNumber;
    }
    public double getReward(){
        return reward;
    }

    public void setReward(double reward){
        this.reward = reward;
    }
}
