package java.sn.isi.biblio.dao;

import java.sn.isi.biblio.models.Category;

public interface CategoryDao extends GenericDao<Category, Long>{
    Category getById(int id);

    boolean delete(int id);

    int countBooks(int categoryId);
}