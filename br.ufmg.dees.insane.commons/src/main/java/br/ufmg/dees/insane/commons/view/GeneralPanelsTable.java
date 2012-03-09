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
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * A class that represents a table composed by two panels.
 * @author Samuel Silva Penna & Carlos Henrique Belem Vilela
 * @since 1 September 2009
 */
public class GeneralPanelsTable extends JPanel {

	private static final long serialVersionUID = 1L;
	
	public static final int COMPONENT_JCHECKBOX = 1;
	public static final int COMPONENT_JTEXTFIELD = 2;
	
    private JPanel jPanel1;
    
    private ArrayList<JComponent> listL;
    private ArrayList<JComponent> listR;
    
    private ArrayList<String> list;
    private int compType;
    private Color foreground;
    
    private ArrayList<String> header;
    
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
    public GeneralPanelsTable(ArrayList<String> header, ArrayList<String> list, int compType, int dimension) {
    	this.header = header;
		this.list = list;
		this.compType = compType;
		this.foreground = Color.GREEN;
		this.dimComp = new Dimension(dimension, 25);
        this.dimHeader = new Dimension(dimension, 30);
        this.init();
    }
    
    /**
     * A method to initialize the panels.
     */
    private void init() {
//        jScrollPane = new JScrollPane();
        jPanel1 = new JPanel();
        enable();
    }
    
    /**
     * A method to enable the table.
     */
    public void enable() {
//        jScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
//        jScrollPane.setSize(290, 220);
//        jScrollPane.setPreferredSize(new Dimension(290, 220));
//        jScrollPane.setAutoscrolls(true);

        jPanel1.setLayout(new java.awt.GridLayout());

        for(int i = 0; i < header.size(); i++){
        	JPanel aux = new JPanel();
        	aux.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        	aux.setLayout(new BoxLayout(aux, BoxLayout.PAGE_AXIS));
        	ArrayList<JComponent> auxList = makeList(header.get(i));
        	for (int j = 0; j < auxList.size(); j++) {
        		aux.add(auxList.get(j));
    		}
        	 jPanel1.add(aux);
        }
      
//        jScrollPane.setViewportView(jPanel1);
//        parent.add(jScrollPane);
        
        
        jPanel1.repaint();
//        parent.repaint();
        this.add(jPanel1);
    }
    
    /**
     * A method to set the table's header.
     * @param header the left table's header
     */
    public void setHeader(ArrayList<String> header) {
    	this.header = header;
    }

    /**
     * A method to make the lists of the table.
     */
    private ArrayList<JComponent> makeList(String header) {
    	ArrayList<JComponent> compList = new ArrayList<JComponent>();
    	
    	JTextField headerTextField = new JTextField(header);
    	headerTextField.setHorizontalAlignment(SwingConstants.CENTER);
    	headerTextField.setBackground(headerColor);
    	headerTextField.setForeground(Color.BLACK);
    	headerTextField.setSize(dimHeader);
    	headerTextField.setMinimumSize(dimHeader);
    	headerTextField.setMaximumSize(dimHeader);
    	headerTextField.setPreferredSize(dimHeader);
    	headerTextField.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
    	headerTextField.setBounds(0, 1, dimHeader.width, dimHeader.height);
    	headerTextField.setEditable(false);
    	compList.add(headerTextField);
    	
    	for (int i = 0; i < list.size(); i++) {
			JTextField textfield = new JTextField();
			textfield.setText(list.get(i));
			textfield.setFont(new Font("Arial", Font.PLAIN, 13));
			textfield.setSize(dimComp);
			textfield.setMinimumSize(dimHeader);
			textfield.setMaximumSize(dimHeader);
			textfield.setPreferredSize(dimComp);
			textfield.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
			textfield.setHorizontalAlignment(SwingConstants.CENTER);
			compList.add(textfield);
		}
    	
    	return compList;
    }
    
//    /**
//     * A method to set the background and foreground colors of the components.
//     * @param background the background color
//     * @param foreground the foreground color
//     */
//    public void setColors(Color background, Color foreground) {
//    	this.foreground = foreground;
//    	
//    	for (int i = 1; i < listL.size(); i++) {
//			listL.get(i).setBackground(background);
//			listL.get(i).setForeground(this.foreground);
//			
//			listR.get(i).setBackground(background);
//			listR.get(i).setForeground(this.foreground);
//		}
//    	
//    	jPanel2.setBackground(background);
//		jPanel2.setForeground(this.foreground);
//		
//		jPanel3.setBackground(background);
//		jPanel3.setForeground(this.foreground);
//    }
    
    /**
     * A method to set a specific component state from the right panel.
     * @param row the row number
     * @param value the value to set
     */
    public void setComponentValue(int row, Object value) {
    	if (compType == COMPONENT_JCHECKBOX) {
    		((JCheckBox) listR.get(row + 1)).setSelected((Boolean) value);
    	} else if (compType == COMPONENT_JTEXTFIELD) {
    		((JTextField) listR.get(row + 1)).setText("" + value);
    	}
    }
    
    /**
     * A method to set a specific component state from the right panel.
     * @param row the row number
     * @param value the value to set
     */
    public void setComponentValueL(int row, Object value) {
    	((JTextField) listL.get(row + 1)).setText("" + value);
    }
    
    /**
     * A method to update the leftList.
     * @param leftList the new leftList
     */
    public void updateLeftList(ArrayList<String> leftList) {
    	list = new ArrayList<String>();
    	list = leftList;
    	
    	listL = new ArrayList<JComponent>();
    	listR = new ArrayList<JComponent>();
    	
   // 	this.makeLists();
    	
    	for (int i = 1; i < listL.size(); i++) {
    		((JTextField) listL.get(i)).setText(list.get(i - 1));
    		((JTextField) listL.get(i)).repaint();
		}
    	
    	this.enable();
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
     * A method to get a specific component value from the right panel.
     * @param row the row number
     * @return the value of the component
     */
    public Object getComponentValueAsString(int row) {
    	Object obj = null;
    	
    	if (compType == COMPONENT_JTEXTFIELD) {
    		obj = (((JTextField) listR.get(row + 1)).getText());
    		
    	}
		return obj;
    }
    
    
    /**
     * A method to set all components enabled/disabled.
     * @param enabled a boolean (true if enabled, false if disabled)
     */
    public void setEnabled(boolean enabled) {
//    	for (int i = 1; i < listL.size(); i++) {
//			listL.get(i).setEnabled(enabled);
//			listR.get(i).setEnabled(enabled);
//			
//			if (!enabled) {
//				listL.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
//	    		listR.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
//	    	} else {
//	    		listL.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
//	    		listR.get(i).setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, foreground));
//	    	}
//		}
//    	
//    	
//    	
//    	jPanel1.repaint();
    	
    	
    	
    }

//	public JScrollPane getjScrollPane() {
//		return jScrollPane;
//	}
//
//	public void setjScrollPane(JScrollPane jScrollPane) {
//		this.jScrollPane = jScrollPane;
//	}
    
}
