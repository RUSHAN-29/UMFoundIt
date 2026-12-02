# UM FoundIt
Campus Lost and Found Management System with ILMU AI Matching  
Team X-SEID | WIX1002 Fundamentals of Programming & FOP Hackathon (Track 2: Campus Life & Student Services)

## Overview
UM FoundIt is a Java desktop application designed for Universiti Malaya students and staff to report, search, match and claim lost and found items across campus areas such as FCSIT, Main Library, Perdanasiswa and the residential colleges.
This project supports UN SDG 11 (Sustainable Cities and Communities) and UN SDG 12 (Responsible Consumption and Production) by helping students recover misplaced belongings instead of replacing them.

## Main Features
- User Login and Roles: Supports Student and Admin accounts with input validation via InvalidInputException.
- OOP Item Structure: Uses an abstract CampusItem superclass with LostItem and FoundItem subclasses that override display formatting, file formatting and urgency calculation.
- Plain Array Storage: Stores all objects in fixed-size Java arrays (CampusItem[] and User[]) tracked with integer counters, without using ArrayList or HashMap.
- Text File Persistence: Reads and saves records in items.txt and users.txt and exports summary reports to foundit_summary_report.txt.
- ILMU AI Item Matcher: Sends item descriptions through AIHelper.ask() using HttpURLConnection and manual String parsing (indexOf and substring), logs replies to ai_log.txt and switches to an offline keyword search if AIServiceException occurs.

## How to Run
1. Open the project in Apache NetBeans (or any Java IDE).
2. In the root project folder (next to pom.xml), copy or rename config.example.txt to config.txt and add your ILMU API key:
   API_KEY=your_ilmu_api_key_here
   API_URL=https://api.ilmu.ai/v1/chat/completions
   MODEL=ilmu-glm-5.3
3. Run MainApp.java to open the Swing GUI (or choose the console Scanner menu).
4. Sample Login Credentials:
   - Admin: 26005482 / 1234
   - Student: 26005500 / 1234

## Team Members
- Rushan A/L Periannan (26005482): AIHelper, AIServiceException, FoundItGUI
- Dhanesh Varmman Peragas (26005500): User, InvalidInputException, MainApp
- Zhang Zheng (25007525): CampusItem, LostItem, FoundItem, ItemClaimException
- Zhang Zhiyun (25007560): ItemManager, FileHandler
