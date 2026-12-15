package java.sn.isi.biblio.dao.impl;

import java.sn.isi.biblio.config.DatabaseConnection;
import java.sn.isi.biblio.dao.CategoryDao;
import java.sn.isi.biblio.exceptions.DaoException;
import java.sn.isi.biblio.models.Category;

import java.sn.isi.biblio.models.CategoryWithCount;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryDaoImpl implements CategoryDao {

    @Override
    public Category save(Category category) {
        String sql = "INSERT INTO category (label) VALUES (?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getLabel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    category.setId(keys.getInt(1)); // par index : fonctionne en PostgreSQL et MySQL
                }
            }
            return category;
        } catch (SQLException ex) {
            throw new DaoException("Impossible d'ajouter la catégorie", ex);
        }
    }

    @Override
    public Optional<Category> findById(Integer id) {
        String sql = "SELECT id, label FROM category WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DaoException("Impossible de lire la catégorie " + id, ex);
        }
    }

    @Override
    public Optional<Category> findByLabel(String label) {
        String sql = "SELECT id, label FROM category WHERE LOWER(label) = LOWER(?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, label);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DaoException("Impossible de rechercher la catégorie", ex);
        }
    }

    @Override
    public List<Category> findAll() {
        String sql = "SELECT id, label FROM category ORDER BY label";
        List<Category> categories = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(mapRow(rs));
            }
            return categories;
        } catch (SQLException ex) {
            throw new DaoException("Impossible de lister les catégories", ex);
        }
    }

    @Override
    public boolean update(Category category) {
        String sql = "UPDATE category SET label = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, category.getLabel());
            ps.setInt(2, category.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Impossible de modifier la catégorie", ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM category WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Impossible de supprimer la catégorie", ex);
        }
    }

    @Override
    public int countBooks(int categoryId) {
        String sql = "SELECT COUNT(*) FROM book WHERE category_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DaoException("Impossible de compter les livres de la catégorie", ex);
        }
    }

    @Override
    public List<CategoryWithCount> findAllWithBookCount() {
        String sql = """
                SELECT c.id, c.label, COUNT(b.id) AS book_count
                FROM category c
                LEFT JOIN book b ON b.category_id = c.id
                GROUP BY c.id, c.label
                ORDER BY c.label
                """;
        List<CategoryWithCount> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new CategoryWithCount(mapRow(rs), rs.getInt("book_count")));
            }
            return result;
        } catch (SQLException ex) {
            throw new DaoException("Impossible de lister les catégories avec leur nombre de livres", ex);
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(rs.getInt("id"), rs.getString("label"));
    }
}