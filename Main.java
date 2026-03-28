package Project;
import java.util.*;
import java.io.*;

//Product Class
class Product {
    int id;
    String name;
    double price;
}

//Linked List Node
class CartNode {
    Product product;
    int quantity;
    CartNode next;
}

//Shopping Cart using Linked List
class ShoppingCart {

    CartNode head;

    CartNode addProduct(Product p, int qty) {

        CartNode newnode = new CartNode();
        newnode.product = p;
        newnode.quantity = qty;
        newnode.next = null;

        if (head == null) {
            head = newnode;
            return newnode;
        }

        CartNode cnode = head;

        while (cnode.next != null) {
            cnode = cnode.next;
        }

        cnode.next = newnode;

        return newnode;
    }

    void displayCart() {

        if (head == null) {
            System.out.println("Cart Empty");
            return;
        }

        System.out.println("\n============== CART ==============");

        System.out.printf("%-15s %-10s %-10s\n",
                "Product", "Qty", "Price");

        System.out.println("----------------------------------");

        CartNode cnode = head;

        while (cnode != null) {

            System.out.printf("%-15s %-10d %-10.2f\n",
                    cnode.product.name,
                    cnode.quantity,
                    cnode.product.price);

            cnode = cnode.next;
        }
    }

    double totalAmount() {

        double total = 0;

        CartNode cnode = head;

        while (cnode != null) {

            total += cnode.product.price * cnode.quantity;

            cnode = cnode.next;
        }

        return total;
    }

    void undoLastProduct(Stack<CartNode> undoStack, Stack<CartNode> redoStack) {

        if (undoStack.isEmpty()) {
            System.out.println("Nothing to undo");
            return;
        }

        CartNode removed = undoStack.pop();
        redoStack.push(removed);

        if (head == removed) {
            head = head.next;
            System.out.println("Last product removed from cart");
            return;
        }

        CartNode cnode = head;

        while (cnode.next != removed) {
            cnode = cnode.next;
        }

        cnode.next = removed.next;

        System.out.println("Last product removed from cart");
    }

    void redoLastProduct(Stack<CartNode> undoStack, Stack<CartNode> redoStack) {

        if (redoStack.isEmpty()) {
            System.out.println("Nothing to redo");
            return;
        }

        CartNode node = redoStack.pop();
        node.next = null;

        if (head == null) {
            head = node;
        } else {

            CartNode cnode = head;

            while (cnode.next != null) {
                cnode = cnode.next;
            }

            cnode.next = node;
        }

        undoStack.push(node);

        System.out.println("Product restored to cart");
    }

    //Modified Method
    void generateBill() {

        if (head == null) {
            System.out.println("Cart Empty");
            return;
        }

        CartNode cnode = head;
        double total = 0;

        try {

            PrintWriter writer = new PrintWriter(new FileWriter("src/bill.txt"));

            System.out.println("\n================ FINAL BILL ==============");
            writer.println("================ FINAL BILL ==============");

            System.out.printf("%-15s %-10s %-10s %-10s\n",
                    "Product", "Qty", "Price", "Subtotal");

            writer.printf("%-15s %-10s %-10s %-10s\n",
                    "Product", "Qty", "Price", "Subtotal");

            System.out.println("------------------------------------------");
            writer.println("------------------------------------------");

            while (cnode != null) {

                double subtotal = cnode.product.price * cnode.quantity;

                System.out.printf("%-15s %-10d %-10.2f %-10.2f\n",
                        cnode.product.name,
                        cnode.quantity,
                        cnode.product.price,
                        subtotal);

                writer.printf("%-15s %-10d %-10.2f %-10.2f\n",
                        cnode.product.name,
                        cnode.quantity,
                        cnode.product.price,
                        subtotal);

                total += subtotal;
                cnode = cnode.next;
            }

            System.out.println("------------------------------------------");
            System.out.println("TOTAL AMOUNT: " + total);

            writer.println("------------------------------------------");
            writer.println("TOTAL AMOUNT: " + total);

            writer.close();

            System.out.println("Bill successfully saved in src/bill.txt");

        } catch (IOException e) {

            System.out.println("Error writing bill file: " + e.getMessage());
        }
    }

}

//Order Class
class Order {
    int orderId;
    double amount;
}

//Queue
class OrderQueue {

    Queue<Order> queue = new LinkedList<>();

    void addOrder(Order o) {
        queue.add(o);
    }

    void processOrder() {

        if (queue.isEmpty()) {
            System.out.println("No Orders");
        } else {

            Order o = queue.poll();

            System.out.println("Processing Order ID: "
                    + o.orderId + " Amount: " + o.amount);
        }
    }
}

public class Main {

    static Product searchProduct(Product products[], int id, int count) {

        for (int i = 0; i < count; i++) {

            if (products[i].id == id)
                return products[i];
        }

        return null;
    }

    static void sortProducts(Product products[], int count) {

        for (int i = 0; i < count - 1; i++) {

            for (int j = 0; j < count - i - 1; j++) {

                if (products[j].price > products[j + 1].price) {

                    Product t = products[j];
                    products[j] = products[j + 1];
                    products[j + 1] = t;
                }
            }
        }
    }

    public static void main(String args[]) {

        Scanner sc = new Scanner(System.in);

        System.out.println("WELCOME TO THE MART");

        Product products[] = new Product[20];
        int count = 0;

        try {

        	BufferedReader br = new BufferedReader(new FileReader("src/Project/products.txt"));
            String line;

            while ((line = br.readLine()) != null) {

                String parts[] = line.split(",");

                Product p = new Product();

                p.id = Integer.parseInt(parts[0]);
                p.name = parts[1];
                p.price = Double.parseDouble(parts[2]);

                products[count] = p;
                count++;
            }

            br.close();

        } catch (Exception e) {

            System.out.println("Error reading file: " + e);
        }

        ShoppingCart cart = new ShoppingCart();
        OrderQueue orderQueue = new OrderQueue();

        Stack<CartNode> undoStack = new Stack<>();
        Stack<CartNode> redoStack = new Stack<>();

        int choice;

        do {

            System.out.println("\n1 View Products");
            System.out.println("2 Add to Cart");
            System.out.println("3 View Cart");
            System.out.println("4 Undo Last Cart Item");
            System.out.println("5 Redo Last Cart Item");
            System.out.println("6 Generate Final Bill");
            System.out.println("7 Process Order");
            System.out.println("8 Exit");

            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1:

                    sortProducts(products, count);

                    System.out.println("\n================ PRODUCT LIST ================");

                    System.out.printf("%-10s %-20s %-10s\n",
                            "ProductID", "ProductName", "Price");

                    System.out.println("----------------------------------------------");

                    for (int i = 0; i < count; i++) {

                        System.out.printf("%-10d %-20s %-10.2f\n",
                                products[i].id,
                                products[i].name,
                                products[i].price);
                    }

                    System.out.println("==============================================");

                    break;

                case 2:

                    System.out.print("Enter Product ID: ");
                    int id = sc.nextInt();

                    Product p = searchProduct(products, id, count);

                    if (p == null) {
                        System.out.println("Product not found");
                    } 
                    else {

                        System.out.print("Enter Quantity: ");
                        int q = sc.nextInt();

                        CartNode node = cart.addProduct(p, q);

                        undoStack.push(node);
                        redoStack.clear();

                        System.out.println("Product added to cart");
                    }

                    break;

                case 3:

                    cart.displayCart();
                    System.out.println("Total = " + cart.totalAmount());

                    break;

                case 4:

                    cart.undoLastProduct(undoStack, redoStack);

                    break;

                case 5:

                    cart.redoLastProduct(undoStack, redoStack);

                    break;

                case 6:
                    System.out.println("Generating bill...");
                    cart.generateBill();
                    break;

                case 7:

                    Order order = new Order();

                    order.orderId = (int) (Math.random() * 1000);
                    order.amount = cart.totalAmount();

                    orderQueue.addOrder(order);
                    orderQueue.processOrder();

                    break;
            }

        } while (choice != 8);
    }
}