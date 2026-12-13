package java.sn.isi.biblio.dao;

import java.sn.isi.biblio.models.Author;

public interface AuthorDao extends GenericDao<Author, Long> {

    Author getById(int id);

    boolean delete(int id);
}