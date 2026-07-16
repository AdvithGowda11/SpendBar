# SpendBar

An Android prototype that tracks spending automatically by reading payment notifications — no manual entry required.

## Concept

Most expense trackers rely on the user remembering to log every purchase. SpendBar explores a different approach: it listens to incoming notifications from banking and UPI payment apps, extracts the transaction amount with a small parsing engine, and builds a running total without any manual input.

## How it works

- `PaymentNotificationListener.kt` — hooks into Android's notification system to capture payment notifications as they arrive.
- `AmountParser.kt` — extracts transaction amounts from the free-form text of different banking/payment apps' notification formats.
- `MainActivity.kt` — displays the running spend total.

## Status

Early-stage prototype focused on the core notification-parsing logic. UI, categorization, and persistence are the next steps.

## Tech stack

Kotlin, Android `NotificationListenerService`.
