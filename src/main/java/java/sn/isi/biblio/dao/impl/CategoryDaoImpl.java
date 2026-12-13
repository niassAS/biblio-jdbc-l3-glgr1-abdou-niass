package java.sn.isi.biblio.dao.impl;

import java.sn.isi.biblio.config.DatabaseConnection;
import java.sn.isi.biblio.dao.CategoryDao;
import java.sn.isi.biblio.models.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

public class CategoryDaoImpl implements CategoryDao {
    @Override
    public Optional<Category> getById(Long aLong) {
        return Optional.empty();
    }

    @Override
    public boolean delete(Long aLong) {
        return false;
    }

    @Override
    public Category create(Category category) {
        String sql = "INSERT INTO category (label) VALUES (?)";
        try (Connection cx = DatabaseConnection.getConnection();
             PreparedStatement ps = cx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
        {
            ps.setString(1, category.getLabel());
            ps.executeUpdate();
            category.setId(ps.getGeneratedKeys().getInt("id"));

        }catch (SQLException e){
            e.printStackTrace();
        }
        return category;
    }

    @Override
    public List<Category> getAll() {
        return List.of();
    }

    @Override
    public Category getById(int id) {
        return null;
    }

    @Override
    public boolean update(Category category) {
        return false;
    }

    @Override
    public boolean delete(int id) {
        return false;
    }

    @Override
    public int countBooks(int Category_Id) {
        return 0;
    }
}