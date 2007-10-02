package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.AbstractTableModel;

import br.ufmg.dees.insane.commons.view.Interface;

/**
 * The class with the main method.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since november 2006
 */ 
public class TableNosDialog extends DesktopSimpleDialog {

	private static final long serialVersionUID = 1L;

	//	****************************************************************************  	
    public TableNosDialog(Interface parent)
	{
    	super(parent, "Coordinates of the nodes");
    	
        // makes the table
        JTable table = new JTable(new TableNode());
        table.setRowHeight(25);
        table.setColumnSelectionAllowed(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i=0; i<20; i++)
        {
        	table.setValueAt((i+1), i, 0);
            for (int j=1; j<4; j++)
        	   table.setValueAt(0.0, i, j);
        }
               
        JScrollPane scroller = new JScrollPane(table,
        		                        ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS,
        		                        ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroller.setPreferredSize(new Dimension(325, 240));
        scroller.setBorder(BorderFactory.createEtchedBorder());
        
        JPanel centralPane = new JPanel();
        centralPane.setLayout(new FlowLayout(FlowLayout.CENTER)); 
        centralPane.add(scroller);
        
        setPane(centralPane);
        
    	this.setSize(340, 320);
        this.setLocationRelativeTo(parent);
        this.setVisible(true);  
        this.setResizable(false);  
    }
    
    
    public static void main(String[] args)
    {
    	new TableNosDialog(null);
    }
    
    
    
//	****************************************************************************  
    
   private class TableNode extends AbstractTableModel {
	   
	   	private static final long serialVersionUID = 1L;

		private String[] columnNames = {"No"," X "," Y "," Z "};
        
        private Object[][] linesName = new Object[20][4];

        public int getColumnCount() {
            return columnNames.length;
        }

        public int getRowCount() {
            return linesName.length;
        }

        @Override
		public String getColumnName(int col) {
            return columnNames[col];
        }

        public Object getValueAt(int row, int col) {
            return linesName[row][col];
        }

		@Override
		public Class<?> getColumnClass(int c) {
            return getValueAt(0, c).getClass();
        } 
        
        @Override
		public boolean isCellEditable(int row, int col) {
            if (col < 2) {
                return false;
            } else {
                return true;
            }
        }
        
        @Override
		public void setValueAt(Object value, int row, int col)
        {
        	linesName[row][col] = value;
            fireTableCellUpdated(row, col);
        }

   }
   
    
//	****************************************************************************   
}//end of this class

