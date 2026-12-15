package java.sn.isi.biblio.dao;

import java.sn.isi.biblio.models.Book;

import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book, Integer> {

    Optional<Book> findByIsbn(String isbn);          // exact, pour l'unicité

    List<Book> findByTitle(String keyword);          // partiel, insensible à la casse
    List<Book> searchByIsbn(String keyword);
    List<Book> findByAuthor(String keyword);         // nom ou prénom
    List<Book> findByCategory(String keyword);       // libellé

    List<Book> findPage(int page, int size);         // page commence à 1
    int countAll();

    int countActiveLoans(int bookId);                // return_date IS NULL
    int countLoans(int bookId);                      // historique complet
}