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

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/** This class represents a dialog to set a cross section to MeshModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 23/10/2007
 * @version 23/10/2007
 */
public class ModelCrossSectionDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private JButton Btn_Close;
    private JButton btn_Add, btn_Remove, btn_Modify, btn_Apply;
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private int w;
    private Container container;
	private NumberFormat nf;
    private ResourceBundle bundle;
	private MeshPrepModel meshModel;
	private int secIndex;
    private JComboBox cmb_Degeneration;
    private JTable tableSection;
    private DTableModel sectionTabModel;
    private String[] columnName;

	
//	****************************************************************************  	
    
    public ModelCrossSectionDialog(InternalInterfaceMesh parent)
	{
    	this.intFrame = parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.meshModel = intFrame.getController().getMeshModel();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.w = 485;
    	init();
    	this.setTitle(bundle.getString("dlgCrossSec_msg0"));
    	this.setDimensionComponent(this, new Dimension(w,400)); 
        this.setLocationRelativeTo(frame); 
        this.setResizable(false);
        this.setModal(true);
        this.validate();
        this.setVisible(true);
	}
    
//	****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public void init()
    {    	
        nf = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
  		nf.setMaximumFractionDigits(3);
  		nf.setMinimumFractionDigits(3);

        container = getContentPane();
        container.add(BorderLayout.NORTH,  getMainPanel());
        container.add(BorderLayout.SOUTH,  getButtonsPanel());
	} 
    
//  ****************************************************************************  
    
    /** Return the tab Restraints. */
    private JPanel getMainPanel()
    {
        JPanel mainPanel = new JPanel();
	    this.setDimensionComponent(mainPanel, new Dimension(w,330));
	    mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    
	    mainPanel.add(getSectionsModePanel());
	    mainPanel.add(getSectionsPanel());

    	return mainPanel;
    }
    
//  ****************************************************************************
    
    private JPanel getSectionsModePanel()
    {
    	Dimension dimPanel         = new Dimension(w, 55);
    	Dimension dimComboBox      = new Dimension(w-20, 25);
    	
    	JPanel sectionsModePanel = new JPanel();
    	sectionsModePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg15")));
    	sectionsModePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0 , 0));
  		this.setDimensionComponent(sectionsModePanel, dimPanel);
  		
  		// ComboBox
  		cmb_Degeneration = new JComboBox();
  		cmb_Degeneration.addItem(bundle.getString("dlgCrossSec_msg16"));
  		cmb_Degeneration.addItem(bundle.getString("dlgCrossSec_msg17"));
  		cmb_Degeneration.addItem(bundle.getString("dlgCrossSec_msg18"));
  		cmb_Degeneration.addItem(bundle.getString("dlgCrossSec_msg19"));
  		cmb_Degeneration.addItem(bundle.getString("dlgCrossSec_msg20"));
  		cmb_Degeneration.addItem(bundle.getString("dlgCrossSec_msg21"));
  		cmb_Degeneration.addItem(bundle.getString("dlgCrossSec_msg22"));
  		cmb_Degeneration.setPreferredSize(dimComboBox);
  		cmb_Degeneration.setSelectedIndex(0);
  		
  		sectionsModePanel.add(cmb_Degeneration); 
  		
  		return sectionsModePanel;
    }
    
//  ****************************************************************************
    
    private JPanel getSectionsPanel()
    {
    	Dimension dimSectionsPanel = new Dimension(w, 275);
    	
    	Dimension dimPanel1a       = new Dimension(345, 245);
    	Dimension dimScrollPanel   = new Dimension(345, 245);
    	Dimension dimTable         = new Dimension(320, 245);
    	
    	Dimension dimPanel1b       = new Dimension(100, 245);
    	Dimension dimButtons       = new Dimension(100, 25);
		
    	JPanel sectionsPanel = new JPanel();
    	sectionsPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg1")));
    	sectionsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10 , 0));
  		this.setDimensionComponent(sectionsPanel, dimSectionsPanel);
  		
  		//----------------------------------------------------------------------
  		
    	JPanel panel1a = new JPanel();
    	panel1a.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
  		this.setDimensionComponent(panel1a, dimPanel1a);
  		
  		Object[][] cells = new Object[0][3];
  		columnName = new String[3];
  		columnName[0] = "N";
  		columnName[1] = bundle.getString("dlgCrossSec_msg4");
  		columnName[2] = bundle.getString("dlgCrossSec_msg9");

  		sectionTabModel = new DTableModel(0, 3);
  		sectionTabModel.setDataVector(cells, columnName);
  		
  		tableSection = new JTable(sectionTabModel);
  		tableSection.setVisible(true);
  		tableSection.setRowHeight(25);
  		tableSection.setRowSelectionAllowed(true);
  		tableSection.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
	
  		this.setTableColumnsSize();
  		this.setDimensionComponent(tableSection, dimTable);
  		
  		JScrollPane scrollPanel = new JScrollPane(tableSection);  		
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setAutoscrolls(true);
  		this.setDimensionComponent(scrollPanel, dimScrollPanel);
  		
  		panel1a.add(scrollPanel);
  		
  		this.updateSectionTable();
  		
  		//----------------------------------------------------------------------
  		
  		JPanel panel1b = new JPanel();
  		panel1b.setLayout(new BoxLayout(panel1b, BoxLayout.Y_AXIS));
  		this.setDimensionComponent(panel1b, dimPanel1b);
  		
    	btn_Add = new JButton(bundle.getString("btnAdd..."));
        this.setDimensionComponent(btn_Add, dimButtons);
        btn_Add.addActionListener(this);
        
    	btn_Remove = new JButton(bundle.getString("btnRemove..."));
        this.setDimensionComponent(btn_Remove, dimButtons);
        btn_Remove.addActionListener(this);
        
    	btn_Modify = new JButton(bundle.getString("btnModify"));
        this.setDimensionComponent(btn_Modify, dimButtons);
        btn_Modify.addActionListener(this);
        
        if (meshModel.getSectionsList().isEmpty())
        {
        	btn_Add.setEnabled(true);
        	btn_Remove.setEnabled(false);
        	btn_Modify.setEnabled(false);
        }
        else
        {
        	btn_Add.setEnabled(true);
        	btn_Remove.setEnabled(true);
        	btn_Modify.setEnabled(true);
        }
        
        panel1b.add(btn_Add);
        panel1b.add(this.includeSpace());
        panel1b.add(btn_Modify);
        panel1b.add(this.includeSpace());
        panel1b.add(btn_Remove);
  		
  		//----------------------------------------------------------------------
  		
  		sectionsPanel.add(panel1a);
  		sectionsPanel.add(panel1b);
    	
  		return sectionsPanel;
    }
          
//  ****************************************************************************    
    
    private JPanel getButtonsPanel()
    {
    	Dimension dimButtons  = new Dimension(100, 25);
    	
        Btn_Close = new JButton(bundle.getString("btnClose"));
        this.setDimensionComponent(Btn_Close, dimButtons);
        Btn_Close.addActionListener(this);
        getRootPane().setDefaultButton(Btn_Close);
    	        
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
	    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 0 , 5));
        panelButtons.add(Btn_Close);
        
    	return panelButtons;
    }     

//	****************************************************************************
    
    /** Adds a new cross section to a FEM Model*/
    private void addCrossSection()
    {
    	if (!meshModel.getMaterialsList().isEmpty())
    	{
			switch (cmb_Degeneration.getSelectedIndex())
			{
				case 0: // Generic
				{
					SectionGenericDialog dlg = new SectionGenericDialog(frame, meshModel, null);
					if (dlg.getOptionButton() == 0) 
					{ 
						updateSectionTable(); 
			        	btn_Remove.setEnabled(true);
			        	btn_Modify.setEnabled(true);
					}
					break;
				}
				case 1: // Retangular
				{
					SectionRetangularDialog dlg = new SectionRetangularDialog(frame, meshModel, null);
					if (dlg.getOptionButton() == 0) 
					{ 
						updateSectionTable(); 
			        	btn_Remove.setEnabled(true);
			        	btn_Modify.setEnabled(true);
					}
					break;
				}
				case 2: // Circular
				{
					SectionCircularDialog dlg = new SectionCircularDialog(frame, meshModel, null);
					if (dlg.getOptionButton() == 0) 
					{ 
						updateSectionTable(); 
			        	btn_Remove.setEnabled(true);
			        	btn_Modify.setEnabled(true);
					}
					break;
				}
				case 3: // Shape I
				{
					SectionShapeIDialog dlg = new SectionShapeIDialog(frame, meshModel, null);
					if (dlg.getOptionButton() == 0) 
					{ 
						updateSectionTable(); 
			        	btn_Remove.setEnabled(true);
			        	btn_Modify.setEnabled(true);
					}
					break;
				}
				case 4: // Discrete
				{
					JOptionPane.showMessageDialog(this, "Not implemented yet",
			        	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
					break;
				}
				case 5: // Thickness
				{
					SectionThicknessDialog dlg = new SectionThicknessDialog(frame, meshModel, null);
					if (dlg.getOptionButton() == 0) 
					{ 
						updateSectionTable(); 
			        	btn_Remove.setEnabled(true);
			        	btn_Modify.setEnabled(true);
					}
					break;
				}	
				case 6: // Layers (Thickness)
				{
					SectionLayersDialog dlg = new SectionLayersDialog(frame, meshModel, null);
					if (dlg.getOptionButton() == 0) 
					{ 
						updateSectionTable(); 
			        	btn_Remove.setEnabled(true);
			        	btn_Modify.setEnabled(true);
					}
					break;
				}
			}
    	}
    	else
    	{
			Toolkit.getDefaultToolkit().beep();
			String msg = bundle.getString("dlgMaterial_msg13");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(this, msg,
				bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
    	}
    }
    
//	****************************************************************************
    
    /** Removes a cross section from a FEM Model*/
    private void removeCrossSection()
    {
		if(!meshModel.getSectionsList().isEmpty())
		{
			secIndex  = tableSection.getSelectedRow();
			String secName = meshModel.getSectionsList().get(secIndex).getLabel();
			
			int value;
			value = JOptionPane.showConfirmDialog(this,
				bundle.getString("dlgCrossSec_msg6") + secName,
				bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (value == JOptionPane.YES_OPTION)
			{
				meshModel.getSectionsList().remove(secIndex);
				updateSectionTable();
				
				if (meshModel.getSectionsList().isEmpty())
				{
		        	btn_Remove.setEnabled(false);
		        	btn_Modify.setEnabled(false);
				}
			}
		}
    }
    
//	****************************************************************************
    
    /** Modifies a cross section from a FEM Model*/
    private void modifyCrossSection()
    {
    	secIndex = tableSection.getSelectedRow();
    	
    	if (secIndex >= 0)
    	{
	    	MeshSection section = meshModel.getSectionsList().get(secIndex);
	    	
	    	if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg10")))
	    	{
				SectionGenericDialog dlg = new SectionGenericDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) { updateSectionTable(); }
	    	}
	    	else if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg11")))
	    	{
	    		SectionRetangularDialog dlg = new SectionRetangularDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) { updateSectionTable(); }
	    	}
	    	else if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg24")))
	    	{
	    		SectionCircularDialog dlg = new SectionCircularDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) { updateSectionTable(); }
	    	}
	    	else if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg25")))
	    	{
	    		SectionShapeIDialog dlg = new SectionShapeIDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) { updateSectionTable(); }
	    	}
	    	else if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg13")))
	    	{
				SectionThicknessDialog dlg = new SectionThicknessDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) { updateSectionTable(); }
	    	}
	    	else if (section.getType().equalsIgnoreCase(bundle.getString("dlgCrossSec_msg14")))
	    	{
				SectionLayersDialog dlg = new SectionLayersDialog(frame, meshModel, section);
				if (dlg.getOptionButton() == 0) { updateSectionTable(); }
	    	}
    	}
    }

//  ****************************************************************************
    	
    /** Sets the dimensions for the components. */
    private void setDimensionComponent(Component comp, Dimension dim)
    {
    	comp.setSize(dim);
    	comp.setPreferredSize(dim);
    	comp.setMinimumSize(dim);
    	comp.setMaximumSize(dim);
    }       
    	
//  ****************************************************************************

    /** The actionPerformed method. */
    public void actionPerformed(ActionEvent e) {

    	if (e.getSource() == btn_Apply)
    	{
    		//updateSectionTable();
    		this.setVisible(false);
    	}
    	else if (e.getSource() == btn_Add)          { this.addCrossSection(); }
    	else if (e.getSource() == btn_Remove)       { this.removeCrossSection(); }
    	else if (e.getSource() == btn_Modify)       { this.modifyCrossSection(); }
    	else 
    	{ 
    		this.setVisible(false); 
    		this.dispose();
    	}  
    } 
    
//  ****************************************************************************  
    
    /** Updates the name of the load cases by combination. */
    private void updateSectionTable()
    { 
    	if (!meshModel.getSectionsList().isEmpty())
	    {
        	ArrayList<MeshSection> sectionList = meshModel.getSectionsList();
            
        	int nSec = sectionList.size();
	  		Object[][] cells = new Object[nSec][3];
	    	
	    	for (int i=0; i<nSec; i++)
	    	{
		  		cells[i][0] = i + 1;
		  		cells[i][1] = sectionList.get(i).getLabel();
		  		cells[i][2] = sectionList.get(i).getType();
	    	}
	    	sectionTabModel = new DTableModel(nSec, 3);
	    	sectionTabModel.setDataVector(cells, columnName);
	    	tableSection.setModel(sectionTabModel);
	  		this.setTableColumnsSize();
	  		tableSection.repaint();
	    }
    	else
    	{
    		Object[][] cells = new Object[0][3];
	  		sectionTabModel = new DTableModel(0, 3);
	  		sectionTabModel.setDataVector(cells, columnName);
	  		tableSection.setModel(sectionTabModel);
	  		this.setTableColumnsSize();
	  		tableSection.repaint();
    	}
    }    
    
//	**************************************************************************** 
    
    /** Sets the size of all columns table. */
    private void setTableColumnsSize()
    {
    	tableSection.getColumnModel().getColumn(0).setPreferredWidth(30);
    	tableSection.getColumnModel().getColumn(1).setPreferredWidth(200);
    	tableSection.getColumnModel().getColumn(2).setPreferredWidth(90);
    }    
    
//	****************************************************************************  
    
    /** This class represents a table model. */
    private class DTableModel extends DefaultTableModel {
     	   
     	private static final long serialVersionUID = 1L;

     	public DTableModel(int nRows, int nColumns)
    	{
     		super.setRowCount(nRows);
     		super.setColumnCount(nColumns);
    	}
     	
     	@Override
     	public boolean isCellEditable(int row, int col) {
     		return false; 
     	}
    }     
    
//	****************************************************************************
    
    /** Return a JLabel called space and put it between the buttons. */
    private JLabel includeSpace()
    {
        JLabel space = new JLabel();
        this.setDimensionComponent(space, new Dimension(10, 10));
    	return space;
    }        
    
//	****************************************************************************
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	new ModelCrossSectionDialog(null);
    }    
    	
//  ****************************************************************************
}
