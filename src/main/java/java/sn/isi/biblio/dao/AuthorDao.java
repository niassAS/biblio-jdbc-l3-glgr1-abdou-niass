package java.sn.isi.biblio.dao;

import java.sn.isi.biblio.models.Author;

import java.util.List;

public interface AuthorDao extends GenericDao<Author, Integer> {

    List<Author> findByLastName(String keyword);   // partiel, insensible à la casse

    default int countBooks(int authorId) {
        return 0;
    }
}