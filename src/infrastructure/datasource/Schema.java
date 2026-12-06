package infrastructure.datasource;

/** PostgreSQL кестелерін жасайтын SQL (database/schema.sql файлымен бірдей). CREATE ... IF NOT EXISTS: қайта іске қосу қауіпсіз. */
final class Schema {
    private Schema() {
    }

    static final String[] STATEMENTS = {
        """
        CREATE TABLE IF NOT EXISTS app_users (
            id            SERIAL PRIMARY KEY,
            login         VARCHAR(50)  NOT NULL UNIQUE,
            password_hash VARCHAR(200) NOT NULL,
            full_name     VARCHAR(150) NOT NULL,
            phone         VARCHAR(20)  NOT NULL,
            role          VARCHAR(20)  NOT NULL CHECK (role IN ('CUSTOMER', 'ADMIN'))
        )""",
        """
        CREATE TABLE IF NOT EXISTS restaurant_tables (
            id           SERIAL PRIMARY KEY,
            table_number INT         NOT NULL UNIQUE CHECK (table_number > 0),
            capacity     INT         NOT NULL CHECK (capacity > 0),
            table_type   VARCHAR(20) NOT NULL CHECK (table_type IN ('STANDARD', 'VIP', 'TERRACE')),
            private_room BOOLEAN     NOT NULL DEFAULT FALSE
        )""",
        """
        CREATE TABLE IF NOT EXISTS menu_items (
            id       SERIAL PRIMARY KEY,
            name     VARCHAR(100)  NOT NULL,
            category VARCHAR(50)   NOT NULL,
            price    NUMERIC(10,2) NOT NULL CHECK (price > 0)
        )""",
        """
        CREATE TABLE IF NOT EXISTS reservations (
            id          SERIAL PRIMARY KEY,
            customer_id INT          NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
            table_id    INT          NOT NULL REFERENCES restaurant_tables(id),
            start_time  TIMESTAMP    NOT NULL,
            guests      INT          NOT NULL CHECK (guests > 0),
            comment     VARCHAR(500),
            status      VARCHAR(20)  NOT NULL,
            created_at  TIMESTAMP    NOT NULL
        )""",
        """
        CREATE TABLE IF NOT EXISTS payments (
            id             SERIAL PRIMARY KEY,
            reservation_id INT           NOT NULL UNIQUE REFERENCES reservations(id) ON DELETE CASCADE,
            amount         NUMERIC(10,2) NOT NULL CHECK (amount > 0),
            method         VARCHAR(20)   NOT NULL,
            account_masked VARCHAR(30),
            paid_at        TIMESTAMP     NOT NULL
        )""",
        """
        CREATE TABLE IF NOT EXISTS orders (
            id             SERIAL PRIMARY KEY,
            reservation_id INT       NOT NULL REFERENCES reservations(id) ON DELETE CASCADE,
            created_at     TIMESTAMP NOT NULL
        )""",
        """
        CREATE TABLE IF NOT EXISTS order_items (
            id           SERIAL PRIMARY KEY,
            order_id     INT           NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
            menu_item_id INT           REFERENCES menu_items(id) ON DELETE SET NULL,
            item_name    VARCHAR(100)  NOT NULL,
            category     VARCHAR(50)   NOT NULL,
            unit_price   NUMERIC(10,2) NOT NULL,
            quantity     INT           NOT NULL CHECK (quantity > 0)
        )"""
    };
}
