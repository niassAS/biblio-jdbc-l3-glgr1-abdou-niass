package java.sn.isi.biblio.dao.impl;

import java.sn.isi.biblio.config.DatabaseConnection;
import java.sn.isi.biblio.exceptions.DaoException;
import java.sn.isi.biblio.models.Author;
import java.sn.isi.biblio.models.Book;
import java.sn.isi.biblio.models.Category;
import java.sn.isi.biblio.dao.BookDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {

    // Une seule requête avec JOIN : livre + catégorie + auteur
    private static final String SELECT_BASE = """
            SELECT b.id, b.isbn, b.title, b.publication_year, b.publisher, b.page_count,
                   b.total_copies, b.available_copies,
                   c.id AS category_id, c.label AS category_label,
                   a.id AS author_id, a.last_name, a.first_name, a.nationality
            FROM book b
            JOIN category c ON c.id = b.category_id
            JOIN author a ON a.id = b.author_id
            """;

    @Override
    public Book save(Book book) {
        String sql = """
                INSERT INTO book (isbn, title, publication_year, publisher, page_count,
                                  total_copies, available_copies, category_id, author_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, book);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    book.setId(keys.getInt(1));
                }
            }
            return book;
        } catch (SQLException ex) {
            throw new DaoException("Impossible d'ajouter le livre", ex);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        return search(" WHERE b.id = ?", String.valueOf(id)).stream().findFirst();
    }

    @Override
    public List<Book> findAll() {
        return search("");
    }

    @Override
    public boolean update(Book book) {
        String sql = """
                UPDATE book
                SET isbn = ?, title = ?, publication_year = ?, publisher = ?, page_count = ?,
                    total_copies = ?, available_copies = ?, category_id = ?, author_id = ?
                WHERE id = ?
                """;
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            bind(ps, book);
            ps.setInt(10, book.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Impossible de modifier le livre", ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM book WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Impossible de supprimer le livre", ex);
        }
    }

    // ---------- Recherches ----------

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return search(" WHERE b.isbn = ?", isbn).stream().findFirst();
    }

    @Override
    public List<Book> findByTitle(String keyword) {
        return search(" WHERE LOWER(b.title) LIKE LOWER(?)", like(keyword));
    }

    @Override
    public List<Book> searchByIsbn(String keyword) {
        return search(" WHERE LOWER(b.isbn) LIKE LOWER(?)", like(keyword));
    }

    @Override
    public List<Book> findByAuthor(String keyword) {
        return search(" WHERE LOWER(a.last_name) LIKE LOWER(?) OR LOWER(a.first_name) LIKE LOWER(?)",
                like(keyword), like(keyword));
    }

    @Override
    public List<Book> findByCategory(String keyword) {
        return search(" WHERE LOWER(c.label) LIKE LOWER(?)", like(keyword));
    }

    // ---------- Pagination (LIMIT / OFFSET) ----------

    @Override
    public List<Book> findPage(int page, int size) {
        String sql = SELECT_BASE + " ORDER BY b.title LIMIT ? OFFSET ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, size);
            ps.setInt(2, (Math.max(page, 1) - 1) * size);
            try (ResultSet rs = ps.executeQuery()) {
                List<Book> books = new ArrayList<>();
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
                return books;
            }
        } catch (SQLException ex) {
            throw new DaoException("Impossible de lister les livres", ex);
        }
    }

    @Override
    public int countAll() {
        return count("SELECT COUNT(*) FROM book", null);
    }

    // ---------- Emprunts liés au livre ----------

    @Override
    public int countActiveLoans(int bookId) {
        return count("SELECT COUNT(*) FROM loan WHERE book_id = ? AND return_date IS NULL", bookId);
    }

    @Override
    public int countLoans(int bookId) {
        return count("SELECT COUNT(*) FROM loan WHERE book_id = ?", bookId);
    }

    // ---------- Méthodes privées ----------

    private List<Book> search(String whereClause, String... params) {
        String sql = SELECT_BASE + whereClause + " ORDER BY b.title";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                if (whereClause.contains("b.id")) {
                    ps.setInt(i + 1, Integer.parseInt(params[i]));
                } else {
                    ps.setString(i + 1, params[i]);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Book> books = new ArrayList<>();
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
                return books;
            }
        } catch (SQLException ex) {
            throw new DaoException("Impossible de rechercher les livres", ex);
        }
    }

    private int count(String sql, Integer param) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DaoException("Impossible de compter", ex);
        }
    }

    private void bind(PreparedStatement ps, Book b) throws SQLException {
        ps.setString(1, b.getIsbn());
        ps.setString(2, b.getTitle());
        setNullableInt(ps, 3, b.getPublicationYear());
        ps.setString(4, b.getPublisher());
        setNullableInt(ps, 5, b.getPageCount());
        ps.setInt(6, b.getTotalCopies());
        ps.setInt(7, b.getAvailableCopies());
        ps.setInt(8, b.getCategory().getId());
        ps.setInt(9, b.getAuthor().getId());
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    private Integer getNullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    private String like(String keyword) {
        return "%" + keyword.trim() + "%";
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Category category = new Category(rs.getInt("category_id"), rs.getString("category_label"));
        Author author = new Author(rs.getInt("author_id"), rs.getString("last_name"),
                rs.getString("first_name"), rs.getString("nationality"));

        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setPublicationYear(getNullableInt(rs, "publication_year"));
        book.setPublisher(rs.getString("publisher"));
        book.setPageCount(getNullableInt(rs, "page_count"));
        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));
        book.setCategory(category);
        book.setAuthor(author);
        return book;
    }
}