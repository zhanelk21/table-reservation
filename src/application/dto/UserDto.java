package application.dto;

/** Пайдаланушы туралы деректер интерфейске берілетін түрде (құпиясөз хэші жоқ). */
public record UserDto(int id, String login, String fullName, String phone, String roleLabel, boolean admin) {
}
