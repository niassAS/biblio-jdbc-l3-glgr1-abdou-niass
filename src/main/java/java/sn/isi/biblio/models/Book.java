package java.sn.isi.biblio.models;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.NonNull;

@ToString
@Setter
@Getter
@Builder

public class Book {
    private int id;
    @NonNull
    private String isBn;
    @NonNull
    private String title;
    private int publicationYear;
    private String publisher;
    private int pageCount;
    @NonNull
    private int totalCopies;
    @NonNull
    private int availableCopies;
    @NonNull
    private int categoryId;
    @NonNull
    private int authorId;
}
