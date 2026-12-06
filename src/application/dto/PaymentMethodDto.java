package application.dto;

/** Төлем тәсілі (комбобоксқа арналған): code = PaymentMethod.name(). */
public record PaymentMethodDto(String code, String label, String hint) {

    @Override
    public String toString() {
        return label; // ComboBox-та әдемі көрінуі үшін
    }
}
