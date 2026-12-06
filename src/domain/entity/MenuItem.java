package domain.entity;

/** Мәзірдегі бір тағам. OrderItem оған сілтейді (агрегация: тағам тапсырыстан тыс өмір сүре алады). */
public class MenuItem {
    private int id; // 0 = әлі дерекқорға сақталмаған
    private String name;
    private String category;
    private double price;

    public MenuItem(String name, String category, double price) {
        this(0, name, category, price);
    }

    private MenuItem(int id, String name, String category, double price) {
        this.id = id;
        this.name = requireName(name);
        this.category = category == null || category.trim().isEmpty() ? "Басқа" : category.trim();
        this.price = requirePrice(price);
    }

    /** Дерекқордан қалпына келтіру. */
    public static MenuItem restore(int id, String name, String category, double price) {
        return new MenuItem(id, name, category, price);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (this.id != 0 && this.id != id) {
            throw new IllegalStateException("ID бұрыннан берілген.");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireName(name);
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category == null || category.trim().isEmpty() ? "Басқа" : category.trim();
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = requirePrice(price);
    }

    private static String requireName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Тағам атауы бос болмауы тиіс.");
        }
        return name.trim();
    }

    private static double requirePrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Тағам бағасы оң болуы тиіс.");
        }
        return price;
    }

    @Override
    public String toString() {
        return String.format("%d. %-22s (%s) — %.0f тг", id, name, category, price);
    }
}
