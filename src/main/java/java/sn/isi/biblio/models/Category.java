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
public class Category {
    private int id;

    @NonNull
    private String label;
}