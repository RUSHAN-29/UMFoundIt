// Author: Dhanesh Varmman Peragas (26005500)
import java.io.IOException;
import java.util.Scanner;

public class MainApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ItemManager manager = new ItemManager();
        AIHelper ai = new AIHelper();

        // 1. Load saved users and items from .txt files on startup
        try {
            FileHandler.loadUsers(manager);
            FileHandler.loadItems(manager);
            System.out.println("Data loaded successfully from users.txt and items.txt.");
        } catch (Exception e) {
            System.out.println("Startup load warning: " + e.getMessage());
        }

        // 2. Choose between Swing GUI or Console Menu
        System.out.println("==========================================");
        System.out.println("   UM FOUNDIT - SMART LOST & FOUND SYSTEM ");
        System.out.println("==========================================");
        System.out.println("1. Launch Graphical User Interface (Swing GUI)");
        System.out.println("2. Run Text Console Menu (Scanner)");
        System.out.print("Enter your choice (1 or 2): ");
        String mode = scanner.nextLine().trim();

        if (mode.equals("1")) {
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    new FoundItGUI(manager, ai).setVisible(true);
                }
            });
        } else {
            runConsoleMenu(scanner, manager, ai);
        }
    }

    private static void runConsoleMenu(Scanner scanner, ItemManager manager, AIHelper ai) {
        User currentUser = null;

        while (currentUser == null) {
            try {
                System.out.println("\n--- UM FOUNDIT LOGIN ---");
                System.out.print("Enter UM Matric No (8 characters, e.g. 26005482): ");
                String matric = scanner.nextLine().trim();

                if (matric.isEmpty() || matric.length() != 8) {
                    throw new InvalidInputException("Invalid UM Matric ID! Must be exactly 8 characters.");
                }

                System.out.print("Enter Password: ");
                String password = scanner.nextLine().trim();

                if (password.isEmpty()) {
                    throw new InvalidInputException("Password cannot be blank.");
                }

                User found = manager.findUserByMatric(matric);
                if (found == null || !found.getPassword().equals(password)) {
                    throw new InvalidInputException("Incorrect matric number or password.");
                }

                currentUser = found;
                System.out.println("Welcome, " + currentUser.getName() + " [" + currentUser.getRole() + "]!");

            } catch (InvalidInputException e) {
                System.out.println("[LOGIN ERROR] " + e.getMessage());
            }
        }

        boolean running = true;
        while (running) {
            System.out.println("\n================ MAIN MENU ================");
            System.out.println("1. View All Items");
            System.out.println("2. Sort Items by Urgency (Bubble Sort)");
            System.out.println("3. Report a Lost Item");
            System.out.println("4. Report a Found Item");
            System.out.println("5. Claim an Item");
            System.out.println("6. AI Smart Matcher");
            System.out.println("7. Export Summary Report (Admin Only)");
            System.out.println("8. Save & Exit");
            System.out.print("Choose an option (1-8): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    displayAllItems(manager);
                    break;

                case "2":
                    manager.sortByUrgency();
                    System.out.println("Items sorted by urgency score (highest first):");
                    displayAllItems(manager);
                    break;

                case "3":
                    reportLostItem(scanner, manager, currentUser);
                    break;

                case "4":
                    reportFoundItem(scanner, manager, currentUser);
                    break;

                case "5":
                    claimItemMenu(scanner, manager, currentUser);
                    break;

                case "6":
                    runAIMatcher(scanner, manager, ai);
                    break;

                case "7":
                    if (currentUser.getRole().equalsIgnoreCase("ADMIN")) {
                        try {
                            FileHandler.exportReport(manager);
                            System.out.println("Summary report exported to foundit_summary_report.txt!");
                        } catch (IOException e) {
                            System.out.println("[FILE ERROR] Could not export report: " + e.getMessage());
                        }
                    } else {
                        System.out.println("[ACCESS DENIED] Only ADMIN users can export the official report.");
                    }
                    break;

                case "8":
                    try {
                        FileHandler.saveUsers(manager.getUsers(), manager.getUserCount());
                        FileHandler.saveItems(manager.getItems(), manager.getItemCount());
                        System.out.println("All data saved to users.txt and items.txt. Goodbye!");
                    } catch (IOException e) {
                        System.out.println("[FILE ERROR] Failed to save files: " + e.getMessage());
                    }
                    running = false;
                    break;

                default:
                    System.out.println("Invalid option. Please enter a number from 1 to 8.");
            }
        }
    }

    private static void displayAllItems(ItemManager manager) {
        int count = manager.getItemCount();
        if (count == 0) {
            System.out.println("No items currently recorded.");
            return;
        }
        CampusItem[] items = manager.getItems();
        for (int i = 0; i < count; i++) {
            System.out.println((i + 1) + ". " + items[i].getDisplayDetails());
        }
    }

    private static void reportLostItem(Scanner scanner, ItemManager manager, User currentUser) {
        try {
            System.out.print("Item Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Description: ");
            String desc = scanner.nextLine().trim();
            System.out.print("Category (Electronics / ID Card / Wallet / Keys / Bottle / Other): ");
            String category = scanner.nextLine().trim();
            System.out.print("UM Zone (FCSIT / Main Library / Perdanasiswa / KK1-KK13 / UM Central / Other): ");
            String location = scanner.nextLine().trim();
            System.out.print("Date Lost (e.g. 2026-12-03): ");
            String date = scanner.nextLine().trim();
            System.out.print("Contact Number (e.g. 012-3456789): ");
            String contact = scanner.nextLine().trim();

            if (name.isEmpty() || desc.isEmpty() || category.isEmpty() || location.isEmpty() || date.isEmpty() || contact.isEmpty()) {
                throw new InvalidInputException("All fields are required when reporting a lost item.");
            }

            System.out.print("Reward Amount in RM (enter 0 if none): ");
            double reward = Double.parseDouble(scanner.nextLine().trim());
            if (reward < 0) {
                throw new InvalidInputException("Reward amount cannot be negative.");
            }

            String id = manager.generateNextItemId();
            LostItem lost = new LostItem(id, name, desc, category, location, date,
                    currentUser.getMatricNo(), contact, reward);

            manager.addItem(lost);
            FileHandler.saveItems(manager.getItems(), manager.getItemCount());
            System.out.println("Lost item recorded successfully with ID: " + id);

        } catch (InvalidInputException e) {
            System.out.println("[INPUT ERROR] " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("[INPUT ERROR] Reward amount must be a valid number.");
        } catch (IOException e) {
            System.out.println("[FILE ERROR] Item added in memory, but failed to save to file: " + e.getMessage());
        }
    }

    private static void reportFoundItem(Scanner scanner, ItemManager manager, User currentUser) {
        try {
            System.out.print("Item Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Description: ");
            String desc = scanner.nextLine().trim();
            System.out.print("Category (Electronics / ID Card / Wallet / Keys / Bottle / Other): ");
            String category = scanner.nextLine().trim();
            System.out.print("UM Zone (FCSIT / Main Library / Perdanasiswa / KK1-KK13 / UM Central / Other): ");
            String location = scanner.nextLine().trim();
            System.out.print("Date Found (e.g. 2026-12-03): ");
            String date = scanner.nextLine().trim();
            System.out.print("Drop-off Counter (e.g. FCSIT Office / Library Security / With Finder): ");
            String counter = scanner.nextLine().trim();

            if (name.isEmpty() || desc.isEmpty() || category.isEmpty() || location.isEmpty() || date.isEmpty() || counter.isEmpty()) {
                throw new InvalidInputException("All fields are required when reporting a found item.");
            }

            String id = manager.generateNextItemId();
            FoundItem found = new FoundItem(id, name, desc, category, location, date,
                    currentUser.getMatricNo(), counter);

            manager.addItem(found);
            FileHandler.saveItems(manager.getItems(), manager.getItemCount());
            System.out.println("Found item recorded successfully with ID: " + id);

        } catch (InvalidInputException e) {
            System.out.println("[INPUT ERROR] " + e.getMessage());
        } catch (IOException e) {
            System.out.println("[FILE ERROR] Item added in memory, but failed to save to file: " + e.getMessage());
        }
    }

    private static void claimItemMenu(Scanner scanner, ItemManager manager, User currentUser) {
        try {
            System.out.print("Enter Item ID to claim (e.g. ITM001): ");
            String itemId = scanner.nextLine().trim();
            manager.claimItem(itemId);
            CampusItem claimed = manager.findItemById(itemId);
            if (claimed != null) {
                claimed.setClaimedBy(currentUser.getMatricNo());
            }
            FileHandler.saveItems(manager.getItems(), manager.getItemCount());
            System.out.println("Item " + itemId + " status updated to CLAIMED!");
        } catch (ItemClaimException e) {
            System.out.println("[CLAIM ERROR] " + e.getMessage());
        } catch (IOException e) {
            System.out.println("[FILE ERROR] Claimed in memory, but failed to save file: " + e.getMessage());
        }
    }

    private static void runAIMatcher(Scanner scanner, ItemManager manager, AIHelper ai) {
        System.out.print("Describe the item you lost or found: ");
        String query = scanner.nextLine().trim();

        CampusItem[] items = manager.getItems();
        int count = manager.getItemCount();
        String[] itemDetails = new String[count];
        int openCount = 0;

        String prompt = "Match this campus lost/found query: \"" + query + "\"\n"
                + "Rank the best matching open items from this list:\n";

        for (int i = 0; i < count; i++) {
            if (items[i] != null && items[i].getStatus().equalsIgnoreCase("OPEN")) {
                String line = items[i].getItemId() + " | " + items[i].getItemName()
                        + " | " + items[i].getDescription() + " (" + items[i].getLocation() + ")";
                itemDetails[openCount] = line;
                openCount++;
                prompt = prompt + "- " + line + "\n";
            }
        }

        try {
            String response = ai.ask(prompt);
            System.out.println("\n--- AI SMART MATCHER RESULTS ---");
            System.out.println(response);
        } catch (AIServiceException e) {
            System.out.println("\n[AI SERVICE WARNING] " + e.getMessage());
            System.out.println("Switching to offline keyword matcher...");
            System.out.println(ai.offlineFallback(query, itemDetails, openCount));
        }
    }
}