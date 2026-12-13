package java.sn.isi.biblio.dao;

import java.util.List;
import java.util.Optional;

public interface GenericDao<T, ID> {
    T create(T entity);
    List<T> getAll();
    Optional<T> getById(ID id);
    boolean update(T entity);
    boolean delete(ID id);
}