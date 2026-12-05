package com.example;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class database {
    private String url = "jdbc:jtds:sqlserver://./forgame;instance=LOCALDB#A3DAE6E7;namedPipe=true";
    private String user = "forjava";
    private String password = "1234511";
    private Connection conn = null;

    public database() {
        try {
            conn = DriverManager.getConnection(url, user, password);
            String sql = "CREATE TABLE IF NOT EXISTS Players (" +
                    "id INT PRIMARY KEY IDENTITY(1,1)," +
                    "name NVARCHAR(150) NOT NULL," +
                    "live BIT NOT NULL," +
                    "lastlevel INT NOT NULL" +
                    ")";
            try (var stmt = conn.createStatement()) {
                stmt.execute(sql);
            }
            System.out.println("Connected to the database.");
        } catch (SQLException e) {
            System.out.println("Error connecting to the database: " + e.getMessage());
        }
    }

    public void AddUser(String name, boolean live, int lastlevel) {
        String sql = "INSERT INTO Players (name, live, lastlevel) VALUES (?, ?, ?)";
        try (var pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setBoolean(2, live);
            pstmt.setInt(3, lastlevel);
            pstmt.executeUpdate();
            System.out.println("Герой добавлен в базу данных.");
        } catch (SQLException e) {
            System.out.println("Error adding user: " + e.getMessage());
        }
    }

    public void UpdateUser(String name, int level) {
        String sql = "UPDATE Players SET live = 0, lastlevel = ? WHERE name = ?";
        try (var pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, level);
            pstmt.setString(2, name);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Герой с именем " + name + " обновлен в базе данных.");
            } else {
                System.out.println("Герой с именем " + name + " не найден.");
            }
        } catch (SQLException e) {
            System.out.println("Error updating user: " + e.getMessage());
        }
    }
    public void GetRating(){
        String sql = "SELECT id, name, lastlevel FROM Players ORDER BY lastlevel DESC";
        try (var stmt = conn.createStatement();
             var rs = stmt.executeQuery(sql)) {
            System.out.println("Рейтинг игроков:");
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int lastlevel = rs.getInt("lastlevel");
                System.out.println(id + ". " + name + " - " + lastlevel);
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving rating: " + e.getMessage());
        }
    }
}
