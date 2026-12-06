package domain.entity;

/** Әкімші — барлық брондарды, мәзірді және статистиканы басқара алады. */
public class Admin extends User {

    public Admin(String login, String password, String fullName, String phone) {
        super(login, password, fullName, phone);
    }

    public Admin(int id, String login, String passwordHash, String fullName, String phone) {
        super(id, login, passwordHash, fullName, phone);
    }

    @Override
    public String getRole() {
        return "Әкімші";
    }

    @Override
    public String getRoleCode() {
        return "ADMIN";
    }
}
