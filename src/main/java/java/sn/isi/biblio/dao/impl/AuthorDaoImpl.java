package java.sn.isi.biblio.dao.impl;

import java.sn.isi.biblio.config.DatabaseConnection;
import java.sn.isi.biblio.dao.AuthorDao;
import java.sn.isi.biblio.exceptions.DaoException;
import java.sn.isi.biblio.models.Author;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDaoImpl implements AuthorDao {

    private static final String SELECT_BASE =
            "SELECT id, last_name, first_name, nationality FROM author";

    @Override
    public Author save(Author author) {
        String sql = "INSERT INTO author (last_name, first_name, nationality) VALUES (?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, author.getLastName());
            ps.setString(2, author.getFirstName());
            ps.setString(3, author.getNationality());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    author.setId(keys.getInt(1));
                }
            }
            return author;
        } catch (SQLException ex) {
            throw new DaoException("Impossible d'ajouter l'auteur", ex);
        }
    }

    @Override
    public Optional<Author> findById(Integer id) {
        String sql = SELECT_BASE + " WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DaoException("Impossible de lire l'auteur " + id, ex);
        }
    }

    @Override
    public List<Author> findAll() {
        String sql = SELECT_BASE + " ORDER BY last_name, first_name";
        List<Author> authors = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                authors.add(mapRow(rs));
            }
            return authors;
        } catch (SQLException ex) {
            throw new DaoException("Impossible de lister les auteurs", ex);
        }
    }

    @Override
    public List<Author> findByLastName(String keyword) {
        String sql = SELECT_BASE + " WHERE LOWER(last_name) LIKE LOWER(?) ORDER BY last_name, first_name";
        List<Author> authors = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    authors.add(mapRow(rs));
                }
            }
            return authors;
        } catch (SQLException ex) {
            throw new DaoException("Impossible de rechercher les auteurs", ex);
        }
    }

    @Override
    public boolean update(Author author) {
        String sql = "UPDATE author SET last_name = ?, first_name = ?, nationality = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, author.getLastName());
            ps.setString(2, author.getFirstName());
            ps.setString(3, author.getNationality());
            ps.setInt(4, author.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Impossible de modifier l'auteur", ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM author WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Impossible de supprimer l'auteur", ex);
        }
    }

    @Override
    public int countBooks(int authorId) {
        String sql = "SELECT COUNT(*) FROM book WHERE author_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DaoException("Impossible de compter les livres de l'auteur", ex);
        }
    }

    private Author mapRow(ResultSet rs) throws SQLException {
        return new Author(rs.getInt("id"), rs.getString("last_name"),
                rs.getString("first_name"), rs.getString("nationality"));
    }
}