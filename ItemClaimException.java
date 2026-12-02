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
