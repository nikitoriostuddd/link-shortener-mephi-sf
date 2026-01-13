package com.linkshortener;

import com.linkshortener.cli.CommandHandler;
import com.linkshortener.repository.LinkRepository;
import com.linkshortener.repository.UserRepository;
import com.linkshortener.service.LinkService;
import com.linkshortener.service.NotificationService;
import com.linkshortener.service.UserService;

public class Main {
    public static void main(String[] args) {
        // Initialize repositories
        LinkRepository linkRepository = new LinkRepository();
        UserRepository userRepository = new UserRepository();

        // Initialize services
        NotificationService notificationService = new NotificationService();
        UserService userService = new UserService(userRepository);
        LinkService linkService = new LinkService(linkRepository, notificationService);

        // Initialize and start CLI
        CommandHandler commandHandler = new CommandHandler(
                linkService,
                userService,
                notificationService
        );

        commandHandler.start();
    }
}