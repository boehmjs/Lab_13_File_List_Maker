import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.PrintWriter;
import java.util.List;

class MenuDrivenListManager {

    // Scanner for user input
    private static Scanner scanner = new Scanner(System.in);
    // ArrayList to store the items
    private static ArrayList<String> itemList = new ArrayList<>();
    // Track the current file being worked on (null if new/unsaved list)
    private static Path currentFilePath = null;
    // Track if there are unsaved changes
    private static boolean hasUnsavedChanges = false;

    public static void main(String[] args) {
        System.out.println("Welcome to the Menu Driven List Manager!");

        // The main program loop
        while (true) {
            displayMenu();
            String command = scanner.nextLine().trim().toUpperCase();

            switch (command) {
                case "A":
                    addItem();
                    break;
                case "D":
                    deleteItem();
                    break;
                case "I":
                    insertItem();
                    break;
                case "U":
                    updateItem();
                    break;
                case "F":
                    findItem();
                    break;
                case "P":
                    printList();
                    break;
                case "L":
                    loadList();
                    break;
                case "S":
                    saveList();
                    break;
                case "Q":
                    if (quitProgramConfirmation()) {
                        System.out.println("Goodbye!");
                        // Exit the application
                        return;
                    }
                    break;
                default:
                    System.out.println("\n--- Invalid command. Please enter a valid option. ---\n");
            }
        }
    }

    private static void displayMenu() {
        System.out.println("\n=====================================");
        System.out.println("Current File: " + (currentFilePath == null ? "[None Loaded]" : currentFilePath.getFileName()));
        System.out.println("Unsaved Changes: " + (hasUnsavedChanges ? "YES" : "NO"));
        System.out.println("Command Options:");
        System.out.println("A - Add an item to the list");
        System.out.println("D - Delete an item from the list");
        System.out.println("I - Insert an item into the list");
        System.out.println("U - Update an existing item by index");
        System.out.println("F - Find an item in the list");
        System.out.println("P - Print (display) the list");
        System.out.println("L - Load a list from disk");
        System.out.println("S - Save the current list to disk");
        System.out.println("Q - Quit the program");
        System.out.println("=====================================");
        System.out.print("Enter your choice: ");
    }

    // --- File Operations ---

    // Prompts user to save if there are unsaved changes
    private static boolean promptToSave() {
        if (!hasUnsavedChanges) {
            return true;
        }
        System.out.print("You have unsaved changes. Do you want to save them now? (Y/N): ");
        String response = scanner.nextLine().trim().toUpperCase();
        if (response.equals("Y")) {
            return saveList(); // Attempt to save
        } else if (response.equals("N")) {
            return true; // Proceed without saving
        }
        return false; // Stay in the current operation
    }

    private static void loadList() {
        if (!promptToSave()) {
            return;
        }

        System.out.print("Enter the filename to load (e.g., myList.txt): ");
        String filename = scanner.nextLine().trim();
        if (!filename.toLowerCase().endsWith(".txt")) {
            filename += ".txt";
        }
        Path file = Paths.get(filename);

        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            System.out.println("Error: File not found or is not a regular file.");
            return;
        }

        try {
            List<String> lines = Files.readAllLines(file);
            itemList.clear();
            itemList.addAll(lines);
            currentFilePath = file;
            hasUnsavedChanges = false;
            System.out.println("List loaded successfully from " + filename);
        } catch (IOException e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
    }

    private static boolean saveList() {
        // If we don't have a file path yet (new list or just loaded without saving), get one.
        if (currentFilePath == null) {
            System.out.print("Enter a filename to save as (e.g., myList.txt): ");
            String filename = scanner.nextLine().trim();
            if (!filename.toLowerCase().endsWith(".txt")) {
                filename += ".txt";
            }
            currentFilePath = Paths.get(filename);
        }

        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(currentFilePath))) {
            for (String item : itemList) {
                writer.println(item);
            }
            hasUnsavedChanges = false;
            System.out.println("List saved successfully to " + currentFilePath.getFileName());
            return true;
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
            return false;
        }
    }

    // --- List Modification Methods ---
    // All modification methods now set hasUnsavedChanges to true

    private static void addItem() {
        System.out.print("Enter item to add to the end of the list: ");
        String item = scanner.nextLine().trim();
        if (!item.isEmpty()) {
            itemList.add(item);
            hasUnsavedChanges = true;
            System.out.println("Item added successfully.");
        } else {
            System.out.println("Item cannot be empty.");
        }
    }

    private static void deleteItem() {
        if (itemList.isEmpty()) {
            System.out.println("The list is empty. Nothing to delete.");
            return;
        }
        printList();
        System.out.print("Enter the index (0, 1, 2...) of the item to delete: ");
        try {
            int index = Integer.parseInt(scanner.nextLine().trim());
            if (index >= 0 && index < itemList.size()) {
                String removedItem = itemList.remove(index);
                hasUnsavedChanges = true;
                System.out.println("Removed: " + removedItem);
            } else {
                System.out.println("Error: Index is out of bounds.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid integer index.");
        }
    }

    private static void insertItem() {
        System.out.print("Enter item to insert: ");
        String item = scanner.nextLine().trim();
        if (item.isEmpty()) {
            System.out.println("Item cannot be empty.");
            return;
        }

        System.out.print("Enter position (index) to insert at: ");
        try {
            int index = Integer.parseInt(scanner.nextLine().trim());
            if (index >= 0 && index <= itemList.size()) {
                itemList.add(index, item);
                hasUnsavedChanges = true;
                System.out.println("Item inserted at index " + index + " successfully.");
            } else {
                System.out.println("Error: Index is out of bounds for insertion.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid integer index.");
        }
    }

    private static void updateItem() {
        if (itemList.isEmpty()) {
            System.out.println("The list is empty. Nothing to update.");
            return;
        }
        printList();
        System.out.print("Enter the index of the item to update: ");
        try {
            int index = Integer.parseInt(scanner.nextLine().trim());
            if (index >= 0 && index < itemList.size()) {
                System.out.print("Enter the new value for the item: ");
                String newItem = scanner.nextLine().trim();
                if (!newItem.isEmpty()) {
                    String oldItem = itemList.set(index, newItem);
                    hasUnsavedChanges = true;
                    System.out.println("Updated item at index " + index + " (Old value: " + oldItem + ", New value: " + newItem + ")");
                } else {
                    System.out.println("Item cannot be empty.");
                }
            } else {
                System.out.println("Error: Index is out of bounds.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid integer index.");
        }
    }

    private static void findItem() {
        if (itemList.isEmpty()) {
            System.out.println("The list is empty. Nothing to find.");
            return;
        }
        System.out.print("Enter the item value to search for: ");
        String searchTerm = scanner.nextLine().trim();

        if (searchTerm.isEmpty()) {
            System.out.println("Search term cannot be empty.");
            return;
        }

        int index = itemList.indexOf(searchTerm);
        if (index != -1) {
            System.out.println("Item '" + searchTerm + "' found at index: " + index);
        } else {
            System.out.println("Item '" + searchTerm + "' not found in the list.");
        }
    }

    private static void printList() {
        System.out.println("\n--- Current List Contents ---");
        if (itemList.isEmpty()) {
            System.out.println("The list is currently empty.");
        } else {
            for (int i = 0; i < itemList.size(); i++) {
                System.out.println("[" + i + "] " + itemList.get(i));
            }
        }
        System.out.println("-----------------------------\n");
    }

    private static boolean quitProgramConfirmation() {
        // Prompt to save before quitting
        return promptToSave();
    }
}
