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

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;

/**
 * A class that represents a table composed by 3 panels  (Left + Right + Right).
 * @author Samuel Silva Penna & Carlos Henrique Belem Vilela & Debora Coelho Cordeiro
 * @since 1 September 2009
 */
public class ThreePanelsTableLRR extends Container {

	private static final long serialVersionUID = 1L;
	
	public static final int COMPONENT_JCHECKBOX = 1;
	public static final int COMPONENT_JTEXTFIELD = 2;
	
	private JComponent parent;
	
    private JPanel jPanel1;
    private JPanel jPanel2;
    private JPanel jPanel3;
    private JPanel jPanel4;
    
    private JScrollPane jScrollPane;
    
    private ArrayList<JComponent> listL;
    private ArrayList<JComponent> listR1;
    private ArrayList<JComponent> listR2;
    
    private ArrayList<String> list;
    private int compType;
    private Color foreground;
    
    private String leftHeader;
    private String rightHeader1;
    private String rightHeader2;
    
    private static Color headerColor = new Color(200, 200, 200);
    private Dimension dimComp = null;
    private Dimension dimHeader = null;
	
    /**
     * The default constructor.
     * @param parent the table container of the dialog
     * @param leftList the list of labels of the left panel
     * @param compType the type of component to the right panel
     * @param dimension the cell's dimension
     */
    public ThreePanelsTableLRR(JComponent parent, ArrayList<String> leftList, int compType, int dimension) {
    	this.parent = parent;
		this.list = leftList;
		this.compType = compType;
		this.foreground = Color.GREEN;
		this.dimComp = new Dimension(dimension, 25);
	    this.dimHeader = new Dimension(dimension, 30);
    }
    
    /**
     * A method to initialize the panels.
     */
    private void init() {
        jScrollPane = new JScrollPane();
        jPanel1 = new JPanel();
        jPanel2 = new JPanel();
        jPanel3 = new JPanel();
        jPanel4 = new JPanel();
    }
    
    /**
     * A method to enable the table.
     */
    public void enable() {
        jScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPane.setAutoscrolls(true);

        jPanel1.setLayout(new java.awt.GridLayout());

        jPanel2.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        jPanel2.setLayout(new BoxLayout(jPanel2, BoxLayout.PAGE_AXIS));
        
        jPanel3.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        if (compType == COMPONENT_JCHECKBOX) {
            jPanel3.setLayout(null);        	
        }  else if (compType == COMPONENT_JTEXTFIELD) {
            jPanel3.setLayout(new BoxLayout(jPanel3, BoxLayout.PAGE_AXIS));      	
        }
        
        jPanel4.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        if (compType == COMPONENT_JCHECKBOX) {
            jPanel4.setLayout(null);        	
        }   else if (compType == COMPONENT_JTEXTFIELD) {
            jPanel4.setLayout(new BoxLayout(jPanel4, BoxLayout.PAGE_AXIS));        	
        }

        for (int i = 0; i < listL.size(); i++) {
        	jPanel2.add(listL.get(i));
        	jPanel3.add(listR1.get(i));
        	jPanel4.add(listR2.get(i));
		}
        
        jPanel1.add(jPanel2);
        jPanel1.add(jPanel3);
        jPanel1.add(jPanel4);
        jScrollPane.setViewportView(jPanel1);
        
        parent.add(jScrollPane);
    }
    
    /**
     * A method to set the table's header.
     * @param leftHeader the left table's header
     * @param rightHeader1 the right table 1 header
     * @param rightHeader2 the right table 2 header
     */
    public void setHeader(String leftHeader, String rightHeader1, String rightHeader2) {
    	this.leftHeader = leftHeader;
    	this.rightHeader1 = rightHeader1;
    	this.rightHeader2 = rightHeader2;
    	
    	this.makeLists();
    }

    /**
     * A method to make the lists of the table.
     */
    private void makeLists() {
    	// the left side list
    	ArrayList<JComponent> leftComp = new ArrayList<JComponent>();
    	
    	JTextField headerL = new JTextField(leftHeader);
    	headerL.setHorizontalAlignment(SwingConstants.CENTER);
    	headerL.setBackground(headerColor);
    	headerL.setForeground(Color.BLACK);
    	headerL.setSize(dimHeader);
    	headerL.setMinimumSize(dimHeader);
    	headerL.setMaximumSize(dimHeader);
    	headerL.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
    	headerL.setBounds(0, 1, dimHeader.width, dimHeader.height);
    	headerL.setEditable(false);
    	leftComp.add(headerL);
    	
    	for (int i = 0; i < list.size(); i++) {
			JTextField comp = new JTextField();
			comp.setText(list.get(i));
			comp.setFont(new Font("Arial", Font.PLAIN, 13));
			comp.setSize(dimComp);
			comp.setMinimumSize(dimComp);
			comp.setMaximumSize(dimComp);
			comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
			comp.setHorizontalAlignment(SwingConstants.CENTER);
			comp.setEditable(false);
			leftComp.add(comp);
		}
    	
    	this.listL = leftComp;
    	
    	// the right side list (1)
    	ArrayList<JComponent> rightComp1 = new ArrayList<JComponent>();
    	
    	JTextField headerR1 = new JTextField(rightHeader1);
    	headerR1.setHorizontalAlignment(SwingConstants.CENTER);
    	headerR1.setBackground(headerColor);
    	headerR1.setForeground(Color.BLACK);
    	headerR1.setSize(dimHeader);
    	headerR1.setMinimumSize(dimHeader);
    	headerR1.setMaximumSize(dimHeader);
    	headerR1.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
    	headerR1.setBounds(0, 1, dimHeader.width, dimHeader.height);
    	headerR1.setEditable(false);
    	rightComp1.add(headerR1);
   		
    	if (compType == COMPONENT_JCHECKBOX) {
    		for (int i = 0; i < list.size(); i++) {
				JCheckBox comp = new JCheckBox();
				comp.setSize(dimComp);
				comp.setMinimumSize(dimComp);
				comp.setMaximumSize(dimComp);
				comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
				((JCheckBox) comp).setBorderPainted(true);
				comp.setBounds(0, 31 + i * 25, dimComp.width, dimComp.height);
				rightComp1.add(comp);
			}
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		for (int i = 0; i < list.size(); i++) {
				JTextField comp = new JTextField();
				comp.setSize(dimComp);
				comp.setMinimumSize(dimComp);
				comp.setMaximumSize(dimComp);
				comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
				comp.setBounds(0, 31 + i * 25, dimComp.width, dimComp.height);
				rightComp1.add(comp);
			}
    	}
    	
    	this.listR1 = rightComp1;
    	
    	// the right side list (2)
    	ArrayList<JComponent> rightComp2 = new ArrayList<JComponent>();
    	
    	JTextField headerR2 = new JTextField(rightHeader2);
    	headerR2.setHorizontalAlignment(SwingConstants.CENTER);
    	headerR2.setBackground(headerColor);
    	headerR2.setForeground(Color.BLACK);
    	headerR2.setSize(dimHeader);
    	headerR2.setMinimumSize(dimHeader);
    	headerR2.setMaximumSize(dimHeader);
    	headerR2.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
    	headerR2.setBounds(0, 1, dimHeader.width, dimHeader.height);
    	headerR2.setEditable(false);
    	rightComp2.add(headerR2);
   		
    	if (compType == COMPONENT_JCHECKBOX) {
    		for (int i = 0; i < list.size(); i++) {
				JCheckBox comp = new JCheckBox();
				comp.setSize(dimComp);
				comp.setMinimumSize(dimComp);
				comp.setMaximumSize(dimComp);
				comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
				((JCheckBox) comp).setBorderPainted(true);
				comp.setBounds(0, 31 + i * 25, dimComp.width, dimComp.height);
				rightComp2.add(comp);
			}
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		for (int i = 0; i < list.size(); i++) {
				JTextField comp = new JTextField();
				comp.setSize(dimComp);
				comp.setMinimumSize(dimComp);
				comp.setMaximumSize(dimComp);
				comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
				comp.setBounds(0, 31 + i * 25, dimComp.width, dimComp.height);
				rightComp2.add(comp);
			}
    	}
    	
    	this.listR2 = rightComp2;
    	
    	this.init();
    }
    
    /**
     * A method to set the background and foreground colors of the components.
     * @param background the background color
     * @param foreground the foreground color
     */
    public void setColors(Color background, Color foreground) {
    	this.foreground = foreground;
    	
    	for (int i = 1; i < listL.size(); i++) {
			listL.get(i).setBackground(background);
			listL.get(i).setForeground(this.foreground);
			
			listR1.get(i).setBackground(background);
			listR1.get(i).setForeground(this.foreground);
			
			listR2.get(i).setBackground(background);
			listR2.get(i).setForeground(this.foreground);
		}
    	
    	jPanel2.setBackground(background);
		jPanel2.setForeground(this.foreground);
		
		jPanel3.setBackground(background);
		jPanel3.setForeground(this.foreground);
		
		jPanel4.setBackground(background);
		jPanel4.setForeground(this.foreground);
    }
    
    /**
     * A method to set a specific component state from the right panel.
     * @param row the row number
     * @param col the column number
     * @param value the value to set
     */
    public void setComponentValue(int row, int col, Object value) {
    	if (compType == COMPONENT_JCHECKBOX) {
    		if (col == 1) {
				((JCheckBox) listR1.get(row + 1)).setSelected((Boolean) value);
			} else if (col == 2) {
				((JCheckBox) listR2.get(row + 1)).setSelected((Boolean) value);			
			}
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		if (col == 1) {
				((JTextField) listR1.get(row + 1)).setText("" + value);
			} else if (col == 2) {
				((JTextField) listR2.get(row + 1)).setText("" + value);	
			}
    	}
    }
    
    /**
     * A method to get a specific component value from the right panel.
     * @param row the row number
     * @param col the column number
     * @return the value of the component
     */
    public Object getComponentValue(int row, int col) {
    	Object obj = null;
    	
    	if (compType == COMPONENT_JCHECKBOX) {
    		if (col == 1) {
				obj = ((JCheckBox) listR1.get(row + 1)).isSelected();
			} else if (col == 2) {
				obj = ((JCheckBox) listR2.get(row + 1)).isSelected();	
			}    		
    		
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		if (col == 1) {

        		obj = Double.parseDouble(((JTextField) listR1.get(row + 1)).getText());
			} else if (col == 2) {

	    		obj = Double.parseDouble(((JTextField) listR2.get(row + 1)).getText());
			}    		
    		
    	}
		return obj;
    }
    
    /**
     * A method to set all components enabled/disabled.
     * @param enabled a boolean (true if enabled, false if disabled)
     */
    public void setEnabled(boolean enabled) {
    	for (int i = 1; i < listL.size(); i++) {
			listL.get(i).setEnabled(enabled);
			listR1.get(i).setEnabled(enabled);
			listR2.get(i).setEnabled(enabled);
			
			if (!enabled) {
				listL.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
	    		listR1.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
	    		listR2.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
	    	} else {
	    		listL.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
	    		listR1.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
	    		listR2.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
	    	}
		}
    	
    	jPanel1.repaint();
    	jPanel2.repaint();
    	jPanel3.repaint();
    	
    }
    
}
