package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseService {
    private static DatabaseService instance;
    private Connection connection;
    private String url = "jdbc:mysql://localhost:3306/baccalaureat"; // Default
    private String user = "root";
    private String password = "";

    private DatabaseService() {
        // Load config from properties if exists (mocked here or implemented later)
    }

    public static DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
        }
        return instance;
    }

    public void configure(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public void connect() throws SQLException, ClassNotFoundException {
        // Assuming MySQL driver is present, or generic
        if (connection == null || connection.isClosed()) {
            // Example for loading driver explicitly if needed
            // Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(url, user, password);
            initTables();
        }
    }

    private void initTables() {
        try (Statement stmt = connection.createStatement()) {
            String sqlCat = "CREATE TABLE IF NOT EXISTS categories (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "nom VARCHAR(255) NOT NULL UNIQUE)";
            stmt.execute(sqlCat);

            String sqlWords = "CREATE TABLE IF NOT EXISTS mots_valides (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "mot VARCHAR(255) NOT NULL UNIQUE, " +
                    "categorie_id INT, " +
                    "FOREIGN KEY (categorie_id) REFERENCES categories(id))";
            stmt.execute(sqlWords);

            // Seed default categories if empty
            if (getAllCategories().isEmpty()) {
                addCategory("Pays");
                addCategory("Ville");
                addCategory("Animal");
                addCategory("Plante");
                addCategory("Métier");
            }

        } catch (SQLException e) {
            System.err.println("Init DB Error: " + e.getMessage());
        }
    }

    public List<Categorie> getAllCategories() {
        List<Categorie> list = new ArrayList<>();
        String sql = "SELECT * FROM categories";
        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Categorie(rs.getInt("id"), rs.getString("nom")));
            }
        } catch (Exception e) {
            // Fallback if DB not connected
            if (list.isEmpty()) {
                list.add(new Categorie(1, "Prénom Fille"));
                list.add(new Categorie(2, "Prénom Garçon"));
                list.add(new Categorie(3, "Pays ou Ville"));
                list.add(new Categorie(4, "Animal"));
                list.add(new Categorie(5, "Fruit"));
                list.add(new Categorie(6, "Légume"));
                list.add(new Categorie(7, "Objet"));
                list.add(new Categorie(8, "Métier"));
            }
        }
        return list;
    }

    public void addCategory(String nom) {
        if (!isConnected())
            return;
        String sql = "INSERT INTO categories (nom) VALUES (?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, nom);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteCategory(String nom) {
        if (!isConnected())
            return;
        String sql = "DELETE FROM categories WHERE nom = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, nom);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean isWordValidated(String mot) {
        if (!isConnected())
            return false;
        String sql = "SELECT count(*) FROM mots_valides WHERE mot = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, mot.toUpperCase());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            // e.printStackTrace();
        }
        return false;
    }

    public void saveValidatedWord(String mot, String categorie) {
        if (!isConnected())
            return;
        // Simplification: Not linking category ID closely for this snippet
        String sql = "INSERT INTO mots_valides (mot) VALUES (?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, mot.toUpperCase());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            // Ignore duplicates
        }
    }

    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
