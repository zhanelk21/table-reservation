package application.dto;

/** Үстел туралы интерфейске қажетті деректер. */
public record TableDto(int id, int number, String typeName, int capacity, double deposit, String description) {
}
