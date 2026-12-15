package java.sn.isi.biblio.dao;

import java.sn.isi.biblio.models.Category;
import java.sn.isi.biblio.models.CategoryWithCount;

import java.util.List;
import java.util.Optional;

public interface CategoryDao extends GenericDao<Category, Integer> {

    Optional<Category> findByLabel(String label);

    int countBooks(int categoryId);

    List<CategoryWithCount> findAllWithBookCount();
}