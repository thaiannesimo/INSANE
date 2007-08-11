package br.ufmg.dees.insane.ui.rich.learn.util.interfaceGrafica;

import javax.swing.table.AbstractTableModel;

import br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog.OutputTableDialog;

/** Classe para a construção de um modelo para uma tabela JTable
 * 
 * @author Camara, Luciana
 * @since 02/06/2005
 * @version 1.0 */
   
  public class MyTableModel extends AbstractTableModel {
    
	private static final long serialVersionUID = 1L;
	private Object[][] dataModel;  
    private String[] columnNames;
    
    /** Construtor
       * @param dataModel matriz de qualquer dimensao
       * @param ncolunas numero de colunas
       * @param nlinhas numero de linhas */
      public MyTableModel (Object[][] dataModel,int ncolunas,int nlinhas){
        // a primeira coluna contera rotulos de linha
        columnNames=new String[ncolunas+1];
        columnNames[0]="LIN/COL";
        for (int i=1;i<ncolunas+1;i++) columnNames[i]=""+(i);
        this.dataModel=new Object[nlinhas][ncolunas+1];        
        for (int i=0;i<nlinhas;i++){          
          this.dataModel[i][0]=new Integer(i+1);
          for (int j=1;j<ncolunas+1;j++)this.dataModel[i][j]=dataModel[i][j-1]; 
        }
      }
      /** Construtor
       * @param dataModel matriz de qualquer dimensao
       * @param ncolunas numero de colunas
       * @param nlinhas numero de linhas */
      public MyTableModel (OutputTableDialog dlg, int ncolunas,int nlinhas){
        // a primeira coluna contera rotulos de linha
        columnNames=new String[ncolunas+1];
        columnNames[0]="LIN/COL";
        for (int i=1;i<ncolunas+1;i++) columnNames[i]=""+(i);
        this.dataModel=new Object[nlinhas][ncolunas+1];        
        for (int i=0;i<nlinhas;i++){          
          this.dataModel[i][0]=new Integer(i+1);
          for (int j=1;j<ncolunas+1;j++)this.dataModel[i][j]=dataModel[i][j-1]; 
        }
      }

      public int getColumnCount() {
          return columnNames.length;
      }

      public int getRowCount() {
          return dataModel.length;
      }

      @Override
	public String getColumnName(int col) {
          return columnNames[col];
      }

      public Object getValueAt(int row, int col) {
          return dataModel[row][col];
      }

      /*
       * JTable uses this method to determine the default renderer/
       * editor for each cell.  If we didn't implement this method,
       * then the last column would contain text ("true"/"false"),
       * rather than a check box.
       */
      @Override
	public Class<?> getColumnClass(int c) {
          return getValueAt(0, c).getClass();
      }

      /**define as celunas que sao editaveis
       * @param row linha
       * @param col coluna
       * @return true se a celula for editavel e false se nao for.       */
      @Override
	public boolean isCellEditable(int row, int col) {
          //Note that the data/cell address is constant,
          //no matter where the cell appears onscreen.
          if (col < 1) {
              return false;
          } else {
              return true;
          }
      }

      /*
       * Don't need to implement this method unless your table's
       * data can change.
       */
      @Override
	public void setValueAt(Object value, int row, int col) {
          dataModel[row][col] = value;
          fireTableCellUpdated(row, col);
      }
      
  }// fim de MyTableModel