package se.ifmo.ru.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import se.ifmo.ru.model.*;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class CollectionManager {
    private static final Logger logger = LoggerFactory.getLogger(CollectionManager.class);

    public static class CollectionItem {
        private final int id;
        private final String key;
        private final HumanBeing humanBeing;
        private final int ownerId;

        public CollectionItem(int id, String key, HumanBeing humanBeing, int ownerId) {
            this.id = id;
            this.key = key;
            this.humanBeing = humanBeing;
            this.ownerId = ownerId;
        }

        public int getId() {
            return id;
        }

        public String getKey() {
            return key;
        }

        public HumanBeing getHumanBeing() {
            return humanBeing;
        }

        public int getOwnerId() {
            return ownerId;
        }
    }


    public static Map<String, HumanBeing> loadCollection() {
        Map<String, HumanBeing> collection = new HashMap<>();

        try (Connection connection = DatabaseManager.getConnection()) {
            String sql = "SELECT id, key_name, name, coordinates_x, coordinates_y, creation_date, " +
                    "impact_speed, weapon_type, mood, car_cool, minutes_of_waiting, owner_id " +
                    "FROM collection ORDER BY id";

            try (PreparedStatement stmt = connection.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    String key = rs.getString("key_name");
                    HumanBeing humanBeing = createHumanBeingFromResultSet(rs);
                    collection.put(key, humanBeing);
                }
            }

            logger.info("Collection loaded from database: {} items", collection.size());
        } catch (SQLException e) {
            logger.error("Error loading collection from database", e);
            throw new RuntimeException("Failed to load collection", e);
        }

        return collection;
    }

    public static boolean addItem(String key, HumanBeing humanBeing, int ownerId) {
        try (Connection connection = DatabaseManager.getConnection()) {
            String sql = "INSERT INTO collection (key_name, name, coordinates_x, coordinates_y, " +
                    "creation_date, impact_speed, weapon_type, mood, car_cool, minutes_of_waiting, owner_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, key);
                stmt.setString(2, humanBeing.getName());
                stmt.setInt(3, humanBeing.getCoordinates().getX());
                stmt.setDouble(4, humanBeing.getCoordinates().getY());
                stmt.setTimestamp(5, Timestamp.valueOf(humanBeing.getCreationDate().atStartOfDay()));
                stmt.setInt(6, humanBeing.getImpactSpeed() != null ? humanBeing.getImpactSpeed() : 0);
                stmt.setString(7, humanBeing.getWeaponType() != null ? humanBeing.getWeaponType().name() : null);
                stmt.setString(8, humanBeing.getMood() != null ? humanBeing.getMood().name() : null);
                stmt.setBoolean(9, humanBeing.getCar() != null ? humanBeing.getCar().getCool() : false);
                stmt.setInt(10, humanBeing.getMinutesOfWaiting() != null ? humanBeing.getMinutesOfWaiting() : 0);
                stmt.setInt(11, ownerId);

                stmt.executeUpdate();
                logger.info("Item added to database: key={}, owner={}", key, ownerId);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error adding item to database: key={}, error={}", key, e.getMessage());
            return false;
        }
    }

    public static boolean updateItem(String key, HumanBeing humanBeing, int ownerId) {
        try (Connection connection = DatabaseManager.getConnection()) {
            String sql = "UPDATE collection SET name=?, coordinates_x=?, coordinates_y=?, " +
                    "creation_date=?, impact_speed=?, weapon_type=?, mood=?, car_cool=?, minutes_of_waiting=? " +
                    "WHERE key_name=? AND owner_id=?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, humanBeing.getName());
                stmt.setInt(2, humanBeing.getCoordinates().getX());
                stmt.setDouble(3, humanBeing.getCoordinates().getY());
                stmt.setTimestamp(4, Timestamp.valueOf(humanBeing.getCreationDate().atStartOfDay()));
                stmt.setInt(5, humanBeing.getImpactSpeed() != null ? humanBeing.getImpactSpeed() : 0);
                stmt.setString(6, humanBeing.getWeaponType() != null ? humanBeing.getWeaponType().name() : null);
                stmt.setString(7, humanBeing.getMood() != null ? humanBeing.getMood().name() : null);
                stmt.setBoolean(8, humanBeing.getCar() != null ? humanBeing.getCar().getCool() : false);
                stmt.setInt(9, humanBeing.getMinutesOfWaiting() != null ? humanBeing.getMinutesOfWaiting() : 0);
                stmt.setString(10, key);
                stmt.setInt(11, ownerId);

                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    logger.info("Item updated in database: key={}, owner={}", key, ownerId);
                    return true;
                } else {
                    logger.warn("Item not found or not owned by user: key={}, owner={}", key, ownerId);
                    return false;
                }
            }
        } catch (SQLException e) {
            logger.error("Error updating item in database: key={}", key, e);
            return false;
        }
    }

    public static boolean removeItem(String key, int ownerId) {
        try (Connection connection = DatabaseManager.getConnection()) {
            String sql = "DELETE FROM collection WHERE key_name=? AND owner_id=?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, key);
                stmt.setInt(2, ownerId);

                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    logger.info("Item removed from database: key={}, owner={}", key, ownerId);
                    return true;
                } else {
                    logger.warn("Item not found or not owned by user: key={}, owner={}", key, ownerId);
                    return false;
                }
            }
        } catch (SQLException e) {
            logger.error("Error removing item from database: key={}", key, e);
            return false;
        }
    }

    public static boolean clearUserItems(int ownerId) {
        try (Connection connection = DatabaseManager.getConnection()) {
            String sql = "DELETE FROM collection WHERE owner_id=?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, ownerId);

                int rowsAffected = stmt.executeUpdate();
                logger.info("Cleared {} items for user: {}", rowsAffected, ownerId);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error clearing items for user: {}", ownerId, e);
            return false;
        }
    }

    public static boolean isItemOwnedBy(String key, int ownerId) {
        try (Connection connection = DatabaseManager.getConnection()) {
            String sql = "SELECT COUNT(*) FROM collection WHERE key_name=? AND owner_id=?";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, key);
                stmt.setInt(2, ownerId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error checking item ownership: key={}, owner={}", key, ownerId, e);
        }
        return false;
    }

    private static HumanBeing createHumanBeingFromResultSet(ResultSet rs) throws SQLException {
        Coordinates coordinates = new Coordinates(
                rs.getInt("coordinates_x"),
                rs.getDouble("coordinates_y")
        );

        Car car = new Car(rs.getBoolean("car_cool"));

        WeaponType weaponType = null;
        String weaponTypeStr = rs.getString("weapon_type");
        if (weaponTypeStr != null) {
            try {
                weaponType = WeaponType.valueOf(weaponTypeStr);
            } catch (IllegalArgumentException e) {
                logger.warn("Invalid weapon type in database: {}", weaponTypeStr);
            }
        }

        Mood mood = null;
        String moodStr = rs.getString("mood");
        if (moodStr != null) {
            try {
                mood = Mood.valueOf(moodStr);
            } catch (IllegalArgumentException e) {
                logger.warn("Invalid mood in database: {}", moodStr);
            }
        }

        return new HumanBeing(
                null, // id будет сгенерирован автоматически
                rs.getString("name"),
                coordinates,
                rs.getTimestamp("creation_date").toLocalDateTime().toLocalDate(),
                true, // realHero
                false, // hasToothpick
                rs.getInt("impact_speed"),
                rs.getInt("minutes_of_waiting"),
                weaponType,
                mood,
                car
        );
    }
}
