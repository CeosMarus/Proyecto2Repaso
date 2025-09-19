package app.model;

public class ComboItem {
    private final int id;
    private final String label; // Este es el texto que se mostrará en el JComboBox

    public ComboItem(int id, String label) {
        this.id = id;
        this.label = label;
    }

    public int getId() { return id; }

    public String getLabel() { return label; } // <- Este método es el que necesitas

    @Override
    public String toString() {
        return label; // Así se ve en el JComboBox
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComboItem)) return false;
        return id == ((ComboItem) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
