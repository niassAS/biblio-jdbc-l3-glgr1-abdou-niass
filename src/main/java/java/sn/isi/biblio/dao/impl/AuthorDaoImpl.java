package java.sn.isi.biblio.dao.impl;

import java.sn.isi.biblio.dao.AuthorDao;
import java.sn.isi.biblio.models.Author;

import java.util.List;
import java.util.Optional;

public class AuthorDaoImpl implements AuthorDao {
    @Override
    public Optional<Author> getById(Long aLong) {
        return Optional.empty();
    }

    @Override
    public boolean delete(Long aLong) {
        return false;
    }

    @Override
    public Author create(Author author) {
        return null;
    }

    @Override
    public List<Author> getAll() {
        return List.of();
    }

    @Override
    public Author getById(int id) {
        return null;
    }

    @Override
    public boolean update(Author author) {
        return false;
    }

    @Override
    public boolean delete(int id) {
        return false;
    }
}