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
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshLayersSection;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.ShowImageDialog;

/** This class represents a dialog to set a cross section in a FEM Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 24/09/2007
 */
public class SectionLayersDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int option_Button = CANCEL_OPTION;
    private JButton btn_Ok, btn_Cancel;
    private JButton btn_Add, btn_Remove, btn_Example;
    private JTextField txtf_Name;
    private int w;
    private Container container;
	private NumberFormat nf;
    private ResourceBundle bundle;
	private MeshPrepModel meshModel;
	private ArrayList<String> listNames;
    private MeshLayersSection currentSection, newSection;
    private JComboBox cmb_Material;
    private DTableModel tabModel;
    private JTable table;
    private String[] columnName;
    
//	****************************************************************************  	
    
    public SectionLayersDialog(InsaneInterface frame, MeshPrepModel meshModel, MeshSection currentSection)
	{
    	this.currentSection = (MeshLayersSection)currentSection;
    	this.meshModel = meshModel;
    	this.listNames = meshModel.getDegenerationLabels();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    	this.w = 455;
    	init();
    	this.setTitle(bundle.getString("dlgCrossSec_msg14"));
    	this.setDimensionComponent(this, new Dimension(w,295)); 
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
    	this.initMaterialList();
        container = getContentPane();
        container.add(BorderLayout.NORTH,  getMainPanel());
        container.add(BorderLayout.SOUTH,  getButtonsPanel());
	} 
    
//  ****************************************************************************  
    
    /** Return the main panel. */
    private JPanel getMainPanel()
    {
        JPanel mainPanel = new JPanel();
	    this.setDimensionComponent(mainPanel, new Dimension(w,225));
	    mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    
	    mainPanel.add(getNamePanel());
	    mainPanel.add(getSectionPanel());
	    this.updateFields();

    	return mainPanel;
    }    
        
//  ****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public JPanel getNamePanel()
    {   
        Dimension dimPanel 		= new Dimension(w,55);
        Dimension dimTxtf 	    = new Dimension(w-20,25);
        
        JPanel namePanel = new JPanel();
        namePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        namePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg4")));
        this.setDimensionComponent(namePanel, dimPanel);
        
        txtf_Name = new JTextField();
        this.setDimensionComponent(txtf_Name, dimTxtf);

        namePanel.add(txtf_Name);
        
    	return namePanel;
    }    
  
//  ****************************************************************************       
 
    private JPanel getSectionPanel()
    {
    	Dimension dimPanel        = new Dimension(w, 170);
    	
    	Dimension dimPanelTable   = new Dimension(315, 140);
    	Dimension dimScrollPanel  = new Dimension(315, 140);
    	Dimension dimTable        = new Dimension(290, 140);
    	
    	Dimension dimPanelButtons = new Dimension(100, 140);
    	Dimension dimButtons      = new Dimension(100, 25);
    	
    	JPanel sectionPanel = new JPanel();
    	sectionPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10 , 0));
    	sectionPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgSecLayers_msg2")));
  		this.setDimensionComponent(sectionPanel, dimPanel);
  		
  		//----------------------------------------------------------------------

    	JPanel panelTable = new JPanel();
    	panelTable.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
  		this.setDimensionComponent(panelTable, dimPanelTable);
  		
  		columnName = new String[3]; 
  		columnName[0] = bundle.getString("dlgSecLayers_msg1");
  		columnName[1] = "h";
  		columnName[2] = "Material";
  		Object[][] cells = new Object[0][3];
  		
  		tabModel = new DTableModel(0, 3);
  		tabModel.setDataVector(cells, columnName);
  		
  	    table = new JTable(tabModel);
  		table.setVisible(true);
  		table.setRowHeight(25);
  		table.setRowSelectionAllowed(true);
  		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
  		this.setDimensionComponent(table, dimTable);
  		
  		this.setTableFeatures();

  		JScrollPane scrollPanel = new JScrollPane(table);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimScrollPanel);
  		
  		panelTable.add(scrollPanel);
  		
  		//----------------------------------------------------------------------
  		
    	JPanel panelButtons = new JPanel();
    	panelButtons.setLayout(new BoxLayout(panelButtons, BoxLayout.Y_AXIS));
  		this.setDimensionComponent(panelButtons, dimPanelButtons);
  		
    	btn_Add = new JButton(bundle.getString("btnAdd"));
        this.setDimensionComponent(btn_Add, dimButtons);
        btn_Add.addActionListener(this);
        
    	btn_Remove = new JButton(bundle.getString("btnRemove"));
        this.setDimensionComponent(btn_Remove, dimButtons);
        btn_Remove.addActionListener(this);
        
    	btn_Example = new JButton(bundle.getString("btnExample"));
        this.setDimensionComponent(btn_Example, dimButtons);
        btn_Example.addActionListener(this);

        panelButtons.add(btn_Add);
        panelButtons.add(this.includeSpace());
        panelButtons.add(btn_Remove);
        panelButtons.add(this.includeSpace());
        panelButtons.add(btn_Example);
        
  		//----------------------------------------------------------------------
        
        sectionPanel.add(panelTable);
        sectionPanel.add(panelButtons);

    	return sectionPanel;
    }
        
//  ****************************************************************************    
    
    private JPanel getButtonsPanel()
    {
    	Dimension dimButtons  = new Dimension(85, 25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
	    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15 , 0));
    	
        btn_Ok = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btn_Ok, dimButtons);
        btn_Ok.addActionListener(this);

        btn_Cancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btn_Cancel, dimButtons);
        btn_Cancel.addActionListener(this);
        getRootPane().setDefaultButton(btn_Cancel);
    	        
	    panelButtons.add(btn_Ok);
        panelButtons.add(btn_Cancel);
        
    	return panelButtons;
    }
    
//  ****************************************************************************
    
    private JComboBox initMaterialList()
    {
  		cmb_Material = new JComboBox();

  		if (meshModel.getMaterialsList().size() != 0)
  		{
  			for (int i=0; i<meshModel.getMaterialsList().size(); i++)
  			{
  				cmb_Material.addItem(meshModel.getMaterialsList().get(i).getLabel());
  			}
  		}
  		else
  		{
  			cmb_Material.addItem(bundle.getString("dlgMaterial_msg12"));
  		}
  		
		cmb_Material.setPreferredSize(new Dimension(255,25));
  		cmb_Material.setSelectedIndex(0);
  		
  		return cmb_Material;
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
    
    private void applyChanges()
    {
    	this.closeTableEditors();
        	
		newSection.setLabel(txtf_Name.getText());

		try 
		{	
	        for(int i=0; i<table.getRowCount(); i++)
	        {
        		double h = Double.parseDouble((String)table.getModel().getValueAt(i, 1));
        		MeshMaterial mat = meshModel.getMaterial(((String)table.getModel().getValueAt(i, 2)));

        		if (this.currentSection == null) 
        		{ 
            		newSection.getH_layers().add(h);
            		newSection.getLayerMaterial().add(mat); 
        		}
        		else
        		{
        			newSection.getH_layers().set(i, h);
        			newSection.getLayerMaterial().set(i, mat);
        		}
	        }
	        
	        double hTotal = 0;
	        for(int i=0; i<newSection.getH_layers().size(); i++)
	        {
	        	hTotal += newSection.getH_layers().get(i);
	        }
	        
	        newSection.setHeight(hTotal);
			
			this.setVisible(false);
			this.option_Button = OK_OPTION;
		} 
		catch (Exception ex) 
		{
			Toolkit.getDefaultToolkit().beep();
			String msg = bundle.getString("dlgAlertMsg2");
			JOptionPane.showMessageDialog(this, msg,
					bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			this.setVisible(true);
		}
    }
    
//  ****************************************************************************    
     
    /** Adds a new line at load cases table */
    private void addLayer()
    {
    	double h = 1.0;
    	MeshMaterial mat = meshModel.getMaterialsList().get(0);
    	
		newSection.getH_layers().add(h);
		newSection.getLayerMaterial().add(mat);
    	
    	Object[] newLine = new Object[3];
    	newLine[0] = table.getRowCount() + 1;
    	newLine[1] = ""+h;
    	newLine[2] = mat.getLabel();
    	this.tabModel.addRow(newLine);
    }
    
//  **************************************************************************** 
    
    /** Removes the selected line at load cases table */
    private void removeLayer()
    {
    	this.closeTableEditors();
    	
        int sel = table.getSelectedRow();
    	
    	if (sel >=0)
    	{
	        tabModel.removeRow(sel);
	        newSection.getH_layers().remove(sel);
	        newSection.getLayerMaterial().remove(sel);
	        
	        for (int i=0; i<table.getRowCount(); i++)
	        { 
	        	tabModel.setValueAt(i+1, i, 0); 
	        }
    	}
    } 
    
//  ****************************************************************************
    
    /** Updates all fields of this dialog. */
    private void updateFields()
    {
        nf = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
  		nf.setMaximumFractionDigits(3);
  		nf.setMinimumFractionDigits(1);
  		
    	if (this.currentSection == null)
		{ 
    		newSection = new MeshLayersSection();
    		newSection.setType(bundle.getString("dlgCrossSec_msg14")); // Layers
        	txtf_Name.setText(bundle.getString("dlgCrossSec_msg5") + (listNames.size() + 1));
		}
    	else
		{ 
    		newSection = currentSection;
        	txtf_Name.setText(currentSection.getLabel());
        	
    		int nL = currentSection.getH_layers().size();
	  		Object[][] cells = new Object[nL][3];
	    	for (int i=0; i<nL; i++)
	    	{
		  		cells[i][0] = i + 1;
		  		cells[i][1] = ""+currentSection.getH_layers().get(i);
		  		cells[i][2] = ""+currentSection.getLayerMaterial().get(i).getLabel();
	    	}
	  		tabModel = new DTableModel(nL, 3);
	  		tabModel.setDataVector(cells, columnName);
	  		table.setModel(tabModel);
	  		this.setTableFeatures();
	  		table.repaint();
    	}
    }       
    
//  ****************************************************************************
    
    /** Closes the table's editor. */
    private void closeTableEditors()
    {
        TableColumnModel columnModel = table.getColumnModel();
        columnModel.getColumn(1).getCellEditor().stopCellEditing();
        columnModel.getColumn(2).getCellEditor().stopCellEditing();
    }
    	
//  ****************************************************************************

    /** The actionPerformed method. */
    public void actionPerformed(ActionEvent e) {

    	if (e.getSource() == btn_Ok)              { this.applyChanges(); }
        else if (e.getSource() == btn_Add)        { this.addLayer(); }
        else if (e.getSource() == btn_Remove)     { this.removeLayer(); }
        else if (e.getSource() == btn_Example)
        {
	    	String titulo = bundle.getString("dlgSecLayers_msg2");
	    	String fig    = "SecLayers.gif";
	    	new ShowImageDialog(this, titulo, fig);
        }
    	else
    	{ 
    		this.setVisible(false); 
        	this.option_Button = CANCEL_OPTION;
        	this.dispose();
    	}  
    } 
    

//  ****************************************************************************
    
    /** Returns the option_button. */
    public int getOptionButton()
    {
    	return this.option_Button;
    } 
    
//  ****************************************************************************
    
    /** Returns the section name. */
    public String getSectionName()
    {
    	return this.txtf_Name.getText();
    }  
    
//	****************************************************************************
    
    /** Sets the columns size and columns editor for the table. */
    private void setTableFeatures()
    {
  		table.getColumnModel().getColumn(0).setPreferredWidth(30);
        table.getColumnModel().getColumn(1).setPreferredWidth(40);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);	
        
        TableColumnModel columnModel = table.getColumnModel();
        columnModel.getColumn(1).setCellEditor(new DefaultCellEditor(new JTextField("")));
        columnModel.getColumn(2).setCellEditor(new DefaultCellEditor(this.cmb_Material));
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
     		if (col == 0) 
     			{ return false; } 
     		else 
     			{ return true; }
     	}  	
    }      
        	
//  ****************************************************************************
}
