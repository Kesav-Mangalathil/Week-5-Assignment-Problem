import java.time.LocalDateTime;
import java.util.Arrays;

final class Product {
    private final String productId;
    private final String name;
    private final String category;
    private final String manufacturer;
    private final double basePrice;
    private final double weight;
    private final String[] features;
    private final String[][] specifications; // simple key-value pairs

    private Product(String id, String name, String category, String manufacturer,
                    double basePrice, double weight, String[] features, String[][] specs) {
        this.productId = id;
        this.name = name;
        this.category = category;
        this.manufacturer = manufacturer;
        this.basePrice = basePrice;
        this.weight = weight;
        this.features = Arrays.copyOf(features, features.length);
        this.specifications = copy2DArray(specs);
    }

    private String[][] copy2DArray(String[][] arr) {
        String[][] copy = new String[arr.length][];
        for (int i = 0; i < arr.length; i++) {
            copy[i] = Arrays.copyOf(arr[i], arr[i].length);
        }
        return copy;
    }

    public static Product createElectronics(String name, double price, String manufacturer) {
        return new Product("E" + System.nanoTime(), name, "Electronics", manufacturer,
                price, 1.5, new String[]{"Warranty: 1 year"}, new String[][]{{"Voltage", "220V"}});
    }

    public static Product createClothing(String name, double price, String manufacturer) {
        return new Product("C" + System.nanoTime(), name, "Clothing", manufacturer,
                price, 0.5, new String[]{"Fabric: Cotton"}, new String[][]{{"Size", "M"}});
    }

    public static Product createBooks(String name, double price, String manufacturer) {
        return new Product("B" + System.nanoTime(), name, "Books", manufacturer,
                price, 0.3, new String[]{"Paperback"}, new String[][]{{"Pages", "200"}});
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getBasePrice() { return basePrice; }
    public String[] getFeatures() { return Arrays.copyOf(features, features.length); }

    public final double calculateTax(String region) {
        if (region.equalsIgnoreCase("US")) return basePrice * 0.07;
        return basePrice * 0.05;
    }

    @Override
    public String toString() {
        return name + " (" + category + ") $" + basePrice;
    }
}

class Customer {
    private final String customerId;
    private final String email;
    private final String accountCreationDate;
    private String name;
    private String phoneNumber;
    private String preferredLanguage;

    public Customer(String email) {
        this(email, "Guest", "N/A", "English");
    }

    public Customer(String email, String name, String phone, String lang) {
        this.customerId = "CUST" + System.nanoTime();
        this.email = email;
        this.accountCreationDate = LocalDateTime.now().toString();
        this.name = name;
        this.phoneNumber = phone;
        this.preferredLanguage = lang;
    }

    String getCreditRating() { return "GOOD"; } // package-private

    public String getPublicProfile() {
        return "Customer: " + name + " (" + preferredLanguage + ")";
    }

    @Override
    public String toString() {
        return "Customer[" + name + ", email=" + email + "]";
    }
}

class ShoppingCart {
    private final String cartId;
    private final String customerId;
    private final Object[] items;
    private final int[] quantities;
    private int itemCount;
    private double totalAmount;

    public ShoppingCart(String customerId) {
        this.cartId = "CART" + System.nanoTime();
        this.customerId = customerId;
        this.items = new Object[10];
        this.quantities = new int[10];
        this.itemCount = 0;
        this.totalAmount = 0;
    }

    public boolean addItem(Object product, int quantity) {
        if (product instanceof Product && itemCount < items.length) {
            items[itemCount] = product;
            quantities[itemCount] = quantity;
            totalAmount += ((Product) product).getBasePrice() * quantity;
            itemCount++;
            return true;
        }
        return false;
    }

    private double calculateDiscount() {
        if (itemCount >= 3) return totalAmount * 0.1;
        return 0;
    }

    String getCartSummary() {
        return "Items: " + itemCount + ", Total: $" + (totalAmount - calculateDiscount());
    }
}

class Order {
    private final String orderId;
    private final LocalDateTime orderTime;

    public Order() {
        this.orderId = "ORD" + System.nanoTime();
        this.orderTime = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Order[" + orderId + " at " + orderTime + "]";
    }
}

class PaymentProcessor {
    private final String processorId;
    private final String securityKey;

    public PaymentProcessor(String id, String key) {
        this.processorId = id;
        this.securityKey = key;
    }

    public boolean processPayment(double amount) {
        System.out.println("Processing payment of $" + amount + " using " + processorId);
        return true;
    }
}

class ShippingCalculator {
    private final String[][] shippingRates;

    public ShippingCalculator(String[][] rates) {
        this.shippingRates = rates;
    }

    public double calculate(String region) {
        for (String[] rate : shippingRates) {
            if (rate[0].equalsIgnoreCase(region)) return Double.parseDouble(rate[1]);
        }
        return 5.0;
    }
}

final class ECommerceSystem {
    public static boolean processOrder(Object order, Object customer) {
        if (order instanceof Order && customer instanceof Customer) {
            System.out.println("Order processed for " + ((Customer) customer).getPublicProfile());
            return true;
        }
        return false;
    }

    public static void manageInventory() {
        System.out.println("Inventory check completed.");
    }
}

public class ECommerceSystem_Main {
    public static void main(String[] args) {
        Product phone = Product.createElectronics("Smartphone", 699.0, "TechCorp");
        Product shirt = Product.createClothing("T-Shirt", 29.0, "FashionHub");
        Product book = Product.createBooks("Java Basics", 19.0, "BookHouse");

        Customer guest = new Customer("guest@mail.com");
        Customer registered = new Customer("john@mail.com", "John Doe", "1234567890", "English");

        ShoppingCart cart = new ShoppingCart("CUST1");
        cart.addItem(phone, 1);
        cart.addItem(shirt, 2);
        cart.addItem(book, 1);

        System.out.println(cart.getCartSummary());

        Order order = new Order();
        PaymentProcessor payment = new PaymentProcessor("PayX", "KEY123");
        payment.processPayment(750.0);

        ShippingCalculator shipping = new ShippingCalculator(
                new String[][]{{"US", "10.0"}, {"EU", "15.0"}}
        );
        System.out.println("Shipping Cost: $" + shipping.calculate("US"));

        ECommerceSystem.processOrder(order, registered);
    }
}

