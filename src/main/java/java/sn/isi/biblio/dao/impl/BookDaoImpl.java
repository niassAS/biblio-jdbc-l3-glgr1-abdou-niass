package java.sn.isi.biblio.dao.impl;

import java.sn.isi.biblio.dao.BookDao;
import java.sn.isi.biblio.models.Book;

import java.util.List;
import java.util.Optional;

public class BookDaoImpl  implements BookDao{
    @Override
    public Optional<Book> getById(Long aLong) {
        return Optional.empty();
    }

    @Override
    public boolean delete(Long aLong) {
        return false;
    }

    @Override
    public Book create(Book book) {
        return null;
    }

    @Override
    public List<Book> getAll() {
        return List.of();
    }

    @Override
    public Book getById(int id) {
        return null;
    }

    @Override
    public boolean update(Book book) {
        return false;
    }

    @Override
    public boolean delete(int id) {
        return false;
    }
}