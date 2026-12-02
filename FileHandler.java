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
            manager.addUser(new User("26005500", "Dhanesh", "1234", "ADMIN"));
            manager.addUser(new User("25007560", "Zhang Zhiyun", "1234", "STUDENT"));
            manager.addUser(new User("25007561", "Zhang Zheng", "1234", "STUDENT"));
            manager.addUser(new User("25007562", "Rushan", "1234", "STUDENT"));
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
            manager.addItem(new LostItem(
                    "ITM001", "UM Matric Card", "Blue student card in lanyard",
                    "FCSIT", "2026-11-27", "25007560", "OPEN", true, 20.0
            ));
            manager.addItem(new FoundItem(
                    "ITM002", "Casio Watch", "Silver digital watch found near lab",
                    "FCSIT", "2026-11-27", "25007560", "OPEN", "With Finder"
            ));
            manager.addItem(new FoundItem(
                    "ITM003", "USB-C Laptop Charger", "65W white adapter and cable",
                    "Main Library", "2026-11-27", "25007562", "OPEN", "KK Counter"
            ));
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
                if ("LOST".equalsIgnoreCase(p[0]) && p.length >= 10) {
                    boolean isHighValue = Boolean.parseBoolean(p[8]);
                    double rewardAmount = Double.parseDouble(p[9]);
                    manager.addItem(new LostItem(
                            p[1], p[2], p[3], p[4], p[5], p[6], p[7], isHighValue, rewardAmount
                    ));
                } else if ("FOUND".equalsIgnoreCase(p[0]) && p.length >= 9) {
                    manager.addItem(new FoundItem(
                            p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8]
                    ));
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
            writer.println("Total Users Registered : " + manager.getUserCou