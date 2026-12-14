import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class StoreApp {

    static class Product {
        private final int id;
        private final String name;
        private final String category;
        private final double price;
        private int stock;

        public Product(int id, String name, String category, double price, int stock) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.stock = stock;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getCategory() { return category; }
        public double getPrice() { return price; }
        public int getStock() { return stock; }

        public void reduceStock(int qty) { this.stock -= qty; }
        public void restoreStock(int qty) { this.stock += qty; }
    }

    static class CartItem {
        private final Product product;
        private int quantity;

        public CartItem(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }

        public Product getProduct() { return product; }
        public int getQuantity() { return quantity; }
        public void addQuantity(int qty) { this.quantity += qty; }
        public double getSubtotal() { return product.getPrice() * quantity; }
    }

    static class OnlineStore {
        private final String storeName;
        private final List<Product> catalog = new ArrayList<>();
        private final List<CartItem> cart = new ArrayList<>();
        private double discountRate = 0.0;
        private String appliedCoupon = null;

        public OnlineStore(String storeName) {
            this.storeName = storeName;
            seedProducts();
        }

        private void seedProducts() {
            catalog.add(new Product(1, "سماعة لاسلكية برو", "إلكترونيات", 89.99, 12));
            catalog.add(new Product(2, "ساعة ذكية رياضية", "إلكترونيات", 129.50, 8));
            catalog.add(new Product(3, "حقيبة ظهر مقاومة للماء", "إكسسوارات", 45.00, 15));
            catalog.add(new Product(4, "مصباح مكتب ذكي LED", "المنزل", 34.75, 10));
            catalog.add(new Product(5, "كوب حراري حافظ للحرارة", "المنزل", 19.99, 25));
        }

        public void printBanner() {
            System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
            System.out.printf("║ %-60s ║%n", centerText("✨ مرحباً بك في متجر " + storeName + " ✨", 60));
            System.out.println("╚══════════════════════════════════════════════════════════════╝");
        }

        public void printMenu() {
            System.out.println("\n┌─────────────────────────── القائمة الرئيسية ───────────────────────────┐");
            System.out.println("│  [1] عرض المنتجات المتاحة                                              │");
            System.out.println("│  [2] إضافة منتج إلى السلة                                              │");
            System.out.println("│  [3] عرض سلة التسوق                                                   │");
            System.out.println("│  [4] إزالة منتج من السلة                                              │");
            System.out.println("│  [5] تطبيق كوبون خصم (جرّب: SAVE15 أو VIP20)                          │");
            System.out.println("│  [6] إتمام الطلب وإصدار الفاتورة                                      │");
            System.out.println("│  [0] خروج                                                             │");
            System.out.println("└────────────────────────────────────────────────────────────────────────┘");
        }

        public void displayCatalog() {
            System.out.println("\n══════════════════════════════ كتالوج المنتجات ══════════════════════════════");
            System.out.printf("%-4s | %-26s | %-14s | %-10s | %-8s%n",
                    "الرقم", "المنتج", "التصنيف", "السعر ($)", "المتوفر");
            System.out.println("───────────────────────────────────────────────────────────────────────────────");
            for (Product p : catalog) {
                String status = p.getStock() > 0 ? String.valueOf(p.getStock()) : "نفد";
                System.out.printf("%-4d | %-26s | %-14s | %10.2f | %-8s%n",
                        p.getId(), p.getName(), p.getCategory(), p.getPrice(), status);
            }
            System.out.println("═══════════════════════════════════════════════════════════════════════════════");
        }

        public Product findProductById(int id) {
            for (Product p : catalog) {
                if (p.getId() == id) return p;
            }
            return null;
        }

        public void addToCart(int productId, int quantity) {
            Product product = findProductById(productId);
            if (product == null) {
                System.out.println("⚠️  رقم المنتج غير موجود.");
                return;
            }
            if (quantity <= 0) {
                System.out.println("⚠️  الكمية يجب أن تكون أكبر من صفر.");
                return;
            }
            if (product.getStock() < quantity) {
                System.out.println("⚠️  الكمية المطلوبة غير متوفرة. المتبقي في المخزون: " + product.getStock());
                return;
            }

            product.reduceStock(quantity);
            for (CartItem item : cart) {
                if (item.getProduct().getId() == productId) {
                    item.addQuantity(quantity);
                    System.out.println("✅ تم تحديث كمية (" + product.getName() + ") في السلة.");
                    return;
                }
            }
            cart.add(new CartItem(product, quantity));
            System.out.println("✅ تمت إضافة (" + product.getName() + " × " + quantity + ") إلى السلة.");
        }

        public void removeFromCart(int productId) {
            for (int i = 0; i < cart.size(); i++) {
                CartItem item = cart.get(i);
                if (item.getProduct().getId() == productId) {
                    item.getProduct().restoreStock(item.getQuantity());
                    cart.remove(i);
                    System.out.println("🗑️  تمت إزالة (" + item.getProduct().getName() + ") من السلة وإرجاع الكمية للمخزون.");
                    return;
                }
            }
            System.out.println("⚠️  هذا المنتج غير موجود في سلة التسوق.");
        }

        public void displayCart() {
            if (cart.isEmpty()) {
                System.out.println("\n🛒 سلة التسوق فارغة حالياً.");
                return;
            }

            System.out.println("\n══════════════════════════════ سلة التسوق ══════════════════════════════════");
            System.out.printf("%-4s | %-26s | %-8s | %-10s | %-11s%n",
                    "رقم", "المنتج", "الكمية", "الإفرادي", "الإجمالي");
            System.out.println("───────────────────────────────────────────────────────────────────────────────");

            double subtotal = 0.0;
            for (CartItem item : cart) {
                double lineTotal = item.getSubtotal();
                subtotal += lineTotal;
                System.out.printf("%-4d | %-26s | %-8d | %10.2f | %11.2f%n",
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getProduct().getPrice(),
                        lineTotal);
            }

            double discountAmount = subtotal * discountRate;
            double finalTotal = subtotal - discountAmount;

            System.out.println("───────────────────────────────────────────────────────────────────────────────");
            System.out.printf("المجموع الفرعي: $%.2f%n", subtotal);
            if (appliedCoupon != null) {
                System.out.printf("الخصم (%s - %.0f%%): -$%.2f%n", appliedCoupon, discountRate * 100, discountAmount);
            }
            System.out.printf("الإجمالي النهائي: $%.2f%n", finalTotal);
            System.out.println("═══════════════════════════════════════════════════════════════════════════════");
        }

        public void applyCoupon(String code) {
            if (code == null) return;
            String normalized = code.trim().toUpperCase(Locale.ROOT);
            switch (normalized) {
                case "SAVE15":
                    discountRate = 0.15;
                    appliedCoupon = "SAVE15";
                    System.out.println("🎉 تم تطبيق كوبون SAVE15 بنجاح! حصلت على خصم 15%.");
                    break;
                case "VIP20":
                    discountRate = 0.20;
                    appliedCoupon = "VIP20";
                    System.out.println("🎉 تم تطبيق كوبون VIP20 بنجاح! حصلت على خصم 20%.");
                    break;
                default:
                    System.out.println("❌ كوبون الخصم غير صالح.");
            }
        }

        public void checkout(String customerName) {
            if (cart.isEmpty()) {
                System.out.println("⚠️  لا يمكنك إتمام الطلب وسلة التسوق فارغة.");
                return;
            }

            double subtotal = 0.0;
            for (CartItem item : cart) {
                subtotal += item.getSubtotal();
            }
            double discountAmount = subtotal * discountRate;
            double total = subtotal - discountAmount;

            System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
            System.out.println("║                    🧾 فاتورة إتمام الطلب                     ║");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");
            System.out.printf("║ العميل: %-52s ║%n", customerName);
            System.out.println("╟──────────────────────────────────────────────────────────────╢");
            for (CartItem item : cart) {
                String line = String.format("%s × %d = $%.2f",
                        item.getProduct().getName(), item.getQuantity(), item.getSubtotal());
                System.out.printf("║ • %-57s ║%n", line);
            }
            System.out.println("╟──────────────────────────────────────────────────────────────╢");
            System.out.printf("║ المجموع الفرعي: $%-42.2f ║%n", subtotal);
            System.out.printf("║ قيمة الخصم:     -$%-41.2f ║%n", discountAmount);
            System.out.printf("║ المبلغ المستحق: $%-42.2f ║%n", total);
            System.out.println("╚══════════════════════════════════════════════════════════════╝");
            System.out.println("✨ شكراً لتسوقك معنا! سيتم تجهيز طلبك قريباً.");

            cart.clear();
            discountRate = 0.0;
            appliedCoupon = null;
        }

        private static String centerText(String text, int width) {
            if (text.length() >= width) return text;
            int leftPadding = (width - text.length()) / 2;
            return " ".repeat(leftPadding) + text;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        OnlineStore store = new OnlineStore("أنيق ستور (Aniq Store)");
        store.printBanner();

        while (true) {
            store.printMenu();
            System.out.print("اختر رقماً من القائمة: ");

            int choice;
            try {
                choice = scanner.nextInt();
                scanner.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("⚠️  الرجاء إدخال رقم صحيح.");
                scanner.nextLine();
                continue;
            }

            switch (choice) {
                case 1 -> store.displayCatalog();
                case 2 -> {
                    store.displayCatalog();
                    System.out.print("أدخل رقم المنتج: ");
                    int id = readIntSafely(scanner);
                    System.out.print("أدخل الكمية المطلوبة: ");
                    int qty = readIntSafely(scanner);
                    store.addToCart(id, qty);
                }
                case 3 -> store.displayCart();
                case 4 -> {
                    store.displayCart();
                    System.out.print("أدخل رقم المنتج لإزالته من السلة: ");
                    int id = readIntSafely(scanner);
                    store.removeFromCart(id);
                }
                case 5 -> {
                    System.out.print("أدخل رمز كوبون الخصم: ");
                    String code = scanner.nextLine();
                    store.applyCoupon(code);
                }
                case 6 -> {
                    store.displayCart();
                    System.out.print("أدخل اسمك الكامل لتأكيد الطلب: ");
                    String name = scanner.nextLine().trim();
                    if (name.isEmpty()) name = "عميل مميز";
                    store.checkout(name);
                }
                case 0 -> {
                    System.out.println("\n👋 إلى اللقاء! نتمنى رؤيتك مجدداً.");
                    scanner.close();
                    return;
                }
                default -> System.out.println("⚠️  خيار غير موجود، حاول مرة أخرى.");
            }
        }
    }

    private static int readIntSafely(Scanner scanner) {
        try {
            int val = scanner.nextInt();
            scanner.nextLine();
            return val;
        } catch (InputMismatchException e) {
            scanner.nextLine();
            return -1;
        }
    }
}