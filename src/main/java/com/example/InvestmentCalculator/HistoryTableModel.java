package com.example.InvestmentCalculator;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;


public class HistoryTableModel extends AbstractTableModel {

    private final String[] columnNames = {"P (Поч. сума)", "r (Ставка, %)", "n (Періоди)", "t (Роки)", "FV (Результат)"};


    private List<Object[]> data = new ArrayList<>();

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public String getColumnName(int col) {
        return columnNames[col];
    }

    @Override
    public Object getValueAt(int row, int col) {
        return data.get(row)[col];
    }


    public void addResult(double principal, double rate, int periods, double years, double futureValue) {
        Object[] row = {
                principal,
                rate * 100,
                periods,
                years,
                futureValue
        };
        data.add(row);

        fireTableRowsInserted(data.size() - 1, data.size() - 1);
    }
}