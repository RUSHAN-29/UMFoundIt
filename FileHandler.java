// Author: Zhang Zhiyun (25007560)
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class FileHandler {

    public static void saveUsers(User[] users, int userCount) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter("users.txt"))) {
            for (int i = 0; i < userCount; i++) {
                if (users[i] != null) {
                    writer.println(users[i].toFileFormat());
                }
            }
        }
    }

    public static void loadUsers(ItemManager manager) throws Exception {
        File file = new File("users.txt");
        if (!file.exists()) {
            manager.addUser(new User("26005482", "Rushan", "1234", "ADMIN"));
            manager.addUser(new User("26005500", "Dhanesh", "1234", "STUDENT"));
            manager.addUser(new User("25007525", "Zhang Zheng", "1234", "STUDENT"));
            manager.addUser(new User("25007560", "Zhang Zhiyun", "1234", "STUDENT"));
            saveUsers(manager.getUsers(), manager.getUserCount());
            return;
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    manager.addUser(new User(parts[0], parts[1], parts[2], parts[3]));
                }
            }
        }
    }

    public static void saveItems(CampusItem[] items, int itemCount) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter("items.txt"))) {
            for (int i = 0; i < itemCount; i++) {
                if (items[i] != null) {
                    writer.println(items[i].toFileFormat());
                }
            }
        }
    }

    public static void loadItems(ItemManager manager) throws Exception {
        File file = new File("items.txt");
        if (!file.exists()) {
            manager.addItem(new LostItem("ITM001", "UM Matric Card", "Blue student card in lanyard",
                    "ID Card", "Perdanasiswa", "2026-11-29", "25007560", "012-3456789", 20.0));
            manager.addItem(new FoundItem("ITM002", "Casio Watch", "Black digital watch found near DK2",
                    "Electronics", "FCSIT", "2026-11-29", "26005500", "FCSIT General Office"));
            manager.addItem(new FoundItem("ITM003", "HydroFlask Bottle", "Silver insulated bottle on Level 2",
                    "Bottle", "Main Library", "2026-11-29", "26005482", "Library Counter"));
            saveItems(manager.getItems(), manager.getItemCount());
            return;
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] p = line.split("\\|");
                if ("LOST".equalsIgnoreCase(p[0]) && p.length >= 12) {
                    LostItem item = new LostItem(
                            p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[10], Double.parseDouble(p[11])
                    );
                    item.setStatus(p[8]);
                    item.setClaimedBy(p[9]);
                    manager.addItem(item);
                } else if ("FOUND".equalsIgnoreCase(p[0]) && p.length >= 11) {
                    FoundItem item = new FoundItem(
                            p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[10]
                    );
                    item.setStatus(p[8]);
                    item.setClaimedBy(p[9]);
                    manager.addItem(item);
                }
            }
        }
    }

    public static void exportReport(ItemManager manager) throws IOException {
        CampusItem[] items = manager.getItems();
        int count = manager.getItemCount();

        int lostCount = 0;
        int foundCount = 0;
        int openCount = 0;
        int claimedCount = 0;

        for (int i = 0; i < count; i++) {
            if (items[i] == null) {
                continue;
            }
            if ("LOST".equalsIgnoreCase(items[i].getItemType())) {
                lostCount++;
            } else if ("FOUND".equalsIgnoreCase(items[i].getItemType())) {
                foundCount++;
            }

            if ("CLAIMED".equalsIgnoreCase(items[i].getStatus())) {
                claimedCount++;
            } else {
                openCount++;
            }
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter("foundit_summary_report.txt"))) {
            writer.println("==========================================");
            writer.println("      UM FOUNDIT - SUMMARY REPORT");
            writer.println("==========================================");
            writer.println("Total Users Registered : " + manager.getUserCount());
            writer.println("Total Items Recorded   : " + count);
            writer.println("Lost Items             : " + lostCount);
            writer.println("Found Items            : " + foundCount);
            writer.println("Open Items             : " + openCount);
            writer.println("Claimed Items          : " + claimedCount);
            writer.println("==========================================");
        }
    }
}