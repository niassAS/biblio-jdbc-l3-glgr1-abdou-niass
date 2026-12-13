package java.sn.isi.biblio.dao;

import java.sn.isi.biblio.models.Loan;

public interface LoanDao extends GenericDao<Loan, Long> {
    Loan getById(int id);

    boolean delete(int id);
}