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
package br.ufmg.dees.insane.commons.view;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

/**
 * A class that represents a table composed by two panels.
 * @author Samuel Silva Penna & Carlos Henrique Belem Vilela & Leandro Lopes da Silva
 * @since 1 September 2009
 */
public class GeneralPanelsTable extends Container {

	private static final long serialVersionUID = 1L;
	
	public static final int COMPONENT_JCHECKBOX = 1;
	public static final int COMPONENT_JTEXTFIELD = 2;
	
	private JComponent parent;
	
    private JPanel jPanel1;
    private ArrayList<JPanel> jPanels;
    
    private JScrollPane jScrollPane;
    
    private ArrayList<ArrayList<JComponent>> listsR = new ArrayList<ArrayList<JComponent>>();
    
    private int compType;
    private Color foreground;
    
    private ArrayList<String> headers;
    
    private static Color headerColor = new Color(200, 200, 200);
    private Dimension dimComp = null;
    private Dimension dimHeader = null;
	
    private int numRows;
    private int numColumns;
    /**
     * The default constructor.
     * @param parent the table container of the dialog
     * @param compType the type of component to the right panel
     * @param dimension the cell's dimension
     * @param numRows number of rows
     * @param numColumns number of columns
     */
    public GeneralPanelsTable(JComponent parent, int compType, int dimension, int numRows, int numColumns) {
    	this.parent = parent;
		this.compType = compType;
		this.foreground = Color.GREEN;
		this.dimComp = new Dimension(dimension, 25);
        this.dimHeader = new Dimension(dimension, 30);
        if (numRows == 0) {
        	this.numRows = 1;
        } else {
            this.numRows = numRows;        	
        }
        if (numColumns == 0) {
        	this.numColumns = 1;
        } else {
            this.numColumns = numColumns;     	
        }
    }
    
    /**
     * A method to initialize the panels.
     */
    private void init() {
        jScrollPane = new JScrollPane();
        jPanel1 = new JPanel();
        jPanels = new ArrayList<JPanel>();
        for (int i = 0; i < numColumns; i++) {
        	jPanels.add(new JPanel());
        }
    }
    
    /**
     * A method to enable the table.
     */
    public void enable() {
        jScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPane.setAutoscrolls(true);

        jPanel1.setLayout(new java.awt.GridLayout());

        for (int i = 0; i < numColumns; i++) {
        	jPanels.get(i).setBorder(BorderFactory.createLineBorder(Color.GRAY));
        	jPanels.get(i).setLayout(new BoxLayout(jPanels.get(i), BoxLayout.PAGE_AXIS));
        }
        
        for (int i = 0; i < numColumns; i++) {
        	for (int j = 0; j < listsR.get(i).size(); j++) {
        		jPanels.get(i).add(listsR.get(i).get(j));
        	}
        }
        
        for (int i = 0; i < numColumns; i++) {
        	jPanel1.add(jPanels.get(i));
        }
        
        jScrollPane.setViewportView(jPanel1);
        
        parent.add(jScrollPane);
        
        jPanel1.repaint();
        for (int i = 0; i < numColumns; i++) {
        	jPanels.get(i).repaint();
        }
        parent.repaint();
    }
    
    /**
     * A method to set the table's header.
     * @param headers the table's header
     */
    public void setHeader(ArrayList<String> headers) {
    	this.headers = headers;
    	this.makeLists();
    }

    /**
     * A method to make the lists of the table.
     */
    private void makeLists() {
    	// the "rights" side list
    	
    	for (int i = 0; i < numColumns; i++) {
        	ArrayList<JComponent> rightComp = new ArrayList<JComponent>();
        	
        	JTextField headerR = new JTextField(headers.get(i));
        	headerR.setHorizontalAlignment(SwingConstants.CENTER);
        	headerR.setBackground(headerColor);
        	headerR.setForeground(Color.BLACK);
        	headerR.setSize(dimHeader);
        	headerR.setMinimumSize(dimHeader);
        	headerR.setMaximumSize(dimHeader);
        	headerR.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        	headerR.setBounds(0, 1, dimHeader.width, dimHeader.height);
        	headerR.setEditable(false);
        	rightComp.add(headerR);       	
        	
        	if (compType == COMPONENT_JCHECKBOX) {
        		for (int j = 0; j < numRows; j++) {
    				JCheckBox comp = new JCheckBox();
    				comp.setSize(dimComp);
    				comp.setMinimumSize(dimComp);
    				comp.setMaximumSize(dimComp);
    				comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
    				((JCheckBox) comp).setBorderPainted(true);
    				comp.setBounds(0, 31 + j * 25, dimComp.width, dimComp.height);
    				rightComp.add(comp);
    			}
        	} else if (compType == COMPONENT_JTEXTFIELD) {
        		for (int j = 0; j < numRows; j++) {
    				JTextField comp = new JTextField();
    				comp.setSize(dimComp);
    				comp.setMinimumSize(dimComp);
    				comp.setMaximumSize(dimComp);
    				comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
    				comp.setBounds(0, 31 + j * 25, dimComp.width, dimComp.height);
    				rightComp.add(comp);
    			}
        	}
        	
        	listsR.add(rightComp);        	  	
    	}
    	
    	this.init();
    }
    
    /**
     * A method to set the background and foreground colors of the components.
     * @param background the background color
     * @param foreground the foreground color
     */
    public void setColors(Color background, Color foreground) {
    	this.foreground = foreground;
    	
    	for (int i = 0; i < numColumns; i++) {
    		for (int j = 1; j < listsR.get(i).size(); j++) {
    			listsR.get(i).get(j).setBackground(background);
    			listsR.get(i).get(j).setForeground(this.foreground);
    		}
    		jPanels.get(i).setBackground(background);
    		jPanels.get(i).setForeground(this.foreground);
    	}
    }
    
    /**
     * A method to set a specific component state from the "rights" panel.
     * @param row the row number
     * @param column the column number
     * @param value the value to set
     */
    public void setComponentValue(int row, int column, Object value) {
    	if (compType == COMPONENT_JCHECKBOX) { 		
    		((JCheckBox) listsR.get(column).get(row + 1)).setSelected((Boolean) value);
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		((JTextField) listsR.get(column).get(row + 1)).setText("" + value);
    	}  	
    }
    
    /**
     * A method to update the table.
     * @param dimension the cell's dimension
     * @param numRows the new numRows
     * @param numColumns the new numColumns
     * @param headers the table's header
     */
    public void updateTable(int dimension, int numRows, int numColumns, ArrayList<String> headers) {
		this.dimComp = new Dimension(dimension, 25);
        this.dimHeader = new Dimension(dimension, 30);
    	
    	if (numRows == 0) {
        	this.numRows = 1;
    	} else {
        	this.numRows = numRows;    		
    	}
    	if (numColumns == 0) {
        	this.numColumns = 1;   		
    	} else {
        	this.numColumns = numColumns;  		
    	}
    
    	this.headers = headers;
    	
    	// the "rights" side list
    	
    	listsR.clear();
    	
    	for (int i = 0; i < numColumns; i++) {
        	ArrayList<JComponent> rightComp = new ArrayList<JComponent>();
        	
        	JTextField headerR = new JTextField(this.headers.get(i));
        	headerR.setHorizontalAlignment(SwingConstants.CENTER);
        	headerR.setBackground(headerColor);
        	headerR.setForeground(Color.BLACK);
        	headerR.setSize(dimHeader);
        	headerR.setMinimumSize(dimHeader);
        	headerR.setMaximumSize(dimHeader);
        	headerR.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        	headerR.setBounds(0, 1, dimHeader.width, dimHeader.height);
        	headerR.setEditable(false);
        	rightComp.add(headerR);       	
        	
        	if (compType == COMPONENT_JCHECKBOX) {
        		for (int j = 0; j < this.numRows; j++) {
    				JCheckBox comp = new JCheckBox();
    				comp.setSize(dimComp);
    				comp.setMinimumSize(dimComp);
    				comp.setMaximumSize(dimComp);
    				comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
    				((JCheckBox) comp).setBorderPainted(true);
    				comp.setBounds(0, 31 + j * 25, dimComp.width, dimComp.height);
    				rightComp.add(comp);
    			}
        	} else if (compType == COMPONENT_JTEXTFIELD) {
        		for (int j = 0; j < this.numRows; j++) {
    				JTextField comp = new JTextField();
    				comp.setSize(dimComp);
    				comp.setMinimumSize(dimComp);
    				comp.setMaximumSize(dimComp);
    				comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
    				comp.setBounds(0, 31 + j * 25, dimComp.width, dimComp.height);
    				rightComp.add(comp);
    			}
        	}
        	
        	listsR.add(rightComp);        	  	
    	}   	
    	
    	jPanel1.removeAll();
    	jPanels.clear();
    	for (int i = 0; i < numColumns; i++) {
        	jPanels.add(new JPanel());
    	}
    	
    	this.setColors(Color.BLACK, Color.GREEN);
    	
    	this.enable();
    }
    
    /**
     * A method to get a specific component value from the "rights" panel.
     * @param row the row number
     * @param column the column number
     * @return the value of the component
     */
    public Object getComponentValue(int row, int column) {
    	Object obj = null;
    	
    	if (compType == COMPONENT_JCHECKBOX) {
    		obj = ((JCheckBox) listsR.get(column).get(row + 1)).isSelected();
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		obj = Double.parseDouble(((JTextField) listsR.get(column).get(row + 1)).getText());    		
    	}
		return obj;
    }
    
    /**
     * A method to get a specific component integer value from the "rights" panel.
     * @param row the row number
     * @param column the column number
     * @return the value of the component
     */
    public Object getComponentIntegerValue(int row, int column) {
    	Object obj = null;
    	
    	if (compType == COMPONENT_JCHECKBOX) {
    		obj = ((JCheckBox) listsR.get(column).get(row + 1)).isSelected();
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		obj = Integer.parseInt(((JTextField) listsR.get(column).get(row + 1)).getText());    		
    	}
		return obj;
    }
    
    /**
     * A method to set all components enabled/disabled.
     * @param enabled a boolean (true if enabled, false if disabled)
     */
    public void setEnabled(boolean enabled) {
    	for (int i = 0; i < numColumns; i++) {
    		for (int j = 1; j < listsR.get(i).size(); j++) {
    			listsR.get(i).get(j).setEnabled(enabled);
    			
    			if (!enabled) {
    				listsR.get(i).get(j).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
    	    	} else {
    	    		listsR.get(i).get(j).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
    	    	}
    		}
    	}
    	
    	jPanel1.repaint();
    	for (int i = 0; i < numColumns; i++) {
    		jPanels.get(i).repaint();
    	}
    }
    
    /**
     * A method to set zero in the "rights" panel.
     */
    public void setZero() {
    	for (int i = 0; i < numColumns; i++) {
    		for (int j = 0; j < numRows; j++) {
    	    	if (compType == COMPONENT_JCHECKBOX) { 		
    	    		((JCheckBox) listsR.get(i).get(j + 1)).setSelected((Boolean) false);
    	    	} else if (compType == COMPONENT_JTEXTFIELD) {
    	    		((JTextField) listsR.get(i).get(j + 1)).setText("" + 0);
    	    	}     			
    		}
    	}	
    } 
    
    /**
     * A method to get the number of rows.
     * @return the numRows
     */
    public int getNumRows() {
    	return numRows;
    }   
}
