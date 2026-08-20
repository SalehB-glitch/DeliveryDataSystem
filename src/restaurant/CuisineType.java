package restaurant;

public enum CuisineType {
    ITALIAN("Italian"),
    ASIAN("Asian"),
    AMERICAN("American"),
    MIDDLE_EASTERN("Middle Eastern"),
    MEXICAN("Mexican"),
    VEGAN("Vegan");

    private final String displayName;

    CuisineType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}