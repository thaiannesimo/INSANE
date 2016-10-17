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

import java.awt.GridLayout;
import java.awt.Toolkit;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;

/**
 * A class representing creation dialog on screen. This dialog is provided by
 * some tabs For example:
 * 
 * <pre>
 * InpOutTableDialog dgl = new InpOutTableDialog(title, nLines, nTables);
 * dlg.addOutputTable(tableName, columnNames);
 * if (dlg.show() == 0)
 *   table = dlg.getOutputTable;
 * </pre>
 *
 * @author Pitangueira, Roque & Brugiolo, Marco
 * @version 0.0.1 Beta
 * @since jdk1.4.1
 */

public final class OutputTableDialog extends TabbedDialog {

  private static final long serialVersionUID = 1L;

  private String title;
  private int nLines;
  private OutputTableModel tM;

  /**
   * Constructor method.
   *
   * @param title A dialog title.
   * @param nLines The table number of lines
   * @see javax.swing
   */
  public OutputTableDialog(String title, int nLines) {
    if (title == null || nLines <= 0) {
      this.showErrorMessage("Erron in InpOutTableDialog constructor" + "\nTable Title = " + title
          + "\nTable Numero de Linhas = " + nLines);
      System.exit(0);
    }
    this.title = title;
    this.nLines = nLines;
  }

  /**
   * Method to add an input table.
   *
   * @param name A table name.
   * @param colNames An array with the table column names.
   * @param cells An array of objects to put into the table cells
   * @see javax.swing
   */
  public void addOutputTable(String name, String[] colNames, Object[][] cells) {
    if (name == null || colNames == null || cells == null) {
      this.showErrorMessage("Erron in addOutputTable method" + "\nTable Name = " + name + "\nColumn Names = " + colNames
          + "\nCells = " + cells);
      System.exit(0);
    }

    if (cells.length != nLines) {
      this.showErrorMessage("Erron in addOutputTable method" + "\nThe Number of Lines have to be " + nLines);
      System.exit(0);
    }
    JPanel mainPane = new JPanel();
    mainPane.setLayout(new BoxLayout(mainPane, BoxLayout.Y_AXIS));
    JPanel linePane = new JPanel();
    linePane.setLayout(new GridLayout(1, colNames.length, 0, 0));
    for (int i = 0; i < colNames.length; i++) {
      JButton button = new JButton(colNames[i]);
      linePane.add(button);
    }
    mainPane.add(linePane);

    JPanel tablePane = new JPanel();
    tablePane.setLayout(new GridLayout(1, 1, 0, 0));
    tM = new OutputTableModel(nLines, colNames.length, colNames, cells);
    JTable table = new JTable(tM);
    tablePane.add(table);
    mainPane.add(tablePane);
    addTab(name, mainPane);
  }

  /**
   * Method to add an input table.
   *
   * @param name A table name.
   * @param colNames An array with the table column names.
   * @param cells An array of doubles to put into the table cells
   * @see javax.swing
   */
  public void addOutputTable(String name, String[] colNames, double[][] cells) {
    if (name == null || colNames == null || cells == null) {
      this.showErrorMessage("Erron in addInputTable method" + "\nTable Name = " + name + "\nColumn Names = " + colNames
          + "\nCells = " + cells);
    }
    if (cells.length != nLines) {
      this.showErrorMessage("Erron in addOutputTable method" + "\nThe Number of Lines have to be " + nLines);
      System.exit(0);
    }
    Double[][] objCells = new Double[nLines][colNames.length];
    for (int i = 0; i < nLines; i++) {
      for (int j = 0; j < colNames.length; j++) {
        objCells[i][j] = new Double(cells[i][j]);
      }
    }
    this.addOutputTable(name, colNames, objCells);
  }

  /**
   * Method to add an input table.
   *
   * @param name a table name.
   * @param colNames an array with the table column names.
   * @param cells An array of integer to put into the table cells
   * @see javax.swing
   */
  public void addOutputTable(String name, String[] colNames, int[][] cells) {
    if (name == null || colNames == null || cells == null) {
      this.showErrorMessage("Erron in addInputTable method" + "\nTable Name = " + name + "\nColumn Names = " + colNames
          + "\nCells = " + cells);
    }
    if (cells.length != nLines) {
      this.showErrorMessage("Erron in addOutputTable method" + "\nThe Number of Lines have to be " + nLines);
      System.exit(0);
    }
    Integer[][] objCells = new Integer[nLines][colNames.length];
    for (int i = 0; i < nLines; i++) {
      for (int j = 0; j < colNames.length; j++) {
        objCells[i][j] = new Integer(cells[i][j]);
      }
    }
    this.addOutputTable(name, colNames, objCells);
  }

  /**
   * Method to add an input table.
   *
   * @param name a table name.
   * @param colNames an array with the table column names.
   * @param cells An array of booleans to put into the table cells
   * @see javax.swing
   */
  public void addOutputTable(String name, String[] colNames, boolean[][] cells) {
    if (name == null || colNames == null || cells == null) {
      this.showErrorMessage("Erron in addInputTable method" + "\nTable Name = " + name + "\nColumn Names = " + colNames
          + "\nCells = " + cells);
    }
    if (cells.length != nLines) {
      this.showErrorMessage("Erron in addOutputTable method" + "\nThe Number of Lines have to be " + nLines);
      System.exit(0);
    }
    Boolean[][] objCells = new Boolean[nLines][colNames.length];
    for (int i = 0; i < nLines; i++) {
      for (int j = 0; j < colNames.length; j++) {
        objCells[i][j] = new Boolean(cells[i][j]);
      }
    }
    this.addOutputTable(name, colNames, objCells);
  }

  /**
   * Method to add an input table.
   *
   * @param name a table name.
   * @param colNames an array with the table column names.
   * @see javax.swing
   */
  public void addOutputTable(String name, String[] colNames) {
    if (name == null || colNames == null) {
      this.showErrorMessage(
          "Erron in addOutputTable method" + "\nTable Name = " + name + "\nColumn Names = " + colNames);
      return;
    }

    JPanel mainPane = new JPanel();
    mainPane.setLayout(new BoxLayout(mainPane, BoxLayout.Y_AXIS));
    JPanel linePane = new JPanel();
    linePane.setLayout(new GridLayout(1, colNames.length, 0, 0));
    for (int i = 0; i < colNames.length; i++) {
      JButton button = new JButton(colNames[i]);
      linePane.add(button);
    }
    mainPane.add(linePane);

    JPanel tablePane = new JPanel();
    tablePane.setLayout(new GridLayout(1, 1, 0, 0));
    tM = new OutputTableModel(nLines, colNames.length, colNames);
    JTable table = new JTable(tM);
    tablePane.add(table);
    mainPane.add(tablePane);
    addTab(name, mainPane);
  }

  /**
   * Method to initialize an input table.
   *
   * @param obj An array of objects to put into the table cells
   * @see javax.swing
   */
  public void initOutputTable(Object[][] obj) {
    tM.initOutputTable(obj);
  }

  /**
   * Method to initialize an input table.
   *
   * @param init A double put into the table cells
   * @see javax.swing
   */
  public void initOutputTable(double init) {
    int nC = tM.getColumnCount();
    Double[][] objCells = new Double[nLines][nC];
    for (int i = 0; i < nLines; i++) {
      for (int j = 0; j < nC; j++) {
        objCells[i][j] = new Double(init);
      }
    }
    tM.initOutputTable(objCells);
  }

  /**
   * Method to initialize an input table.
   *
   * @param init An integer put into the table cells
   * @see javax.swing
   */
  public void initOutputTable(int init) {
    int nC = tM.getColumnCount();
    Integer[][] objCells = new Integer[nLines][nC];
    for (int i = 0; i < nLines; i++) {
      for (int j = 0; j < nC; j++) {
        objCells[i][j] = new Integer(init);
      }
    }
    tM.initOutputTable(objCells);
  }

  /**
   * Method to initialize an input table.
   *
   * @param init A boolean to put into the table cells
   * @see javax.swing
   */
  public void initOutputTable(boolean init) {
    int nC = tM.getColumnCount();
    Boolean[][] objCells = new Boolean[nLines][nC];
    for (int i = 0; i < nLines; i++) {
      for (int j = 0; j < nC; j++) {
        objCells[i][j] = new Boolean(init);
      }
    }
    tM.initOutputTable(objCells);
  }

  /**
   * Method to initialize a column of the table.
   *
   * @param column The number of column to be initialize
   * @param obj An array of objects to put into the column
   * @see javax.swing
   */
  public void initOutputTableColumn(int column, Object[] obj) {
    tM.initOutputTableColumn(column, obj);
  }

  /**
   * Method to initialize a column of the table.
   *
   * @param column The number of column to be initialize
   * @param init An integer to put into the column
   * @see javax.swing
   */
  public void initOutputTableColumn(int column, double init) {
    if (column < 0) {
      this.showErrorMessage("Erron in addInputTable method" + "\nColumn Number = " + column);
      return;
    }
    Double[] objCells = new Double[nLines];
    for (int i = 0; i < nLines; i++) {
      objCells[i] = new Double(init);
    }
    tM.initOutputTableColumn(column, objCells);
  }

  /**
   * Method to initialize a column of the table.
   *
   * @param column The number of column to be initialize
   * @param cells An array of doubles to put into the column
   * @see javax.swing
   */
  public void initOutputTableColumn(int column, double[] cells) {
    if (column < 0 || cells == null) {
      this.showErrorMessage("Erron in addInputTable method" + "\nColumn Number = " + column + "\nCells = " + cells);
      return;
    }
    if (cells.length != nLines) {
      this.showErrorMessage("Erron in initInputColumnTable method" + "\nThe Number of Lines have to be " + nLines);
      return;
    }

    Double[] objCells = new Double[nLines];
    for (int i = 0; i < nLines; i++) {
      objCells[i] = new Double(cells[i]);
    }
    tM.initOutputTableColumn(column, objCells);
  }

  /**
   * Method to show the dialog.
   *
   * @return an integer indicating the user option: 1 = Cancel, 0 = OK.
   * @see javax.swing
   */
  public int showDialog() {
    return super.showDialog(new JFrame(), title);
  }

  /**
   * Method to be executed for the OK option.
   *
   */
  public void approvedPerform() {
    try {
      this.setVisible(false);
    } catch (Exception e) {
      Toolkit.getDefaultToolkit().beep();
      this.setVisible(false);
    }
  }

  /**
   * Method to show a error message.
   * 
   * @param msg A message to show
   *
   */
  private void showErrorMessage(String msg) {
    JOptionPane.showMessageDialog(null, msg, "Error!", JOptionPane.INFORMATION_MESSAGE);
  }

}
