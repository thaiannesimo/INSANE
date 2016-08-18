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
import java.awt.Font;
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
 * A class that represents a table composed by 3 panels (Left + Left + Right).
 * @author Samuel Silva Penna & Carlos Henrique Belem Vilela & Debora Coelho Cordeiro
 * @since 30 July 2010
 */
public class FourPanelsTableLLRR extends Container {

	private static final long serialVersionUID = 1L;
	
	public static final int COMPONENT_JCHECKBOX = 1;
	public static final int COMPONENT_JTEXTFIELD = 2;
	
	private JComponent parent;
	
    private JPanel jPanel1;
    private JPanel jPanel2;
    private JPanel jPanel3;
    private JPanel jPanel4;
    private JPanel jPanel5;
    
    private JScrollPane jScrollPane;
    
    private ArrayList<JComponent> listL1;
    private ArrayList<JComponent> listL2;
    private ArrayList<JComponent> listR1;
    private ArrayList<JComponent> listR2;
    
    private ArrayList<String> list1;
    private ArrayList<String> list2;
    private int compType1;
    private int compType2;
    private Color foreground;
    
    private String leftHeader1;
    private String leftHeader2;
    private String rightHeader1;
    private String rightHeader2;
    
    private static Color headerColor = new Color(200, 200, 200);
    private static Dimension dimComp = new Dimension(170, 25);
    private static Dimension dimHeader = new Dimension(170, 30);
	
    /**
     * The default constructor.
     * @param parent the table container of the dialog
     * @param leftList1 the list of labels of the left panel 1
     * @param leftList2 the list of labels of the left panel 2
     * @param compType1 the type of component to the right panel
     * @param compType2 the type of component to the right panel
     */
    public FourPanelsTableLLRR(JComponent parent, ArrayList<String> leftList1, ArrayList<String> leftList2, int compType1, int compType2) {
    	this.parent = parent;
		this.list1 = leftList1;
		this.list2 = leftList2;
		this.compType1 = compType1;
		this.compType2 = compType2;
		
		this.foreground = Color.GREEN;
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
        jPanel5 = new JPanel();
        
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
        jPanel3.setLayout(new BoxLayout(jPanel3, BoxLayout.PAGE_AXIS));
        
        jPanel4.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        if (compType1 == COMPONENT_JCHECKBOX) {
            jPanel4.setLayout(null);       	
        } else if (compType1 == COMPONENT_JTEXTFIELD) {
            jPanel4.setLayout(new BoxLayout(jPanel4, BoxLayout.PAGE_AXIS));       	
        }

        jPanel5.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        if (compType2 == COMPONENT_JCHECKBOX) {
            jPanel5.setLayout(null);       	
        } else if (compType2 == COMPONENT_JTEXTFIELD) {
            jPanel5.setLayout(new BoxLayout(jPanel5, BoxLayout.PAGE_AXIS));      	
        }
        
        for (int i = 0; i < listL1.size(); i++) {
        	jPanel2.add(listL1.get(i));
        	jPanel3.add(listL2.get(i));
        	jPanel4.add(listR1.get(i));
        	jPanel5.add(listR2.get(i));
        	
		}
        
        jPanel1.add(jPanel2);
        jPanel1.add(jPanel3);
        jPanel1.add(jPanel4);
        jPanel1.add(jPanel5);
        
        jScrollPane.setViewportView(jPanel1);
        
        parent.add(jScrollPane);
    }
    
    /**
     * A method to set the table's header.
     * @param leftHeader1 the left table 1 header
     * @param leftHeader2 the left table 2 header
     * @param rightHeader1 the right table header
     * @param rightHeader2 the right table header
     */
	public void setHeader(String leftHeader1, String leftHeader2, String rightHeader1, String rightHeader2) {
    	this.leftHeader1 = leftHeader1;
    	this.leftHeader2 = leftHeader2;
    	this.rightHeader1 = rightHeader1;
    	this.rightHeader2 = rightHeader2;
    	    	
    	this.makeLists();
    }

    /**
     * A method to make the lists of the table.
     */
    private void makeLists() {
    	// the left side list (1)
    	ArrayList<JComponent> leftComp1 = new ArrayList<JComponent>();
    	
    	JTextField headerL1 = new JTextField(leftHeader1);
    	headerL1.setHorizontalAlignment(SwingConstants.CENTER);
    	headerL1.setBackground(headerColor);
    	headerL1.setForeground(Color.BLACK);
    	headerL1.setSize(dimHeader);
    	headerL1.setMinimumSize(dimHeader);
    	headerL1.setMaximumSize(dimHeader);
    	headerL1.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
    	headerL1.setEditable(false);
    	leftComp1.add(headerL1);
    	
    	for (int i = 0; i < list1.size(); i++) {
			JTextField comp = new JTextField();
			comp.setText(list1.get(i));
			comp.setFont(new Font("Arial", Font.PLAIN, 13));
			comp.setSize(dimComp);
			comp.setMinimumSize(dimComp);
			comp.setMaximumSize(dimComp);
			comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
			comp.setHorizontalAlignment(SwingConstants.CENTER);
			comp.setEditable(false);
			leftComp1.add(comp);
		}
    	
    	this.listL1 = leftComp1;
    	
    	// the left side list (2)
    	ArrayList<JComponent> leftComp2 = new ArrayList<JComponent>();
    	
    	JTextField headerL2 = new JTextField(leftHeader2);
    	headerL2.setHorizontalAlignment(SwingConstants.CENTER);
    	headerL2.setBackground(headerColor);
    	headerL2.setForeground(Color.BLACK);
    	headerL2.setSize(dimHeader);
    	headerL2.setMinimumSize(dimHeader);
    	headerL2.setMaximumSize(dimHeader);
    	headerL2.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
    	headerL2.setEditable(false);
    	leftComp2.add(headerL2);
    	
    	for (int i = 0; i < list2.size(); i++) {
			JTextField comp = new JTextField();
			comp.setText(list2.get(i));
			comp.setFont(new Font("Arial", Font.PLAIN, 13));
			comp.setSize(dimComp);
			comp.setMinimumSize(dimComp);
			comp.setMaximumSize(dimComp);
			comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
			comp.setHorizontalAlignment(SwingConstants.CENTER);
			comp.setEditable(false);
			leftComp2.add(comp);
		}
    	
    	this.listL2 = leftComp2;
    	
    	// the right side list
    	ArrayList<JComponent> rightComp = new ArrayList<JComponent>();
    	
    	JTextField headerR = new JTextField(rightHeader1);
    	headerR.setHorizontalAlignment(SwingConstants.CENTER);
    	headerR.setBackground(headerColor);
    	headerR.setForeground(Color.BLACK);
    	headerR.setSize(dimHeader);
    	headerR.setMinimumSize(dimHeader);
    	headerR.setMaximumSize(dimHeader);
    	headerR.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
    	headerR.setBounds(0, 0, dimHeader.width, dimHeader.height);
    	headerR.setEditable(false);
    	rightComp.add(headerR);
   		
    	if (compType1 == COMPONENT_JCHECKBOX) {
    		for (int i = 0; i < list1.size(); i++) {
				JCheckBox comp = new JCheckBox();
				comp.setSize(dimComp);
				comp.setMinimumSize(dimComp);
				comp.setMaximumSize(dimComp);
				comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
				((JCheckBox) comp).setBorderPainted(true);
				comp.setBounds(0, 31 + i * 25, dimComp.width, dimComp.height);
				rightComp.add(comp);
			}
    	} else if (compType1 == COMPONENT_JTEXTFIELD) {
    		for (int i = 0; i < list1.size(); i++) {
				JTextField comp = new JTextField();
				comp.setSize(dimComp);
				comp.setMinimumSize(dimComp);
				comp.setMaximumSize(dimComp);
				comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
				comp.setBounds(0, 31 + i * 25, dimComp.width, dimComp.height);
				rightComp.add(comp);
			}
    	}
    	
    	this.listR1 = rightComp;
    	
    	// the right side list
    	ArrayList<JComponent> rightComp2 = new ArrayList<JComponent>();
    	
    	JTextField headerR2 = new JTextField(rightHeader2);
    	headerR2.setHorizontalAlignment(SwingConstants.CENTER);
    	headerR2.setBackground(headerColor);
    	headerR2.setForeground(Color.BLACK);
    	headerR2.setSize(dimHeader);
    	headerR2.setMinimumSize(dimHeader);
    	headerR2.setMaximumSize(dimHeader);
    	headerR2.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
    	headerR2.setBounds(0, 0, dimHeader.width, dimHeader.height);
    	headerR2.setEditable(false);
    	rightComp2.add(headerR2);
   		
    	if (compType2 == COMPONENT_JCHECKBOX) {
    		for (int i = 0; i < list1.size(); i++) {
				JCheckBox comp = new JCheckBox();
				comp.setSize(dimComp);
				comp.setMinimumSize(dimComp);
				comp.setMaximumSize(dimComp);
				comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
				((JCheckBox) comp).setBorderPainted(true);
				comp.setBounds(0, 31 + i * 25, dimComp.width, dimComp.height);
				rightComp2.add(comp);
			}
    	} else if (compType2 == COMPONENT_JTEXTFIELD) {
    		for (int i = 0; i < list1.size(); i++) {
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
    	
    	for (int i = 1; i < listL1.size(); i++) {
			listL1.get(i).setBackground(background);
			listL1.get(i).setForeground(this.foreground);
			
			listL2.get(i).setBackground(background);
			listL2.get(i).setForeground(this.foreground);
			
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
		
		jPanel5.setBackground(background);
		jPanel5.setForeground(this.foreground);
    }
    
    /**
     * A method to set a specific component state from the right panel.
     * @param row the row number
     * @param value the value to set
     */
    public void setComponentValueCol1(int row, Object value) {
    	if (compType1 == COMPONENT_JCHECKBOX) {
			((JCheckBox) listR1.get(row + 1)).setSelected((Boolean) value);
    	} else if (compType1 == COMPONENT_JTEXTFIELD) {
			((JTextField) listR1.get(row + 1)).setText("" + value);
    	}
    }
    
    /**
     * A method to set a specific component state from the right panel.
     * @param row the row number
     * @param value the value to set
     */
    public void setComponentValueCol2(int row, Object value) {
    	if (compType2 == COMPONENT_JCHECKBOX) {
			((JCheckBox) listR2.get(row + 1)).setSelected((Boolean) value);
    	} else if (compType2 == COMPONENT_JTEXTFIELD) {
			((JTextField) listR2.get(row + 1)).setText("" + value);
    	}
    }
    
    /**
     * A method to get a specific component value from the right panel.
     * @param row the row number
     * @return the value of the component
     */
    public Object getComponentValueCol1(int row) {
    	Object obj = null;
    	if (compType1 == COMPONENT_JCHECKBOX) {
			obj = ((JCheckBox) listR1.get(row + 1)).isSelected();
    	} else if (compType1 == COMPONENT_JTEXTFIELD) {
       		obj = Double.parseDouble(((JTextField) listR1.get(row + 1)).getText());
    	}
		return obj;
    }
    
    /**
     * A method to get a specific component value from the right panel.
     * @param row the row number
     * @return the value of the component
     */
    public Object getComponentValueCol2(int row) {
    	Object obj = null;
    	if (compType2 == COMPONENT_JCHECKBOX) {
			obj = ((JCheckBox) listR2.get(row + 1)).isSelected();
    	} else if (compType2 == COMPONENT_JTEXTFIELD) {
       		obj = Double.parseDouble(((JTextField) listR2.get(row + 1)).getText());
    	}
		return obj;
    }
    
    
    /**
     * A method to set all components enabled/disabled.
     * @param enabled a boolean (true if enabled, false if disabled)
     */
    public void setEnabled(boolean enabled) {
    	for (int i = 1; i < listL1.size(); i++) {
			listL1.get(i).setEnabled(enabled);
			listL2.get(i).setEnabled(enabled);
			listR1.get(i).setEnabled(enabled);
			listR2.get(i).setEnabled(enabled);
			
			if (!enabled) {
				listL1.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
	    		listL2.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
	    		listR1.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
	    		listR2.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
	    	} else {
	    		listL1.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
	    		listL2.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
	    		listR1.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
	    		listR2.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
	    		
	    	}
		}
    	
    	jPanel1.repaint();
    	jPanel2.repaint();
    	jPanel3.repaint();
    	jPanel4.repaint();
    	jPanel5.repaint();
    	
    	
    	
    }
    
}
