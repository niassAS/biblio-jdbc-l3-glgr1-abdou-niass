package java.sn.isi.biblio.models;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.NonNull;

import java.util.Date;

@ToString
@Setter
@Getter
@Builder

public class Loan {
    private int id;
    @NonNull
    private String studentId;
    @NonNull
    private String bookId;
    @NonNull
    private Date loanDate;
    @NonNull
    private Date dueDate;
    private Date returnDate;
    private int penalty;
}
