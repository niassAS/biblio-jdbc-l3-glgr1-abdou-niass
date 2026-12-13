package java.sn.isi.biblio.dao;

import java.sn.isi.biblio.models.Student;

public interface StudentDao extends GenericDao<Student, Long> {
    Student getById(int id);

    boolean delete(int id);
}