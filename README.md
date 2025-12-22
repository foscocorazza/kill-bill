# KillBill App

This document outlines the functionality of the KillBill application. The purpose of this app is to scan receipts and split the expenses between three people: Audrius, Simone, and Kristina.

## App Flow

### 1. New Session

- The user starts a "new session".
- Before the session begins, the user must select who the "Payer" is for all the receipts that will be scanned in this session. The choices for the Payer are Audrius, Simone, or Kristina.

### 2. Receipt Scanning

- Once a session starts, the user can begin scanning receipts.
- A camera interface will open to capture an image of the receipt.
- The app will attempt to identify the type of receipt (e.g., Lidl, Fotex, or Other). This is to handle different receipt layouts and formats.
- A `ReceiptType` interface will define the parsing logic for each specific type of receipt. The "Other" type will have a generic parsing strategy.

### 3. Line Item Splitting

- The app will process the scanned receipt image to detect each line item, including its description and price in Danish Kroner (DKK).
- For each line item, one of two things will happen:
    1.  **New Item:** If the app has never seen this item before, it will prompt the user to select which of the three people (Audrius, Simone, Kristina) contributed to this expense. This selection is then saved in a persistent storage, creating an association between the item and the people who pay for it.
    2.  **Known Item:** If the item has been seen before and its split information is already in the persistent storage, the app will automatically apply the saved split without prompting the user.

### 4. Confirmation and Verification

- After all line items on a receipt have been assigned a split, a confirmation page is displayed.
- This page shows a breakdown of how much each person owes the Payer for that specific receipt.
- **Verification Check:**
    - The total of the individual splits must add up to the total amount on the receipt.
    - **Success (Green):** If the totals match, the user can save the split for this receipt.
    - **Failure (Red):** If the totals do not match, an error is shown, displaying both the calculated total and the receipt's total, along with a breakdown of the receipt lines.
- The user is then given the option to scan another receipt or end the session.

### 5. Session Looping

- If the user chooses to scan another receipt, the process returns to step 2, and the app will maintain a running total of the splits for each person within the current session.

### 6. Final Session Summary

- If the user chooses to stop the session, a final breakdown is presented.
- This summary details what each person owes the Payer, with amounts shown per receipt and as a grand total for the entire session.
- Once the user confirms this summary, the session is saved.
- The saved session is named with the Payer's name and the date (e.g., "Simone - 2023-10-27") and can be accessed later for review.
