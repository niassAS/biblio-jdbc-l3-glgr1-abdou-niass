package java.sn.isi.biblio.models;

public record CategoryWithCount(Category category, int bookCount) {
    @Override
    public String toString() {
        return category.getId() + " - " + category.getLabel() + " (" + bookCount + " livre(s))";
    }
}