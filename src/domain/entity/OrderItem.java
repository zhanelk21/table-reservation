package domain.entity;

/**
 * Тапсырыстың бір жолы. КОМПОЗИЦИЯ: тек Order ішінде жасалады (package-private конструктор).
 */
public class OrderItem {
    private final MenuItem menuItem;
    private final int quantity;

    OrderItem(MenuItem menuItem, int quantity) {
        this.menuItem = menuItem;
        this.quantity = quantity;
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getSubtotal() {
        return menuItem.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return String.format("   - %s x%d = %.0f тг", menuItem.getName(), quantity, getSubtotal());
    }
}
