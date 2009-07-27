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
package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.Color;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.EventObject;

import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JTable;
import javax.swing.event.CellEditorListener;
import javax.swing.event.ChangeEvent;
import javax.swing.event.EventListenerList;
import javax.swing.table.TableCellEditor;

/**
 *  * This class represents a ColorTableCellEditor.
 * @version 1.00 1999-07-17 by Cay Horstmann
 * @version 11/01/2008 by Ferreira, Reginaldo
 */
public class ColorTableCellEditor extends ColorTableCellRenderer implements TableCellEditor {
	
	//private Color color;
	private JColorChooser colorChooser;
	private JDialog colorDialog;
	private EventListenerList listenerList = new EventListenerList();
	private ChangeEvent event = new ChangeEvent(this);
	   
// ****************************************************************************	
	
	/**
	 * Default constructor.
	 */
	public ColorTableCellEditor() { // prepare color dialog

		   colorChooser = new JColorChooser();
		   colorDialog = JColorChooser.createDialog(null, "Loading Color", true, colorChooser,
				new ActionListener() {  
			   		public void actionPerformed(ActionEvent event) {  // OK button listener 
			   			fireEditingStopped();
			   		}
		   },
		   		new ActionListener() {
		     		public void actionPerformed(ActionEvent event) {  // Cancel button listener
		     			fireEditingCanceled();
		     		}
		   });
	}
	
	/** {@inheritDoc} */
	   public Component getTableCellEditorComponent(JTable table,
			   Object value, boolean isSelected, int row, int column) {  /* this is where we get the current Color value
	         We store it in the dialog in case the user starts editing
	    */
		   colorChooser.setColor((Color) value);
		   return getTableCellRendererComponent(table, value,
				   isSelected, true, row, column);
	   }

		/** {@inheritDoc} */
	   public boolean isCellEditable(EventObject anEvent) {
		   return true;
	   }

		/** {@inheritDoc} */
	   public boolean shouldSelectCell(EventObject anEvent) { 
		   // start editing
		   colorDialog.setVisible(true);

		   // tell caller it is ok to select this cell
		   return true;
	   }

		/** {@inheritDoc} */
	   public void cancelCellEditing() {
	       // editing is canceled--hide dialog
		   colorDialog.setVisible(false);
	   }

		/** {@inheritDoc} */
	   public boolean stopCellEditing() {  
		   // editing is complete--hide dialog
		   colorDialog.setVisible(false);

		   // tell caller is is ok to use color value
		   return true;
	   }

		/** {@inheritDoc} */
	   public Object getCellEditorValue() {
	      return colorChooser.getColor();
	   }

		/** {@inheritDoc} */
	   public void addCellEditorListener(CellEditorListener l) {  
		   listenerList.add(CellEditorListener.class, l);
	   }

		/** {@inheritDoc} */
	   public void removeCellEditorListener(CellEditorListener l) {
		   listenerList.remove(CellEditorListener.class, l);
	   }

		/** {@inheritDoc} */
	   protected void fireEditingStopped() {  
		  Object[] listeners = listenerList.getListenerList();
	      for (int i = listeners.length - 2; i >= 0; i -= 2) {
	         ((CellEditorListener) listeners[i + 1]).
	               editingStopped(event);
	      }
	   }

		/** {@inheritDoc} */
	   protected void fireEditingCanceled() {  
		  Object[] listeners = listenerList.getListenerList();
	      for (int i = listeners.length - 2; i >= 0; i -= 2) {
	         ((CellEditorListener) listeners[i + 1]).
	               editingCanceled(event);
	      }
	   }
// ****************************************************************************		   
}	

