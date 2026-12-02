// Author: Zhang Zhiyun (25007560)

public class ItemManager {
    private CampusItem[] items = new CampusItem[200];
    private int itemCount = 0;
    private User[] users = new User[100];
    private int userCount = 0;

    public void addUser(User user) throws InvalidInputException {
        if (user == null) {
            throw new InvalidInputException("User cannot be null.");
        }
        if (userCount >= 100) {
            throw new InvalidInputException("User list is full!");
        }
        users[userCount] = user;
        userCount++;
    }

    public User findUserByMatric(String matricNo) {
        if (matricNo == null) {
            return null;
        }
        for (int i = 0; i < userCount; i++) {
            if (users[i] != null && users[i].getMatricNo().equalsIgnoreCase(matricNo.trim())) {
                return users[i];
            }
        }
        return null;
    }

    public void addItem(CampusItem item) throws InvalidInputException {
        if (item == null) {
            throw new InvalidInputException("Item cannot be null.");
        }
        if (itemCount >= 200) {
            throw new InvalidInputException("Item list is full!");
        }
        items[itemCount] = item;
        itemCount++;
    }

    public CampusItem findItemById(String itemId) {
        if (itemId == null) {
            return null;
        }
        for (int i = 0; i < itemCount; i++) {
            if (items[i] != null && items[i].getItemId().equalsIgnoreCase(itemId.trim())) {
                return items[i];
            }
        }
        return null;
    }

    public void claimItem(String itemId) throws ItemClaimException {
        CampusItem target = findItemById(itemId);
        if (target == null) {
            throw new ItemClaimException("Item ID not found.");
        }
        if ("CLAIMED".equalsIgnoreCase(target.getStatus())) {
            throw new ItemClaimException("This item is already claimed!");
        }
        target.setStatus("CLAIMED");
    }

    public boolean deleteItemById(String itemId) {
        if (itemId == null) {
            return false;
        }
        int targetIndex = -1;
        for (int i = 0; i < itemCount; i++) {
            if (items[i] != null && items[i].getItemId().equalsIgnoreCase(itemId.trim())) {
                targetIndex = i;
                break;
            }
        }

        if (targetIndex == -1) {
            return false;
        }

        for (int i = targetIndex; i < itemCount - 1; i++) {
            items[i] = items[i + 1];
        }
        items[itemCount - 1] = null;
        itemCount--;
        return true;
    }

    public void sortByUrgency() {
        for (int i = 0; i < itemCount - 1; i++) {
            for (int j = 0; j < itemCount - 1 - i; j++) {
                if (items[j].getUrgencyScore() < items[j + 1].getUrgencyScore()) {
                    CampusItem temp = items[j];
                    items[j] = items[j + 1];
                    items[j + 1] = temp;
                }
            }
        }
    }

    public String generateNextItemId() {
        return String.format("ITM%03d", itemCount + 1);
    }

    public CampusItem[] getItems() {
        return items;
    }

    public int getItemCount() {
        return itemCount;
    }

    public User[] getUsers() {
        return users;
    }

    public int getUserCount() {
        return userCount;
    }
}