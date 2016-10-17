/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.commons.dialogs;

import javax.swing.table.AbstractTableModel;

/**
 * A class representing an output table model.
 * @author Brugiolo, Marco
 *
 */
/**
 * @author insane
 *
 */
public class OutputTableModel extends AbstractTableModel {

  private static final long serialVersionUID = 1L;
  private int nRows;
  private int nColumns;
  private String[] columnNames;
  private Object[][] cells;

  /**
   * /** Creates new OutputTableModel.
   * 
   * @param nr Number of rows
   * @param nc Number of columns
   * @param colNames The columns names
   * @param c The cells
   */
  public OutputTableModel(int nr, int nc, String[] colNames, String[][] c) {
    this.nRows = nr;
    this.nColumns = nc;
    this.cells = new Object[nRows][nColumns];
    for (int i = 0; i < nRows; i++) {
      for (int j = 0; j < nColumns; j++) {
        cells[i][j] = c[i][j];
      }
    }
    this.columnNames = new String[nColumns];
    for (int i = 0; i < nColumns; i++) {
      columnNames[i] = colNames[i];
    }
  }

  /**
   * /** Creates new OutputTableModel.
   * 
   * @param nr Number of rows
   * @param nc Number of columns
   * @param colNames The columns names
   * @param c The cells
   */
  public OutputTableModel(int nr, int nc, String[] colNames, Object[][] c) {
    this.nRows = nr;
    this.nColumns = nc;
    this.cells = new Object[nRows][nColumns];
    for (int i = 0; i < nRows; i++) {
      for (int j = 0; j < nColumns; j++) {
        cells[i][j] = c[i][j];
      }
    }
    this.columnNames = new String[nColumns];
    for (int i = 0; i < nColumns; i++) {
      columnNames[i] = colNames[i];
    }
  }

  /**
   * /** Creates new OutputTableModel.
   * 
   * @param nr Number of rows
   * @param nc Number of columns
   * @param colNames The columns names
   */
  public OutputTableModel(int nr, int nc, String[] colNames) {
    this.nRows = nr;
    this.nColumns = nc;
    this.cells = new Object[nRows][nColumns];
    for (int i = 0; i < nRows; i++) {
      for (int j = 0; j < nColumns; j++) {
        cells[i][j] = new Object();
      }
    }
    this.columnNames = new String[nColumns];
    for (int i = 0; i < nColumns; i++) {
      columnNames[i] = colNames[i];
    }
  }

  /** {@inheritDoc} */
  public String getColumnName(int c) {
    return columnNames[c];
  }

  /** {@inheritDoc} */
  public Class<?> getColumnClass(int c) {
    return cells[0][c].getClass();
  }

  /** {@inheritDoc} */
  public int getColumnCount() {
    return cells[0].length;
  }

  /** {@inheritDoc} */
  public int getRowCount() {
    return cells.length;
  }

  /** {@inheritDoc} */
  public Object getValueAt(int r, int c) {
    return cells[r][c];
  }

  /** {@inheritDoc} */
  public void setValueAt(Object obj, int r, int c) {
    cells[r][c] = obj;
  }

  /** {@inheritDoc} */
  public boolean isCellEditable(int r, int c) {
    return false;
  }

  /** {@inheritDoc} */
  public void initOutputTable(Object[][] obj) {
    for (int i = 0; i < cells.length; i++) {
      for (int j = 0; j < cells[0].length; j++) {
        cells[i][j] = obj[i][j];
      }
    }
  }

  /** {@inheritDoc} */
  public void initOutputTableColumn(int c, Object[] obj) {
    for (int i = 0; i < cells.length; i++) {
      cells[i][c] = obj[i];
    }
  }

}
