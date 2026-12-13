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

public class Student {
    private int id;
    @NonNull
    private String studentNumber;
    @NonNull
    private String lastName;
    @NonNull
    private String firstName;
    @NonNull
    private String email;
    private String program;
    private String level;
}
