package ui;

import javax.swing.table.DefaultTableModel;

/** Table model whose cells cannot be edited and which reports real column types. */
public class ReadOnlyTableModel extends DefaultTableModel {
    private final Class<?>[] types;

    public ReadOnlyTableModel(String[] columns, Class<?>[] types) {
        super(columns, 0);
        this.types = types;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return types[column];
    }
}
