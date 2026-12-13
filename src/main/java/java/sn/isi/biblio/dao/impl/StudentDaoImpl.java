package java.sn.isi.biblio.dao.impl;

import java.sn.isi.biblio.dao.StudentDao;
import java.sn.isi.biblio.models.Student;

import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {
    @Override
    public Optional<Student> getById(Long aLong) {
        return Optional.empty();
    }

    @Override
    public boolean delete(Long aLong) {
        return false;
    }

    @Override
    public Student create(Student student) {
        return null;
    }

    @Override
    public List<Student> getAll() {
        return List.of();
    }

    @Override
    public Student getById(int id) {
        return null;
    }

    @Override
    public boolean update(Student student) {
        return false;
    }

    @Override
    public boolean delete(int id) {
        return false;
    }
}