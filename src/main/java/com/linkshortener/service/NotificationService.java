package com.linkshortener.service;

import com.linkshortener.model.Link;

public class NotificationService {

    public void notifyLinkCreated(Link link, String fullUrl) {
        System.out.println("\n✓ Короткая ссылка успешно создана!");
        System.out.println("  Оригинальный URL: " + link.getOriginalUrl());
        System.out.println("  Короткий URL: " + fullUrl);
        System.out.println("  Лимит переходов: " + link.getClickLimit());
        System.out.println("  Истекает в: " + link.getExpiresAt());
    }

    public void notifyLinkExpired(Link link) {
        System.out.println("\n⚠ Срок действия ссылки истек: " + link.getShortCode());
        System.out.println("  Срок действия ссылки истек, и она была удалена.");
        System.out.println("  Вы можете создать новую ссылку для того же URL-адреса.");
    }

    public void notifyClickLimitReached(Link link) {
        System.out.println("\n⚠ Достигнут лимит переходов по ссылке: " + link.getShortCode());
        System.out.println("  Количество переходов: " + link.getClickCount() + "/" + link.getClickLimit());
        System.out.println("  Ссылка больше недоступна.");
        System.out.println("  Вы можете создать новую ссылку или увеличить лимит.");
    }

    public void notifyLinkNotFound(String shortCode) {
        System.out.println("\n✗ Ссылка не найдена: " + shortCode);
        System.out.println("  Возможно, ссылка была удалена или никогда не существовала.");
    }

    public void notifyUnauthorized() {
        System.out.println("\n✗ Несанкционированное действие");
        System.out.println("  Вы можете изменять только те ссылки, которые сами создали.");
    }

    public void notifyError(String message) {
        System.out.println("\n✗ Ошибка: " + message);
    }

    public void notifySuccess(String message) {
        System.out.println("\n✓ " + message);
    }

    public void notifyInfo(String message) {
        System.out.println("\nℹ " + message);
    }
}