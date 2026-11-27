import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.InputMismatchException;
import java.util.Scanner;

public class CoffeeShop {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        Menu menu = new Menu();
        int choice = 0;

        System.out.println("  ==========================================");
        System.out.println("        WELCOME TO BREW & BYTE COFFEE");
        System.out.println("      Order and Billing System (Java)");
        System.out.println("  ==========================================");

        do {
            System.out.println("\n  1. Show Menu");
            System.out.println("  2. Add Order");
            System.out.println("  3. View Order");
            System.out.println("  4. Checkout");
            System.out.println("  5. Exit");

            try {
                choice = readInt("  Choose: ");

                switch (choice) {
                    case 1:
                        menu.display();
                        break;
                    case 2:
                        addOrder(menu);
                        break;
                    case 3:
                        viewOrder(menu);
                        break;
                    case 4:
                        checkout(menu);
                        break;
                    case 5:
                        System.out.println("  Thank you for using the system. Goodbye!");
                        break;
                    default:
                        throw new InvalidInputException("Please choose from 1 to 5.");
                }
            } catch (InvalidInputException e) {
                System.out.println("  [ERROR] " + e.getMessage());
            }
        } while (choice != 5);

        sc.close();
    }

    // OBJECTIVE 1 and 2: select an item, then customize it if it is a drink
    static void addOrder(Menu menu) throws InvalidInputException {
        menu.display();
        MenuItem item = menu.selectItem(readInt("  Enter item number: "));
        item.addQuantity(readInt("  Enter quantity: "));

        if (item instanceof Drink) {
            Drink drink = (Drink) item;
            drink.addEspresso(readInt("  Extra espresso shots? (P30 each, 0 = none): "));
            drink.addMilk(readInt("  Extra milk? (P20 each, 0 = none): "));
        }
        System.out.println("  " + item.getName() + " added to the order!");
    }

    static void viewOrder(Menu menu) throws InvalidInputException {
        if (menu.isOrderEmpty()) {
            throw new InvalidInputException("No orders yet.");
        }
        System.out.println("\n  +--------------- YOUR ORDER ---------------+");
        menu.printOrder();
        System.out.println("  +------------------------------------------+");
        System.out.printf("  |  TOTAL:%32s  |%n", String.format("P%.2f", menu.getOrderTotal()));
        System.out.println("  +------------------------------------------+");
    }

    // OBJECTIVE 4: apply discount, accept payment, and print the receipt
    static void checkout(Menu menu) throws InvalidInputException {
        if (menu.isOrderEmpty()) {
            throw new InvalidInputException("No orders yet.");
        }

        Payment payment = new Payment(menu.getOrderTotal());

        // Ask about the UC-Banilad student discount
        boolean done = false;
        while (!done) {
            try {
                System.out.print("\n  Are you a UC-Banilad student? (Y/N): ");
                String answer = sc.next().trim().toUpperCase();

                if (answer.equals("Y")) {
                    System.out.print("  Enter your UC student ID number: ");
                    payment.applyStudentDiscount(sc.next().trim());
                    System.out.println("  10% UC-Banilad student discount applied!");
                } else if (!answer.equals("N")) {
                    throw new InvalidInputException("Please enter Y or N only.");
                }
                done = true;
            } catch (InvalidInputException e) {
                System.out.println("  [ERROR] " + e.getMessage());
            }
        }

        System.out.printf("%n  Subtotal: P%.2f%n", payment.getSubtotal());
        if (payment.hasDiscount()) {
            System.out.printf("  Discount: -P%.2f%n", payment.getDiscount());
        }
        System.out.printf("  Total amount due: P%.2f%n", payment.getTotal());

        // Ask for cash until it is enough
        boolean paid = false;
        while (!paid) {
            try {
                payment.pay(readDouble("  Enter cash: P"));
                paid = true;
            } catch (InvalidInputException e) {
                System.out.println("  [ERROR] " + e.getMessage());
            }
        }

        new Receipt(menu, payment).print();
        menu.clearOrder(); // ready for the next customer
    }

    // Reads a whole number; catches letters or symbols
    static int readInt(String prompt) throws InvalidInputException {
        System.out.print(prompt);
        try {
            return sc.nextInt();
        } catch (InputMismatchException e) {
            sc.nextLine(); // clear the wrong input
            throw new InvalidInputException("Please enter numbers only.");
        }
    }

    // Reads an amount of money; catches letters or symbols
    static double readDouble(String prompt) throws InvalidInputException {
        System.out.print(prompt);
        try {
            return sc.nextDouble();
        } catch (InputMismatchException e) {
            sc.nextLine();
            throw new InvalidInputException("Please enter a valid amount.");
        }
    }
}

class InvalidInputException extends Exception{
    public InvalidInputException(String message){
        super(message);
    }
}

abstract class MenuItem{
    private String name;
    private double price;
    private int quantity = 0;

    public MenuItem(String name, double price){
        this.name = name;
        this.price = price;
    }
    public String getName(){
        return name;
    }
    public double getPrice(){
        return price;
    }
    public int getQuantity(){
        return quantity;
    }
    public void addQuantity(int qty)
            throws InvalidInputException{
        if (qty < 1){
            throw new InvalidInputException("Quantity must be at least 1.");
        }
        quantity += qty;
    }
    public void resetOrder(){
        quantity = 0;
    }
    public double getSubtotal(){
        return price * quantity;
    }
    public abstract String getType();
    public void printOrderLine() {
        if (quantity > 0) {
            System.out.printf("  |  %2d x %-22s P%9.2f  |%n", quantity, name, getSubtotal());
        }
    }
}
class Drink extends MenuItem{
    public static final double ESPRESSO_PRICE = 30;
    public static final double MILK_PRICE = 20;

    private int espressoShots = 0;
    private int extraMilk = 0;

    public Drink(String name, double price) {
        super(name, price);
    }

    @Override
    public String getType() {
        return "Drink";
    }
    public void addEspresso(int shots) throws InvalidInputException{
        if (shots < 0){
            throw new InvalidInputException("Espresso shots cannot be negative.");
        }
        espressoShots += shots;
    }
    public void addMilk(int milk) throws InvalidInputException{
        if (milk < 0){
            throw new InvalidInputException("Extra milk cannot be negative");
        }
        extraMilk += milk;
    }

    @Override
    public double getSubtotal() {
        return (getPrice() * getQuantity()) + (espressoShots * ESPRESSO_PRICE) + (extraMilk * MILK_PRICE);
    }

    @Override
    public void resetOrder() {
        super.resetOrder();
        espressoShots = 0;
        extraMilk = 0;
    }

    @Override
    public void printOrderLine() {
        if (getQuantity() > 0) {
            System.out.printf("  |  %2d x %-22s P%9.2f  |%n", getQuantity(), getName(), getPrice() * getQuantity());
            if (espressoShots > 0) {
                System.out.printf("  |     + %d Espresso Shot%-7s P%9.2f  |%n", espressoShots, espressoShots > 1 ? "s" : "", espressoShots * ESPRESSO_PRICE);
            }
            if (extraMilk > 0) {
                System.out.printf("  |     + %d Extra Milk%-10s P%9.2f  |%n", extraMilk, "", extraMilk * MILK_PRICE);
            }
        }
    }
}
class Food extends MenuItem{
    public Food(String name, double price){
        super(name, price);
    }

    @Override
    public String getType() {
        return "Food";
    }

    @Override
    public double getSubtotal() {
        return getPrice() * getQuantity();
    }

    @Override
    public void printOrderLine() {
        if (getQuantity() > 0) {
            System.out.printf("  |  %2d x %-22s P%9.2f  |%n", getQuantity(), getName(), getSubtotal());
        }
    }
}
class Menu {
    private MenuItem item1 = new Drink("Americano", 90);
    private MenuItem item2 = new Drink("Cafe Latte", 120);
    private MenuItem item3 = new Drink("Cappuccino", 120);
    private MenuItem item4 = new Food("Croissant", 85);
    private MenuItem item5 = new Food("Ensaymada", 65);
    private MenuItem item6 = new Food("Chocolate Cake", 110);

    public void display() {
        System.out.println("\n  +------------------ MENU ------------------+");
        printMenuLine(1, item1);
        printMenuLine(2, item2);
        printMenuLine(3, item3);
        printMenuLine(4, item4);
        printMenuLine(5, item5);
        printMenuLine(6, item6);
        System.out.println("  +--------------- ADD-ONS ------------------+");
        System.out.printf("  |  Espresso Shot (drinks only)   P%7.2f  |%n", Drink.ESPRESSO_PRICE);
        System.out.printf("  |  Extra Milk    (drinks only)   P%7.2f  |%n", Drink.MILK_PRICE);
        System.out.println("  +------------------------------------------+");
        System.out.println("  |  * UC-Banilad students get 10% OFF! *    |");
        System.out.println("  +------------------------------------------+");
    }

    private void printMenuLine(int number, MenuItem item) {
        System.out.printf("  |  %d. %-19s %-6s P%7.2f  |%n",
                number, item.getName(), item.getType(), item.getPrice());
    }

    public MenuItem selectItem(int number) throws InvalidInputException {
        switch (number) {
            case 1: return item1;
            case 2: return item2;
            case 3: return item3;
            case 4: return item4;
            case 5: return item5;
            case 6: return item6;
            default: throw new InvalidInputException("Item number must be from 1 to 6.");
        }
    }

    // POLYMORPHISM: getSubtotal() runs the Drink or Food version automatically
    public double getOrderTotal() {
        return item1.getSubtotal() + item2.getSubtotal() + item3.getSubtotal()
                + item4.getSubtotal() + item5.getSubtotal() + item6.getSubtotal();
    }

    public boolean isOrderEmpty() {
        return getOrderTotal() == 0;
    }

    public void printOrder() {
        item1.printOrderLine();
        item2.printOrderLine();
        item3.printOrderLine();
        item4.printOrderLine();
        item5.printOrderLine();
        item6.printOrderLine();
    }

    public void clearOrder() {
        item1.resetOrder();
        item2.resetOrder();
        item3.resetOrder();
        item4.resetOrder();
        item5.resetOrder();
        item6.resetOrder();
    }
}

// ==================================================================
// OBJECTIVE 4 - BILLING MODULE (Payment)
// ENCAPSULATION: payment details are private and can only be changed
// through methods that check if the values are valid.
// ==================================================================
class Payment {
    private static final double STUDENT_DISCOUNT = 0.10; // 10% for UC-Banilad students

    private double subtotal;
    private double discount = 0;
    private double cash = 0;
    private String studentId = "";

    public Payment(double subtotal) {
        this.subtotal = subtotal;
    }

    public void applyStudentDiscount(String id) throws InvalidInputException {
        if (!id.matches("\\d+")) {
            throw new InvalidInputException("Student ID must contain numbers only.");
        }
        studentId = id;
        discount = subtotal * STUDENT_DISCOUNT;
    }

    public void pay(double amount) throws InvalidInputException {
        if (amount < getTotal()) {
            throw new InvalidInputException("Not enough cash. Please try again.");
        }
        cash = amount;
    }

    public double getSubtotal() { return subtotal; }
    public double getDiscount() { return discount; }
    public double getTotal() { return subtotal - discount; }
    public double getCash() { return cash; }
    public double getChange() { return cash - getTotal(); }
    public String getStudentId() { return studentId; }
    public boolean hasDiscount() { return discount > 0; }
}

// ==================================================================
// OBJECTIVE 4 - BILLING MODULE (Receipt)
// ABSTRACTION: the whole receipt design is hidden inside print().
// ==================================================================
class Receipt {
    private static int nextReceiptNumber = 1001;

    private int receiptNumber;
    private String date;
    private Menu menu;
    private Payment payment;

    public Receipt(Menu menu, Payment payment) {
        this.receiptNumber = nextReceiptNumber++;
        this.date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy  hh:mm a"));
        this.menu = menu;
        this.payment = payment;
    }

    public void print() {
        System.out.println();
        System.out.println("  +==========================================+");
        System.out.println("  |                 ( (                      |");
        System.out.println("  |                  ) )                     |");
        System.out.println("  |               ........                   |");
        System.out.println("  |               |      |]                  |");
        System.out.println("  |               \\      /                   |");
        System.out.println("  |                `----'                    |");
        System.out.println("  |                                          |");
        System.out.println("  |           BREW & BYTE COFFEE             |");
        System.out.println("  |       UC-Banilad, Cebu City, Cebu        |");
        System.out.println("  |           OFFICIAL RECEIPT               |");
        System.out.println("  +==========================================+");
        System.out.printf("  |  Receipt No: %-28d|%n", receiptNumber);
        System.out.printf("  |  Date: %-34s|%n", date);
        System.out.println("  +------------------------------------------+");
        System.out.println("  |  QTY  ITEM                    AMOUNT     |");
        System.out.println("  +------------------------------------------+");
        menu.printOrder();
        System.out.println("  +------------------------------------------+");
        System.out.printf("  |  SUBTOTAL:%29s  |%n", money(payment.getSubtotal()));
        if (payment.hasDiscount()) {
            System.out.printf("  |  UC-Banilad Student (10%%):%13s  |%n", "-" + money(payment.getDiscount()));
            System.out.printf("  |  Student ID: %-28s|%n", payment.getStudentId());
        }
        System.out.println("  +------------------------------------------+");
        System.out.printf("  |  TOTAL:%32s  |%n", money(payment.getTotal()));
        System.out.printf("  |  CASH:%33s  |%n", money(payment.getCash()));
        System.out.printf("  |  CHANGE:%31s  |%n", money(payment.getChange()));
        System.out.println("  +==========================================+");
        System.out.println("  |       * Thank you! Come again! *         |");
        System.out.println("  |        Have a brew-tiful day! :)         |");
        System.out.println("  +==========================================+");
    }

    private String money(double amount) {
        return String.format("P%.2f", amount);
    }
}
