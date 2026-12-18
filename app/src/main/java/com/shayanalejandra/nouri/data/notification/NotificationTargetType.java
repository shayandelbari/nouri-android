package com.shayanalejandra.nouri.data.notification;

/**
 * What a notification points to (the backend's NotificationTarget.TargetType). Each app decides
 * which of its screens opens: on the client app, ORDER opens the Orders tab and BRANCH the branch page.
 */
public enum NotificationTargetType {
    ORDER,
    REVIEW,
    RESTAURANT,
    CATEGORY_REQUEST,
    BRANCH
}
