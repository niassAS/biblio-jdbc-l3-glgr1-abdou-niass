package java.sn.isi.biblio.dao;

import java.sn.isi.biblio.models.Student;

import java.util.List;
import java.util.Optional;

public interface StudentDao extends GenericDao<Student, Integer> {

    Optional<Student> findByStudentNumber(String studentNumber);  // exact (unicité)

    Optional<Student> findByEmail(String email);                  // exact (unicité)

    List<Student> searchByStudentNumber(String keyword);          // partiel

    List<Student> searchByName(String keyword);                   // nom ou prénom, partiel

    int countLoans(int studentId);                                // historique complet
}