import java.util.*;

interface HasId {
    String getId();
}

class Product implements HasId, Comparable<Product> {
    String sku;
    String name;
    String category;
    int stock;

    Product(String sku, String name, String category, int stock) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.stock = stock;
    }

    public String getId() {
        return sku;
    }

    // category, then stock descending, then name
    public int compareTo(Product p) {
        int result = category.compareTo(p.category);

        if (result == 0) {
            result = Integer.compare(p.stock, stock);
        }

        if (result == 0) {
            result = name.compareTo(p.name);
        }

        return result;
    }

    public String toString() {
        return sku + " - " + name + " - " + category + " - Stock: " + stock;
    }
}

class Supplier implements HasId {
    String supplierId;
    String name;

    Supplier(String supplierId, String name) {
        this.supplierId = supplierId;
        this.name = name;
    }

    public String getId() {
        return supplierId;
    }

    public String toString() {
        return supplierId + " - " + name;
    }
}

class Repository<T extends HasId> {
    HashMap<String, T> data = new HashMap<>();

    void add(T item) {
        data.put(item.getId(), item);
    }

    T find(String id) {
        return data.get(id);
    }

    void remove(String id) {
        data.remove(id);
    }

    void display() {
        for (T item : data.values()) {
            System.out.println(item);
        }
    }
}

public class Main {

    static final int LOW_STOCK_LIMIT = 10;
    static final int LOG_SIZE = 10;

    static HashMap<String, Product> inventory = new HashMap<>();
    static ArrayDeque<String> movements = new ArrayDeque<>();

    static void addProduct(Product p) {
        inventory.put(p.sku, p);
        System.out.println("Product added: " + p.name);
        addMovement(p.sku + " added with stock " + p.stock);
    }

    static void updateStock(String sku, int newStock) {
        Product p = inventory.get(sku);

        if (p != null) {
            int old = p.stock;
            p.stock = newStock;
            System.out.println("Stock updated: " + p.name + " (" + old + " -> " + newStock + ")");
            addMovement(sku + " stock " + old + " -> " + newStock);
        } else {
            System.out.println("Product not found: " + sku);
        }
    }

    static void removeProduct(String sku) {
        Product p = inventory.remove(sku);

        if (p != null) {
            System.out.println("Product removed: " + p.name);
            addMovement(sku + " removed");
        } else {
            System.out.println("Product not found: " + sku);
        }
    }

    static void lowStock() {
        System.out.println("\nLow Stock Products (below " + LOW_STOCK_LIMIT + "):");
        boolean found = false;

        for (Product p : inventory.values()) {
            if (p.stock < LOW_STOCK_LIMIT) {
                System.out.println(p);
                found = true;
            }
        }

        if (!found) {
            System.out.println("None");
        }
    }

    static void addMovement(String movement) {
        movements.addFirst(movement);

        if (movements.size() > LOG_SIZE) {
            movements.removeLast();
        }
    }

    static void printList(String title, List<Product> list) {
        System.out.println("\n" + title);
        for (Product p : list) {
            System.out.println(p);
        }
    }

    public static void main(String[] args) {

        // TASK 1: HashMap
        System.out.println("TASK 1: INVENTORY");

        addProduct(new Product("P101", "Laptop", "Electronics", 20));
        addProduct(new Product("P102", "Mouse", "Electronics", 5));
        addProduct(new Product("P103", "Chair", "Furniture", 15));
        addProduct(new Product("P104", "Table", "Furniture", 8));
        addProduct(new Product("P105", "Keyboard", "Electronics", 20));
        addProduct(new Product("P106", "Desk Lamp", "Furniture", 15));

        updateStock("P102", 12);
        updateStock("P104", 6);
        updateStock("P999", 10);
        removeProduct("P106");
        removeProduct("P999");

        lowStock();

        // TASK 2: Comparable and Comparator
        System.out.println("\nTASK 2: SORTING");

        List<Product> products = new ArrayList<>(inventory.values());

        Collections.sort(products);
        printList("Natural Order (category, stock descending, name):", products);

        products.sort((a, b) -> Integer.compare(b.stock, a.stock));
        printList("Stock Descending:", products);

        products.sort((a, b) -> a.name.compareTo(b.name));
        printList("Name Order:", products);

        products.sort(Comparator.comparingInt((Product p) -> p.stock).thenComparing(p -> p.name));
        printList("Lowest Stock First (reorder view):", products);

        // TASK 3: ArrayDeque
        System.out.println("\nTASK 3: RECENT MOVEMENTS");

        System.out.println("Log so far (" + movements.size() + " entries, latest first):");
        for (String m : movements) {
            System.out.println(m);
        }

        updateStock("P101", 25);
        updateStock("P102", 30);
        updateStock("P104", 40);
        updateStock("P103", 9);
        updateStock("P105", 18);

        System.out.println("\nAfter more movements, only the last " + LOG_SIZE + " are kept:");
        for (String m : movements) {
            System.out.println(m);
        }

        // TASK 4: Generic Repository
        System.out.println("\nTASK 4: GENERIC REPOSITORY");

        Repository<Product> productRepo = new Repository<>();

        productRepo.add(new Product("P201", "Monitor", "Electronics", 14));
        productRepo.add(new Product("P202", "Bookshelf", "Furniture", 7));

        System.out.println("Products:");
        productRepo.display();

        Repository<Supplier> supplierRepo = new Repository<>();

        supplierRepo.add(new Supplier("S101", "ABC Suppliers"));
        supplierRepo.add(new Supplier("S102", "XYZ Suppliers"));

        System.out.println("\nSuppliers:");
        supplierRepo.display();

        System.out.println("\nFind P201: " + productRepo.find("P201"));
        System.out.println("Find S102: " + supplierRepo.find("S102"));

        productRepo.remove("P202");
        System.out.println("After removing P202, find P202: " + productRepo.find("P202"));

        // TASK 5: Autoboxing and Integer Cache
        System.out.println("\nTASK 5: AUTOBOXING");

        int number = 100;
        Integer obj = number;
        int back = obj;

        System.out.println("Autoboxing: " + obj);
        System.out.println("Unboxing: " + back);

        Integer a = 100;
        Integer b = 100;

        System.out.println("\n100 == 100: " + (a == b));
        System.out.println("100 equals 100: " + a.equals(b));

        Integer x = 200;
        Integer y = 200;

        System.out.println("200 == 200: " + (x == y));
        System.out.println("200 equals 200: " + x.equals(y));

        Integer c = 127;
        Integer d = 127;
        Integer e = 128;
        Integer f = 128;

        System.out.println("127 == 127: " + (c == d));
        System.out.println("128 == 128: " + (e == f));

        HashMap<String, Integer> stockMap = new HashMap<>();
        stockMap.put("P101", 500);
        stockMap.put("P107", 500);

        System.out.println("Same stock using ==     : " + (stockMap.get("P101") == stockMap.get("P107")));
        System.out.println("Same stock using equals : " + stockMap.get("P101").equals(stockMap.get("P107")));
    }
}
