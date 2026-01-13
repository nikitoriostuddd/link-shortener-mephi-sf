package com.linkshortener.cli;

import com.linkshortener.model.Link;
import com.linkshortener.model.User;
import com.linkshortener.service.LinkService;
import com.linkshortener.service.NotificationService;
import com.linkshortener.service.UserService;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class CommandHandler {
    private final LinkService linkService;
    private final UserService userService;
    private final NotificationService notificationService;
    private final Scanner scanner;
    private UUID currentUserId;

    public CommandHandler(LinkService linkService, UserService userService,
                          NotificationService notificationService) {
        this.linkService = linkService;
        this.userService = userService;
        this.notificationService = notificationService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        printWelcome();
        initializeUser();

        boolean running = true;
        while (running) {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            String[] parts = input.split("\\s+", 2);
            String command = parts[0].toLowerCase();

            try {
                switch (command) {
                    case "create":
                        handleCreate();
                        break;
                    case "list":
                        handleList();
                        break;
                    case "open":
                        handleOpen(parts);
                        break;
                    case "delete":
                        handleDelete(parts);
                        break;
                    case "edit":
                        handleEdit(parts);
                        break;
                    case "cleanup":
                        handleCleanup();
                        break;
                    case "help":
                        printHelp();
                        break;
                    case "exit":
                    case "quit":
                        running = false;
                        System.out.println("\nGoodbye!");
                        break;
                    default:
                        System.out.println("Unknown command. Type 'help' for available commands.");
                }
            } catch (Exception e) {
                notificationService.notifyError(e.getMessage());
            }
        }

        scanner.close();
    }

    private void initializeUser() {
        System.out.print("Enter your User ID (UUID) or press Enter to create a new one: ");
        String input = scanner.nextLine().trim();

        if (input.isEmpty()) {
            User user = userService.createUser();
            currentUserId = user.getId();
            System.out.println("\n✓ New user created!");
            System.out.println("  Your User ID: " + currentUserId);
            System.out.println("  Save this ID to access your links in future sessions.");
        } else {
            try {
                currentUserId = UUID.fromString(input);
                userService.getOrCreateUser(currentUserId);
                System.out.println("\n✓ Welcome back!");
                System.out.println("  User ID: " + currentUserId);
            } catch (IllegalArgumentException e) {
                System.out.println("\n✗ Invalid UUID format. Creating new user...");
                User user = userService.createUser();
                currentUserId = user.getId();
                System.out.println("  Your User ID: " + currentUserId);
            }
        }
    }

    private void handleCreate() {
        System.out.print("Enter original URL: ");
        String url = scanner.nextLine().trim();

        System.out.print("Enter click limit (or press Enter for default): ");
        String limitInput = scanner.nextLine().trim();
        Integer clickLimit = limitInput.isEmpty() ? null : Integer.parseInt(limitInput);

        Link link = linkService.createShortLink(url, currentUserId, clickLimit);
        userService.addLinkToUser(currentUserId, link.getShortCode());

        String fullUrl = linkService.getFullShortUrl(link.getShortCode());
        notificationService.notifyLinkCreated(link, fullUrl);
    }

    private void handleList() {
        List<Link> links = linkService.getUserLinks(currentUserId);

        if (links.isEmpty()) {
            System.out.println("\nYou don't have any links yet.");
            return;
        }

        System.out.println("\n=== Your Links ===");
        for (int i = 0; i < links.size(); i++) {
            Link link = links.get(i);
            String status = link.isActive() ? "✓ Active" : "✗ Inactive";
            System.out.printf("\n%d. %s [%s]\n", i + 1, link.getShortCode(), status);
            System.out.println("   URL: " + link.getOriginalUrl());
            System.out.printf("   Clicks: %d/%d\n", link.getClickCount(), link.getClickLimit());
            System.out.println("   Expires: " + link.getExpiresAt());
            System.out.println("   Full URL: " + linkService.getFullShortUrl(link.getShortCode()));
        }
    }

    private void handleOpen(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: open <short-code>");
            return;
        }

        String shortCode = parts[1].trim();
        boolean success = linkService.openLink(shortCode);

        if (success) {
            notificationService.notifySuccess("Opening link in browser...");
        }
    }

    private void handleDelete(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: delete <short-code>");
            return;
        }

        String shortCode = parts[1].trim();
        boolean success = linkService.deleteLink(shortCode, currentUserId);

        if (success) {
            userService.removeLinkFromUser(currentUserId, shortCode);
            notificationService.notifySuccess("Link deleted successfully");
        }
    }

    private void handleEdit(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: edit <short-code>");
            return;
        }

        String shortCode = parts[1].trim();

        System.out.print("Enter new click limit: ");
        String limitInput = scanner.nextLine().trim();

        try {
            int newLimit = Integer.parseInt(limitInput);
            boolean success = linkService.updateClickLimit(shortCode, currentUserId, newLimit);

            if (success) {
                notificationService.notifySuccess("Click limit updated to " + newLimit);
            }
        } catch (NumberFormatException e) {
            notificationService.notifyError("Invalid number format");
        }
    }

    private void handleCleanup() {
        linkService.cleanupExpiredLinks();
        notificationService.notifySuccess("Expired links cleanup completed");
    }

    private void printWelcome() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║     Link Shortener Service v1.0          ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        System.out.println("\nType 'help' for available commands\n");
    }

    private void printHelp() {
        System.out.println("\n=== Available Commands ===");
        System.out.println("\ncreate              - Create a new short link");
        System.out.println("list                - List all your links");
        System.out.println("open <short-code>   - Open a link in browser");
        System.out.println("delete <short-code> - Delete a link");
        System.out.println("edit <short-code>   - Edit link click limit");
        System.out.println("cleanup             - Remove expired links");
        System.out.println("help                - Show this help message");
        System.out.println("exit/quit           - Exit the application");
        System.out.println("\n=== Examples ===");
        System.out.println("\ncreate");
        System.out.println("open ABC123");
        System.out.println("delete ABC123");
        System.out.println("edit ABC123");
    }
}