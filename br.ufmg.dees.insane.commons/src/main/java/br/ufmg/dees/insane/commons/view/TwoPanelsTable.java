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
import javax.swing.border.Border;

/**
 * A class that represents a table composed by two panels.
 * @author Samuel Silva Penna & Carlos Henrique Belem Vilela
 * @since 1 September 2009
 */
public class TwoPanelsTable extends Container {

	private static final long serialVersionUID = 1L;
	
	public static final int COMPONENT_JCHECKBOX = 1;
	public static final int COMPONENT_JTEXTFIELD = 2;
	
	private JComponent parent;
	
    private JPanel jPanel1;
    private JPanel jPanel2;
    private JPanel jPanel3;
    
    private JScrollPane jScrollPane;
    
    private ArrayList<JComponent> listL;
    private ArrayList<JComponent> listR;
    
    private ArrayList<String> list;
    private int compType;
    
    private String leftHeader;
    private String rightHeader;
    
    private static Color headerColor = new Color(200, 200, 200);
	
    /**
     * The default constructor.
     * @param parent the table container of the dialog
     * @param leftList the list of labels of the left panel
     * @param compType the type of component to the right panel
     */
    public TwoPanelsTable(JComponent parent, ArrayList<String> leftList, int compType) {
    	this.parent = parent;
		this.list = leftList;
		this.compType = compType;
    }
    
    /**
     * A method to initialize the panels.
     */
    private void init() {
        jScrollPane = new JScrollPane();
        jPanel1 = new JPanel();
        jPanel2 = new JPanel();
        jPanel3 = new JPanel();
    }
    
    /**
     * A method to enable the table.
     */
    public void enable() {
    	
    	//GRID BAG LAYOUT//GridBagLayout layout = new GridBagLayout();
    	//GRID BAG LAYOUT//GridBagConstraints c = new GridBagConstraints();
    	
    	//GRID BAG LAYOUT//c.fill = GridBagConstraints.BOTH;
    	
        jScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPane.setAutoscrolls(true);

        jPanel1.setLayout(new java.awt.GridLayout());

        jPanel2.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        jPanel2.setLayout(new BoxLayout(jPanel2, BoxLayout.PAGE_AXIS));
        //GRID BAG LAYOUT//jPanel2.setLayout(layout);
        
        jPanel3.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        jPanel3.setLayout(new BoxLayout(jPanel3, BoxLayout.PAGE_AXIS));
        //GRID BAG LAYOUT//jPanel3.setLayout(layout);

        listL.get(0).setBorder(null);
        jPanel2.add(listL.get(0));
        listR.get(0).setBorder(null);
        jPanel3.add(listR.get(0));
        
        for (int i = 1; i < listL.size(); i++) {
        	//GRID BAG LAYOUT//c.weighty = 1.0;
        	//GRID BAG LAYOUT//c.gridwidth = GridBagConstraints.REMAINDER;
        	
        	listL.get(i).setBorder(this.getBorder());
        	//listL.get(i).setBorder(null);
        	//GRID BAG LAYOUT//layout.setConstraints(listL.get(i), c);
        	jPanel2.add(listL.get(i));
        	
        	listR.get(i).setBorder(this.getBorder());
        	//listR.get(i).setBorder(null);
        	//listR.get(i).setBorder(null);
        	//GRID BAG LAYOUT//layout.setConstraints(listR.get(i), c);
        	jPanel3.add(listR.get(i));
		}
        
        jPanel1.add(jPanel2);
        jPanel1.add(jPanel3);
        jScrollPane.setViewportView(jPanel1);
        
        parent.add(jScrollPane);
    }
    
//    /**
//     * A method to set the component's height.
//     * @param comp the component to set
//     * @param height the height
//     */
//    private void setComponentHeight(JComponent comp, int height) {
//    	Dimension dim = new Dimension(100, height);
//    	
//    	comp.setSize(dim);
//    	comp.setMaximumSize(dim);
//    	comp.setMinimumSize(dim);
//    	comp.setPreferredSize(dim);
//    }
//    
//    /**
//     * A method to set the component's width.
//     * @param comp the component to set
//     * @param width the width
//     */
//    private void setComponentWidth(JComponent comp, int width) {
//    	Dimension dim = new Dimension(width, 0);
//    	
//    	comp.setSize(dim);
//    	comp.setMaximumSize(dim);
//    	comp.setMinimumSize(dim);
//    	comp.setPreferredSize(dim);
//    }
    
    /**
     * A method to set the table's header.
     * @param leftHeader the left table's header
     * @param rightHeader the right table's header
     */
    public void setHeader(String leftHeader, String rightHeader) {
    	this.leftHeader = leftHeader;
    	this.rightHeader = rightHeader;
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
    	leftComp.add(headerL);
    	
    	for (int i = 0; i < list.size(); i++) {
			JTextField comp = new JTextField();
			comp.setText(list.get(i));
			comp.setFont(new Font("Arial", Font.PLAIN, 13));
			leftComp.add(comp);
		}
    	
    	this.listL = leftComp;
    	
    	// the right side list
    	ArrayList<JComponent> rightComp = new ArrayList<JComponent>();
    	
    	JTextField headerR = new JTextField(rightHeader);
    	headerR.setHorizontalAlignment(SwingConstants.CENTER);
    	headerR.setBackground(headerColor);
    	headerR.setForeground(Color.BLACK);
    	rightComp.add(headerR);
   		
    	if (compType == COMPONENT_JCHECKBOX) {
    		for (int i = 0; i < list.size(); i++) {
				JCheckBox comp = new JCheckBox();
				comp.setText("     FREE");
				comp.setToolTipText("Check it to restrict.");
				rightComp.add(comp);
			}
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		for (int i = 0; i < list.size(); i++) {
				JTextField comp = new JTextField();
				rightComp.add(comp);
			}
    	}
    	
    	this.listR = rightComp;
    	
    	this.init();
    }
    
    /**
     * A method to set the background and foreground colors of the components.
     * @param background the background color
     * @param foreground the foreground color
     */
    public void setColors(Color background, Color foreground) {
    	listL.get(0).setBackground(headerColor);
    	listL.get(0).setForeground(Color.BLACK);
    	
    	listR.get(0).setBackground(headerColor);
    	listR.get(0).setForeground(Color.BLACK);
    	
    	for (int i = 1; i < listL.size(); i++) {
			listL.get(i).setBackground(background);
			listL.get(i).setForeground(foreground);
			
			listR.get(i).setBackground(background);
			listR.get(i).setForeground(foreground);
		}
    	
    	jPanel2.setBackground(background);
		jPanel2.setForeground(foreground);
		
		jPanel3.setBackground(background);
		jPanel3.setForeground(foreground);
    }
    
    /**
     * A method to set a specific component state from the right panel.
     * @param row the row number
     * @param value the value to set
     */
    public void setComponentValue(int row, Object value) {
    	if (compType == COMPONENT_JCHECKBOX) {
    		((JCheckBox) listR.get(row + 1)).setSelected((Boolean) value);
    		if ((Boolean) value) {
    			((JCheckBox) listR.get(row + 1)).setText("     RESTRICTED");
    			((JCheckBox) listR.get(row + 1)).setToolTipText("Uncheck it to free.");
    		} else {
    			((JCheckBox) listR.get(row + 1)).setText("     FREE");
    			((JCheckBox) listR.get(row + 1)).setToolTipText("Check it to restrict.");
    		}
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		((JTextField) listR.get(row + 1)).setText("" + value);
    	}
    }
    
    /**
     * A method to get a specific component value from the right panel.
     * @param row the row number
     * @return the value of the component
     */
    public Object getComponentValue(int row) {
    	Object obj = null;
    	
    	if (compType == COMPONENT_JCHECKBOX) {
    		obj = ((JCheckBox) listR.get(row + 1)).isSelected();
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		obj = Double.parseDouble(((JTextField) listR.get(row + 1)).getText());
    	}
		return obj;
    }
    
    /**
     * A method to return a bottom border.
     * @return border
     */
    public Border getBorder() {
    	return BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GREEN);
    }
    
}
