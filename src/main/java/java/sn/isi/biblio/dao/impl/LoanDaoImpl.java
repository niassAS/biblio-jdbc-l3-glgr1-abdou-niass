package java.sn.isi.biblio.dao.impl;

import java.sn.isi.biblio.dao.LoanDao;
import java.sn.isi.biblio.models.Loan;

import java.util.List;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {
    @Override
    public Optional<Loan> getById(Long aLong) {
        return Optional.empty();
    }

    @Override
    public boolean delete(Long aLong) {
        return false;
    }

    @Override
    public Loan create(Loan loan) {
        return null;
    }

    @Override
    public List<Loan> getAll() {
        return List.of();
    }

    @Override
    public Loan getById(int id) {
        return null;
    }

    @Override
    public boolean update(Loan loan) {
        return false;
    }

    @Override
    public boolean delete(int id) {
        return false;
    }
}