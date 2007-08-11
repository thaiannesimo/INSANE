package br.ufmg.dees.insane.ui.rich.learn.util.input_output_dialogs;

import javax.swing.table.AbstractTableModel;

class InputTableModel extends AbstractTableModel
{
  private static final long serialVersionUID = 1L;
  private int nRows;
  private int nColumns;
  private String[] columnNames;
  private boolean[][] editCells;
  private Object[][] cells;

  public InputTableModel(int nr, int nc, String[] colNames){
   this.nRows =nr;
   this.nColumns =nc;
   this.cells = new Object[nRows][nColumns];
	for(int i=0; i<nRows; i++)
		for(int j=0; j<nColumns; j++)
			cells[i][j] = new Object();

   this.columnNames = new String[nColumns];
	for(int i=0; i<nColumns;i++)
		columnNames[i] = colNames[i];

   this.editCells = new boolean[nRows][nColumns];
	for(int i=0; i<nRows; i++)
		for(int j=0; j<nColumns; j++)
			editCells[i][j] = true;
  }

  public InputTableModel(int nr, int nc, String[] colNames, Object[][]c){
   this.nRows =nr;
   this.nColumns =nc;
   this.cells = new Object[nRows][nColumns];
	for(int i=0; i<nRows; i++)
		for(int j=0; j<nColumns; j++)
			cells[i][j] = c[i][j];

   this.columnNames = new String[nColumns];
	for(int i=0; i<nColumns;i++)
		columnNames[i] = colNames[i];

   this.editCells = new boolean[nRows][nColumns];
	for(int i=0; i<nRows; i++)
		for(int j=0; j<nColumns; j++)
			editCells[i][j] = true;
  }

  @Override
public String getColumnName(int c)
   {  
     return columnNames[c];
   }

   @Override
public Class<?> getColumnClass(int c)
   {  
     	return cells[0][c].getClass();
   }

   public int getColumnCount()
   {  
     return cells[0].length;
   }

   public int getRowCount()
   { 
     return cells.length;
   }

   public Object getValueAt(int r, int c)
   {
	 return cells[r][c];
   }

   @Override
public void setValueAt(Object obj, int r, int c)
   { 
	 cells[r][c] = obj;
   }

   @Override
public boolean isCellEditable(int r, int c)
   {  	
	return editCells[r][c];
   }
  	
   public Object[][] getInputTable()
   {  	
	return cells;
   }

   public Object[] getInputTableRow(int r)
   {  	
	return cells[r];
   }

   public Object[] getInputTableColumn(int c)
   {  	
	Object[] column = new Object[cells.length];
	for(int i=0; i< cells.length; i++)	
		column[i] = cells[i][c];
	return column;
   }

   public void initInputTable(Object[][] obj)
   {  	
	for(int i=0; i< cells.length; i++)	
		for(int j=0; j< cells[0].length; j++)	
		cells[i][j] = obj[i][j];
   }
	
   public void initInputTableColumn(int c, Object[] obj)
   {  	
	for(int i=0; i< cells.length; i++)	
		cells[i][c] = obj[i];
   }
	
   public void setColumnNotEditable(int c)
   {  	
	for(int i=0; i< cells.length; i++)	
		this.setCellNotEditable(i,c);
   }
	
   public void setCellNotEditable(int r, int c)
   {
	editCells[r][c] = false;
   }
	
}
