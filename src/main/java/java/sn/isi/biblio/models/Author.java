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

public class Author {
    private int id;
    @NonNull
    private String lastName;
    private String firstName;
    private String nationality;
}
