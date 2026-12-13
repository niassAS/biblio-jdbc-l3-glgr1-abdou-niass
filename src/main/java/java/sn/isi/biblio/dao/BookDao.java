package java.sn.isi.biblio.dao;

import java.sn.isi.biblio.models.Book;

public interface BookDao extends GenericDao<Book, Long>{
    Book getById(int id);

    boolean delete(int id);
}