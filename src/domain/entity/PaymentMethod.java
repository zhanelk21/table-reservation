package domain.entity;

/** Төлем тәсілі және оның деректер форматы. */
public enum PaymentMethod {
    CARD("Банк картасы", "\\d{16}", "16 таңбалы карта нөмірі"),
    KASPI("Kaspi.kz", "\\d{10}", "10 таңбалы телефон нөмірі (+7-сіз)");

    private final String label;
    private final String pattern;
    private final String hint;

    PaymentMethod(String label, String pattern, String hint) {
        this.label = label;
        this.pattern = pattern;
        this.hint = hint;
    }

    public String getLabel() {
        return label;
    }

    public String getPattern() {
        return pattern;
    }

    public String getHint() {
        return hint;
    }

    @Override
    public String toString() {
        return label; // ComboBox-та әдемі көрінуі үшін
    }
}
