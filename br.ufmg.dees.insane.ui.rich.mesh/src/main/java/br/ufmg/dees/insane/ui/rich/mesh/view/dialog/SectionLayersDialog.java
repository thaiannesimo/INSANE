package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Thickness;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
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
    private Degeneration currentDegen;
    private Thickness th;
    private JComboBox cmb_Material;
    private DTableModel tabModel;
    private JTable table;

//	****************************************************************************  	
    
    public SectionLayersDialog(InsaneInterface frame, MeshPrepModel meshModel, Degeneration currentDegen)
	{
    	this.currentDegen = currentDegen;
    	this.meshModel = meshModel;
    	this.listNames = meshModel.getDegenerationLabels();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    	this.w = 425;
    	init();
    	this.setTitle(bundle.getString("dlgCrossSec_msg14"));
    	this.setDimensionComponent(this, new Dimension(w,335)); 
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
        container = getContentPane();
        container.add(BorderLayout.NORTH,  getMainPanel());
        container.add(BorderLayout.SOUTH,  getButtonsPanel());
	} 
    
//  ****************************************************************************  
    
    /** Return the main panel. */
    private JPanel getMainPanel()
    {
        JPanel mainPanel = new JPanel();
	    this.setDimensionComponent(mainPanel, new Dimension(w,265));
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
    	Dimension dimPanel        = new Dimension(w, 210);
    	
    	Dimension dimPanelTable   = new Dimension(405, 140);
    	Dimension dimScrollPanel  = new Dimension(405, 140);
    	Dimension dimTable        = new Dimension(380, 140);
    	
    	Dimension dimPanelButtons = new Dimension(w, 40);
    	Dimension dimButtons      = new Dimension(85, 25);
    	
    	JPanel sectionPanel = new JPanel();
    	sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.Y_AXIS));
    	sectionPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgSecLayers_msg2")));
  		this.setDimensionComponent(sectionPanel, dimPanel);
  		
  		//----------------------------------------------------------------------

    	JPanel panelTable = new JPanel();
    	panelTable.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
  		this.setDimensionComponent(panelTable, dimPanelTable);
  		
  		String[] columnName = { bundle.getString("dlgSecLayers_msg1"), 
  				              "x", "y", "z", "Material" };
  		Object[][] cells = new Object[0][5];
  		
  		tabModel = new DTableModel(0, 5);
  		tabModel.setDataVector(cells, columnName);
  		
  	    table = new JTable(tabModel);
  		table.setVisible(true);
  		table.setRowHeight(20);
  		table.setRowSelectionAllowed(true);
  		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
  		table.getColumnModel().getColumn(0).setPreferredWidth(30);
        table.getColumnModel().getColumn(1).setPreferredWidth(40);
        table.getColumnModel().getColumn(2).setPreferredWidth(40);
        table.getColumnModel().getColumn(3).setPreferredWidth(40);
        table.getColumnModel().getColumn(4).setPreferredWidth(230);
  		this.setDimensionComponent(table, dimTable);
  		
        TableColumnModel columnModel = table.getColumnModel();
        for (int i=1; i<=3; i++)
        	{ columnModel.getColumn(i).setCellEditor(new DefaultCellEditor(new JTextField(""))); }
        columnModel.getColumn(4).setCellEditor(new DefaultCellEditor(this.initMaterialList()));

  		JScrollPane scrollPanel = new JScrollPane(table);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimScrollPanel);
  		
  		panelTable.add(scrollPanel);
  		
  		//----------------------------------------------------------------------
  		
    	JPanel panelButtons = new JPanel();
    	panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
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
        panelButtons.add(btn_Remove);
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

    /** The actionPerformed method. */
    public void actionPerformed(ActionEvent e) {

    	if (e.getSource() == btn_Ok)
    	{
			th.setLabel(txtf_Name.getText());
			th.setOriginalLabel(bundle.getString("dlgCrossSec_msg20")); // Layers
			if (this.currentDegen == null) 
				{ meshModel.getDegenerationsList().add(th); }
			
			this.setVisible(false);
			this.option_Button = OK_OPTION;

//    		try 
//    		{	
//    			this.setVisible(false);
//    			this.option_Button = OK_OPTION;
//    		} 
//    		catch (Exception ex) 
//    		{
//    			Toolkit.getDefaultToolkit().beep();
//    			String msg = bundle.getString("dlgAlertMsg2");
//    			JOptionPane.showMessageDialog(this, msg,
//    					bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
//    			this.setVisible(true);
//    		}
			
    	}
        else if (e.getSource() == btn_Add)    { this.addLayer(); }
        else if (e.getSource() == btn_Remove) { this.removeLayer(); }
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
    
    /** Updates all fields of this dialog. */
    private void updateFields()
    {
        nf = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
  		nf.setMaximumFractionDigits(3);
  		nf.setMinimumFractionDigits(1);
  		
    	if (this.currentDegen == null)
		{ 
    		th = new Thickness();
        	txtf_Name.setText(bundle.getString("dlgCrossSec_msg5") + (listNames.size() + 1));
		}
    	else
		{ 
    		th = (Thickness)currentDegen; 
        	txtf_Name.setText(th.getLabel());
        	//cmb_Material.setSelectedItem(th.getMaterial().getLabel());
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
    
//  ****************************************************************************    
    
    
    /** Adds a new line at load cases table */
    private void addLayer()
    {
    	Object[] newLine = new Object[5];
    	newLine[0] = table.getRowCount() + 1;
    	newLine[1] = ""+0.0;
    	newLine[2] = ""+0.0;
    	newLine[3] = ""+0.0;
    	newLine[4] = "";
    	this.tabModel.addRow(newLine);
    }
    
//  **************************************************************************** 
    
    /** Removes the selected line at load cases table */
    private void removeLayer()
    {
        TableColumnModel columnModel = table.getColumnModel();
        for (int i=1; i<=4; i++)
        {
        	columnModel.getColumn(i).getCellEditor().stopCellEditing();
        }
    	
        int sel = table.getSelectedRow();
    	
    	if (sel >=0)
    	{
	        tabModel.removeRow(sel);
	        
	        for (int i=0; i<table.getRowCount(); i++)
	        { 
	        	tabModel.setValueAt(i+1, i, 0); 
	        }
    	}
    }      
    
//	****************************************************************************
    
	/** Return a JLabel called space and put it between the buttons. */
    @SuppressWarnings("unused")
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
        
//	****************************************************************************
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	new SectionLayersDialog(null, null, null);
    }    
    	
//  ****************************************************************************
}
