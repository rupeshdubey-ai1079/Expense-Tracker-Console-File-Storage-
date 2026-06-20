import java.util.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

class Expense {
    private int id;
    private String category;
    private double amount;
    private String description;
    private String date;
    
    public Expense(int id, String category, double amount, String description, String date) {
        this.id = id;
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.date = date;
    }
    
    public int getId() { return id; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
    
    @Override
    public String toString() {
        return String.format("\n[ID: %d] 📅 %s\n💰 Amount: ₹%.2f\n🏷️  Category: %s\n📝 Description: %s",
                           id, date, amount, category, description);
    }
    
    public String toFileString() {
        return id + "," + category + "," + amount + "," + description + "," + date;
    }
    
    public static Expense fromFileString(String line) {
        String[] parts = line.split(",");
        return new Expense(
            Integer.parseInt(parts[0]),
            parts[1],
            Double.parseDouble(parts[2]),
            parts[3],
            parts[4]
        );
    }
}

class ExpenseTracker {
    private ArrayList<Expense> expenses;
    private Scanner scanner;
    private int expenseIdCounter;
    private final String DATA_FILE = "expenses.txt";
    
    public ExpenseTracker() {
        expenses = new ArrayList<>();
        scanner = new Scanner(System.in);
        expenseIdCounter = 1;
        loadExpensesFromFile();
    }
    
    private void loadExpensesFromFile() {
        try {
            File file = new File(DATA_FILE);
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line;
                while ((line = reader.readLine()) != null) {
                    Expense expense = Expense.fromFileString(line);
                    expenses.add(expense);
                    if (expense.getId() >= expenseIdCounter) {
                        expenseIdCounter = expense.getId() + 1;
                    }
                }
                reader.close();
                System.out.println("✓ Data loaded successfully!\n");
            }
        } catch (IOException e) {
            System.out.println("No previous data found. Starting fresh!\n");
        }
    }
    
    private void saveExpensesToFile() {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE));
            for (Expense expense : expenses) {
                writer.write(expense.toFileString());
                writer.newLine();
            }
            writer.close();
        } catch (IOException e) {
            System.out.println("❌ Error saving data!");
        }
    }
    
    public void addExpense() {
        System.out.println("\n========== Add New Expense ==========");
        
        System.out.println("Categories: Food, Transport, Shopping, Bills, Health, Entertainment, Other");
        System.out.print("🏷️  Enter Category: ");
        String category = scanner.nextLine();
        
        System.out.print("💰 Enter Amount: ₹");
        double amount = scanner.nextDouble();
        scanner.nextLine();
        
        System.out.print("📝 Enter Description: ");
        String description = scanner.nextLine();
        
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        
        expenses.add(new Expense(expenseIdCounter++, category, amount, description, date));
        saveExpensesToFile();
        
        System.out.println("✓ Expense added successfully!\n");
    }
    
    public void viewAllExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("\n📭 No expenses recorded!\n");
            return;
        }
        
        System.out.println("\n========== All Expenses ==========");
        for (Expense expense : expenses) {
            System.out.println(expense);
            System.out.println("----------------------------------");
        }
        System.out.printf("\n💵 Total Expenses: ₹%.2f\n\n", calculateTotal());
    }
    
    public void viewByCategory() {
        System.out.print("\n🏷️  Enter Category: ");
        String category = scanner.nextLine();
        
        System.out.println("\n========== " + category + " Expenses ==========");
        double categoryTotal = 0;
        boolean found = false;
        
        for (Expense expense : expenses) {
            if (expense.getCategory().equalsIgnoreCase(category)) {
                System.out.println(expense);
                System.out.println("----------------------------------");
                categoryTotal += expense.getAmount();
                found = true;
            }
        }
        
        if (found) {
            System.out.printf("\n💵 Total for %s: ₹%.2f\n\n", category, categoryTotal);
        } else {
            System.out.println("❌ No expenses found in this category!\n");
        }
    }
    
    public void viewByDate() {
        System.out.print("\n📅 Enter Date (DD-MM-YYYY): ");
        String date = scanner.nextLine();
        
        System.out.println("\n========== Expenses on " + date + " ==========");
        double dateTotal = 0;
        boolean found = false;
        
        for (Expense expense : expenses) {
            if (expense.getDate().equals(date)) {
                System.out.println(expense);
                System.out.println("----------------------------------");
                dateTotal += expense.getAmount();
                found = true;
            }
        }
        
        if (found) {
            System.out.printf("\n💵 Total for %s: ₹%.2f\n\n", date, dateTotal);
        } else {
            System.out.println("❌ No expenses found on this date!\n");
        }
    }
    
    public void deleteExpense() {
        System.out.print("\n🗑️  Enter Expense ID to delete: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        
        boolean removed = expenses.removeIf(expense -> expense.getId() == id);
        
        if (removed) {
            saveExpensesToFile();
            System.out.println("✓ Expense deleted successfully!\n");
        } else {
            System.out.println("❌ Expense not found!\n");
        }
    }
    
    public void showSummary() {
        if (expenses.isEmpty()) {
            System.out.println("\n📭 No data available!\n");
            return;
        }
        
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║       📊 Expense Summary           ║");
        System.out.println("╚════════════════════════════════════╝");
        
        // Total expenses
        double total = calculateTotal();
        System.out.printf("💵 Total Expenses: ₹%.2f\n", total);
        System.out.printf("📝 Total Transactions: %d\n\n", expenses.size());
        
        // Category-wise breakdown
        Map<String, Double> categoryMap = new HashMap<>();
        for (Expense expense : expenses) {
            String cat = expense.getCategory();
            categoryMap.put(cat, categoryMap.getOrDefault(cat, 0.0) + expense.getAmount());
        }
        
        System.out.println("Category-wise Breakdown:");
        System.out.println("------------------------");
        for (Map.Entry<String, Double> entry : categoryMap.entrySet()) {
            double percentage = (entry.getValue() / total) * 100;
            System.out.printf("%-15s: ₹%.2f (%.1f%%)\n", 
                            entry.getKey(), entry.getValue(), percentage);
        }
        
        // Highest expense
        Expense maxExpense = expenses.stream()
            .max(Comparator.comparingDouble(Expense::getAmount))
            .orElse(null);
        
        if (maxExpense != null) {
            System.out.println("\n🔝 Highest Expense:");
            System.out.println(maxExpense);
        }
        
        System.out.println("\n");
    }
    
    public void setBudget() {
        System.out.print("\n💰 Enter Monthly Budget: ₹");
        double budget = scanner.nextDouble();
        scanner.nextLine();
        
        double currentTotal = calculateTotal();
        double remaining = budget - currentTotal;
        
        System.out.println("\n========== Budget Analysis ==========");
        System.out.printf("💵 Budget: ₹%.2f\n", budget);
        System.out.printf("💸 Spent: ₹%.2f\n", currentTotal);
        
        if (remaining >= 0) {
            System.out.printf("✅ Remaining: ₹%.2f\n", remaining);
            System.out.printf("📊 Used: %.1f%%\n\n", (currentTotal/budget)*100);
        } else {
            System.out.printf("❌ Over Budget by: ₹%.2f\n", Math.abs(remaining));
            System.out.printf("📊 Exceeded by: %.1f%%\n\n", Math.abs((remaining/budget)*100));
        }
    }
    
    private double calculateTotal() {
        return expenses.stream()
                      .mapToDouble(Expense::getAmount)
                      .sum();
    }
    
    public void searchExpense() {
        System.out.print("\n🔍 Enter keyword to search: ");
        String keyword = scanner.nextLine().toLowerCase();
        
        System.out.println("\n========== Search Results ==========");
        boolean found = false;
        
        for (Expense expense : expenses) {
            if (expense.toString().toLowerCase().contains(keyword)) {
                System.out.println(expense);
                System.out.println("----------------------------------");
                found = true;
            }
        }
        
        if (!found) {
            System.out.println("❌ No matching expenses found!\n");
        }
    }
    
    public void showMenu() {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║   💰 Expense Tracker System        ║");
        System.out.println("╚════════════════════════════════════╝\n");
        
        while (true) {
            System.out.println("========== Main Menu ==========");
            System.out.println("1. ➕ Add Expense");
            System.out.println("2. 📋 View All Expenses");
            System.out.println("3. 🏷️  View by Category");
            System.out.println("4. 📅 View by Date");
            System.out.println("5. 🗑️  Delete Expense");
            System.out.println("6. 📊 View Summary");
            System.out.println("7. 💰 Budget Analysis");
            System.out.println("8. 🔍 Search Expense");
            System.out.println("9. 🚪 Exit");
            System.out.print("\nChoose option: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1: addExpense(); break;
                case 2: viewAllExpenses(); break;
                case 3: viewByCategory(); break;
                case 4: viewByDate(); break;
                case 5: deleteExpense(); break;
                case 6: showSummary(); break;
                case 7: setBudget(); break;
                case 8: searchExpense(); break;
                case 9:
                    System.out.println("\n👋 Thank you for using Expense Tracker!");
                    System.out.println("💾 All data saved automatically!\n");
                    return;
                default:
                    System.out.println("❌ Invalid option!\n");
            }
        }
    }
}

public class ExpenseTrackerMain {
    public static void main(String[] args) {
        ExpenseTracker tracker = new ExpenseTracker();
        tracker.showMenu();
    }
}