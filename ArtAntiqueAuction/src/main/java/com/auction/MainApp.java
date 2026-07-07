package com.auction;

import java.util.List;
import java.util.Scanner;

import com.auction.model.AuctionItem;
import com.auction.model.Bid;
import com.auction.model.User;
import com.auction.service.AuctionService;
import com.auction.service.AuthService;

public class MainApp {

    static AuthService authService = new AuthService();
    static AuctionService auctionService = new AuctionService();
    static Scanner scanner = new Scanner(System.in);
    static User loggedInUser = null;

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("  ART & ANTIQUES AUCTION SYSTEM");
        System.out.println("=====================================");
        showAuthMenu();
    }

    static void showAuthMenu() {
        while (true) {
            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1": handleRegister(); break;
                case "2": handleLogin(); break;
                case "3": System.out.println("Goodbye!"); System.exit(0);
                default: System.out.println("Invalid choice!");
            }
        }
    }

    static void handleRegister() {
        System.out.println("\n--- REGISTER ---");
        System.out.print("Full Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String pass = scanner.nextLine();
        System.out.print("Confirm Password: ");
        String confirm = scanner.nextLine();

        String result = authService.register(name, email, pass, confirm);
        if (result.startsWith("SUCCESS")) {
            System.out.println("\n✓ Account created! Welcome " + name);
            System.out.println("✓ Welcome notification sent!");
        } else {
            System.out.println("\n✗ " + result);
        }
    }

    static void handleLogin() {
        System.out.println("\n--- LOGIN ---");
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String pass = scanner.nextLine();

        loggedInUser = authService.login(email, pass);
        if (loggedInUser != null) {
            System.out.println("\n✓ Welcome back, " + loggedInUser.getFullName() + "!");
            showDashboard();
        } else {
            System.out.println("\n✗ Invalid email or password!");
        }
    }

    static void showDashboard() {
        while (true) {
            System.out.println("\n=====================================");
            System.out.println("  Welcome, " + loggedInUser.getFullName());
            System.out.println("=====================================");
            System.out.println("1. Ongoing Auctions");
            System.out.println("2. Upcoming Auctions");
            System.out.println("3. My Biddings");
            System.out.println("4. Create Auction");
            System.out.println("5. Account");
            System.out.println("6. Logout");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1": showLiveAuctions(); break;
                case "2": showUpcomingAuctions(); break;
                case "3": showMyBiddings(); break;
                case "4": createAuction(); break;
                case "5": showAccount(); break;
                case "6": loggedInUser = null; return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    static void showLiveAuctions() {
        System.out.println("\n--- ONGOING AUCTIONS ---");
        List<AuctionItem> items = auctionService.getLiveAuctions();
        if (items == null || items.isEmpty()) {
            System.out.println("No live auctions right now.");
            return;
        }
        for (AuctionItem item : items) {
            System.out.println("\n[" + item.getItemId() + "] " + item.getTitle());
            System.out.println("    Category    : " + item.getCategoryName());
            System.out.println("    Current Price: ₹" + item.getCurrentPrice());
            System.out.println("    Min Increment: ₹" + item.getMinIncrement());
            System.out.println("    Status       : LIVE");
            System.out.println("    Ends At      : " + item.getEndTime());
            System.out.println("    Total Bids   : " + item.getTotalBids());
        }
        System.out.print("\nEnter Item ID to bid (or 0 to go back): ");
        String input = scanner.nextLine();
        if (!input.equals("0")) {
            System.out.print("Enter your bid amount (₹): ");
            String amount = scanner.nextLine();
            String result = auctionService.placeBid(
                Integer.parseInt(input), loggedInUser.getUserId(), amount);
            System.out.println(result.startsWith("SUCCESS") ? "✓ " + result : "✗ " + result);
        }
    }

    static void showUpcomingAuctions() {
        System.out.println("\n--- UPCOMING AUCTIONS ---");
        List<AuctionItem> items = auctionService.getUpcomingAuctions();
        if (items == null || items.isEmpty()) {
            System.out.println("No upcoming auctions.");
            return;
        }
        for (AuctionItem item : items) {
            System.out.println("\n[" + item.getItemId() + "] " + item.getTitle());
            System.out.println("    Category   : " + item.getCategoryName());
            System.out.println("    Start Price: ₹" + item.getStartPrice());
            System.out.println("    Starts At  : " + item.getStartTime());
            System.out.println("    Ends At    : " + item.getEndTime());
        }
    }

    static void showMyBiddings() {
        System.out.println("\n--- MY BIDDINGS ---");
        List<Bid> bids = auctionService.getUserBids(loggedInUser.getUserId());
        if (bids == null || bids.isEmpty()) {
            System.out.println("You haven't placed any bids yet.");
            return;
        }
        for (Bid bid : bids) {
            System.out.println("\n[" + bid.getItemId() + "] " + bid.getItemTitle());
            System.out.println("    Your Bid     : ₹" + bid.getBidAmount());
            System.out.println("    Current Price: ₹" + bid.getCurrentPrice());
            System.out.println("    Status       : " + bid.getItemStatus());
            System.out.println("    Winning      : " + (bid.isWinning() ? "YES ✓" : "NO"));
            System.out.println("    Category     : " + bid.getCategory());
        }
    }

    static void createAuction() {
        System.out.println("\n--- CREATE AUCTION ---");
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Description: ");
        String desc = scanner.nextLine();
        System.out.println("Category (1=Art, 2=Antiques): ");
        String catId = scanner.nextLine();
        System.out.print("Start Price (₹): ");
        String price = scanner.nextLine();
        System.out.print("Minimum Increment (₹): ");
        String increment = scanner.nextLine();
        System.out.print("Start Time (yyyy-MM-dd HH:mm:ss): ");
        String startTime = scanner.nextLine();
        System.out.print("End Time (yyyy-MM-dd HH:mm:ss): ");
        String endTime = scanner.nextLine();

        String result = auctionService.createAuction(
            loggedInUser.getUserId(), Integer.parseInt(catId),
            title, desc, price, increment, startTime, endTime);
        System.out.println(result.startsWith("SUCCESS") ? "✓ " + result : "✗ " + result);
    }

    static void showAccount() {
        System.out.println("\n--- ACCOUNT ---");
        System.out.println("User ID  : " + loggedInUser.getUserId());
        System.out.println("Name     : " + loggedInUser.getFullName());
        System.out.println("Email    : " + loggedInUser.getEmail());
        System.out.println("\n1. Change Password");
        System.out.println("2. Back");
        System.out.print("Choose: ");
        String choice = scanner.nextLine();
        if (choice.equals("1")) {
            System.out.print("Current Password: ");
            String old = scanner.nextLine();
            System.out.print("New Password: ");
            String newPass = scanner.nextLine();
            System.out.print("Confirm New Password: ");
            String confirm = scanner.nextLine();
            String result = authService.changePassword(
                loggedInUser.getUserId(), old, newPass, confirm);
            System.out.println(result.startsWith("SUCCESS") ? "✓ " + result : "✗ " + result);
        }
    }
}
