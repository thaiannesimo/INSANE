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

import java.awt.Dimension;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

/**
 * A class that represents a table composed by two panels.
 * @author Samuel Silva Penna & Carlos Henrique Belem Vilela
 * @since 1 September 2009
 */
public class TwoPanelsTable extends javax.swing.JFrame {

	private static final long serialVersionUID = 1L;
	
	private static final int COMPONENT_JCHECKBOX = 1;
	private static final int COMPONENT_JTEXTFIELD = 2;
	
	// Variables declaration - do not modify
    private JLabel jLabel2;
    private JLabel jLabel3;
    
    private JPanel jPanel1;
    private JPanel jPanel2;
    private JPanel jPanel3;
    
    private JScrollPane jScrollPane1;
    
    private ArrayList<JComponent> list1;
    private ArrayList<JComponent> list2;
    
    private ArrayList<String> list;
    private int compType;
    // End of variables declaration
	
    /**
     * The default constructor.
     */
    public TwoPanelsTable() {
    	initComponents();
    }
    
    /**
     * The default constructor.
     * @param leftCompList the list of components to the left panel
     * @param rightCompList the list of components to the right panel
     */
    public TwoPanelsTable(ArrayList<JComponent> leftCompList, ArrayList<JComponent> rightCompList) {
    	this.list1 = leftCompList;
    	this.list2 = rightCompList;
    	
        initComponents();
    }
    
    /**
     * A specific constructor.
     * @param leftList the list of labels of the left panel
     * @param compType the type of component to the right panel
     */
    public TwoPanelsTable(ArrayList<String> leftList, int compType) {
		this.list = leftList;
		this.compType = compType;
    	
    	this.makeLists();
        this.initComponents();
    }
    
    /**
     * This method is called from within the constructor to initialize the table.
     */
    protected void initComponents() {
        jScrollPane1 = new JScrollPane();
        jPanel1 = new JPanel();
        jPanel2 = new JPanel();
        jPanel3 = new JPanel();
        jLabel2 = new JLabel();
        jLabel3 = new JLabel();

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(null);

        jScrollPane1.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPane1.setAutoscrolls(true);

        jPanel1.setLayout(new java.awt.GridLayout());

        jPanel2.setBorder(BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new BoxLayout(jPanel2, BoxLayout.PAGE_AXIS));

        for (int i = 0; i < list1.size(); i++) {
        	jPanel2.add(list1.get(i));
		}
        
        jPanel1.add(jPanel2);

        jPanel3.setBorder(BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new BoxLayout(jPanel3, BoxLayout.PAGE_AXIS));

        for (int i = 0; i < list2.size(); i++) {
        	jPanel3.add(list2.get(i));
		}

        jPanel1.add(jPanel3);

        jScrollPane1.setViewportView(jPanel1);

        getContentPane().add(jScrollPane1);
        jScrollPane1.setBounds(0, 40, 240, 200);

        jLabel2.setHorizontalAlignment(SwingConstants.CENTER);
        //jLabel2.setBounds(110, 0, 110, 40);
        getContentPane().add(jLabel2);

        jLabel3.setHorizontalAlignment(SwingConstants.CENTER);
        //jLabel3.setBounds(0, 0, 110, 40);
        getContentPane().add(jLabel3);

        pack();
    }
    
    /**
     * A method to set the table's dimensions.
     * @param width the width of the table
     * @param height the height of the table
     */
    public void setDimensions(int width, int height) {
    	Dimension dim = new Dimension(width, height);
    	
    	this.setSize(dim);
    	this.setMaximumSize(dim);
    	this.setMinimumSize(dim);
    	this.setPreferredSize(dim);
    }
    
    /**
     * A method to set the table's header.
     * @param leftHeader the left table's header
     * @param rightHeader the right table's header
     */
    public void setHeader(String leftHeader, String rightHeader) {
    	jLabel2.setText(rightHeader);
    	jLabel3.setText(leftHeader);
    }

    /**
     * A method to make the lists of the table.
     */
    public void makeLists() {
    	ArrayList<JComponent> leftComp = new ArrayList<JComponent>();
    	for (int i = 0; i < list.size(); i++) {
			JTextField comp = new JTextField();
			comp.setText(list.get(i));
			leftComp.add(comp);
		}
    	this.list1 = leftComp;
    	
    	ArrayList<JComponent> rightComp = new ArrayList<JComponent>();
   		
    	if (compType == COMPONENT_JCHECKBOX) {
    		for (int i = 0; i < list.size(); i++) {
				JCheckBox comp = new JCheckBox();
				rightComp.add(comp);
			}
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		for (int i = 0; i < list.size(); i++) {
				JTextField comp = new JTextField();
				rightComp.add(comp);
			}
    	}
    	
    	this.list2 = rightComp;
    }
    
    /**
     * A method to set a specific component state from the right panel.
     * @param row the row number
     * @param value the value to set
     */
    public void setComponentValue(int row, Object value) {
    	if (compType == COMPONENT_JCHECKBOX) {
    		((JCheckBox) list2.get(row - 1)).setSelected((Boolean) value);
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		((JTextField) list2.get(row - 1)).setText((String) value);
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
    		obj = ((JCheckBox) list2.get(row - 1)).isSelected(); 
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		obj = ((JTextField) list2.get(row - 1)).getText();
    	}
		return obj;
    }
    
}
