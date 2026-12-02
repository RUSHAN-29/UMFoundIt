/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ItemClaimException;

/**
 *
 * @author along
 */
//Thrown when an item cannot be claimed
//because it is already claimed or the user ID is invalid
public class ItemClaimException extends Exception{

    public ItemClaimException(String message){
        super(message);
    }
}
