package br.ufmg.dees.insane.ui.rich.geo.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.ImageIcon;
import javax.swing.JButton;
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

import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;

/** A dialog to read the beam's dimension. <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 25/10/2007
 * @version 26/10/2007
 */
public class BeamGeneratorDialog extends JDialog implements ActionListener{    
        
//-----------------------------------------------------------------------------
// Fields
//-----------------------------------------------------------------------------

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private JButton btn_Ok, btn_Cancel;
    private JButton btn_Add, btn_Remove;
    private int option_Button = CANCEL_OPTION;
    private Container container;
    private ResourceBundle bundle;
    private int w;
    private DTableModel beanTabModel;
    private JTable tableBeam;
    private JTextField txtf_x, txtf_y, txtf_z;
    private ArrayList<Double> comprVaos;
    public double Xini, Yini, Zini;
    
//-----------------------------------------------------------------------------
// Constructor
//-----------------------------------------------------------------------------
    
	/** The default Constructor. */
    public BeamGeneratorDialog(InternalInterfaceGeo intFrame)
    {
        this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.w = 300;
        this.setTitle(bundle.getString("dlgBeanGenerator_msg0"));
    	this.setDimensionComponent(this, new Dimension(w,390));
    	init();
      	this.setLocationRelativeTo(intFrame.getOwner());
    	this.setResizable(false);
        this.setModal(true);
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
	    this.setDimensionComponent(mainPanel, new Dimension(w,320));
	    mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    
	    mainPanel.add(getImagePanel());
	    mainPanel.add(getBeanPanel());
	    
    	return mainPanel;
    }     
    
//  ****************************************************************************     
        
    public JPanel getImagePanel()
    {   
        Dimension dimPanel 	    = new Dimension(w,130);
        Dimension dimPanel1a 	= new Dimension(w-20,100);
        
        JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        imagePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgBeanGenerator_msg1")));
        this.setDimensionComponent(imagePanel, dimPanel);
        
        JPanel panel1a = new JPanel();
        panel1a.setLayout(new GridLayout(1,1,2,2));
        panel1a.setBorder(BorderFactory.createLoweredBevelBorder());
        panel1a.setBackground(Color.BLACK);
        this.setDimensionComponent(panel1a, dimPanel1a);
        panel1a.add(new JLabel(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/VigaCont.gif"))));

        imagePanel.add(panel1a);
        
    	return imagePanel;
    }
    
//  ****************************************************************************
    
    private JPanel getBeanPanel()
    {
    	Dimension dimBeanPanel1       = new Dimension(w, 190);
    	
    	Dimension dimBeanScrollPanel  = new Dimension(125, 160);
    	Dimension dimTable            = new Dimension(100, 160);
    	
    	Dimension dimBeanPanel1a      = new Dimension(135, 160);
    	Dimension dimBeanButtons      = new Dimension(135, 25);
    	
    	Dimension dimPanelLine        = new Dimension(135, 25);
    	Dimension dimLbl              = new Dimension(75, 20);
    	Dimension dimTxtf             = new Dimension(60, 20);
    	
    	JPanel beanPanel = new JPanel();
    	beanPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
    	beanPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgBeanGenerator_msg2")));
  		this.setDimensionComponent(beanPanel, dimBeanPanel1);
  		
  		//----------------------------------------------------------------------

  		String[] columnName = { "L", bundle.getString("dlgBeanGenerator_msg5") };
  		Object[][] cells = new Object[0][2];
  		
  		beanTabModel = new DTableModel(0, 2);
  		beanTabModel.setDataVector(cells, columnName);
  		
  	    tableBeam = new JTable(beanTabModel);
  		tableBeam.setVisible(true);
  		tableBeam.setRowHeight(25);
  		tableBeam.setRowSelectionAllowed(true);
  		tableBeam.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
  		tableBeam.getColumnModel().getColumn(0).setPreferredWidth(30);
        tableBeam.getColumnModel().getColumn(1).setPreferredWidth(70);
  		this.setDimensionComponent(tableBeam, dimTable);
  		
  		JTextField txtf_bay = new JTextField("");
        TableColumnModel columnModel = tableBeam.getColumnModel();
        columnModel.getColumn(1).setCellEditor(new DefaultCellEditor(txtf_bay));

  		JScrollPane scrollPanel = new JScrollPane(tableBeam);
  		
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimBeanScrollPanel);

  		//----------------------------------------------------------------------
  		
    	JPanel beanPanel1a = new JPanel();
    	beanPanel1a.setLayout(new BoxLayout(beanPanel1a, BoxLayout.Y_AXIS));
  		this.setDimensionComponent(beanPanel1a, dimBeanPanel1a);
  		
    	btn_Add = new JButton(bundle.getString("dlgBeanGenerator_msg3"));
        this.setDimensionComponent(btn_Add, dimBeanButtons);
        btn_Add.addActionListener(this);
        
    	btn_Remove = new JButton(bundle.getString("dlgBeanGenerator_msg4"));
        this.setDimensionComponent(btn_Remove, dimBeanButtons);
        btn_Remove.addActionListener(this);
        
        //----------------------------------------------------------------------
        
        JLabel lbl_x = new JLabel(" X_ini = ");
		this.setDimensionComponent(lbl_x, dimLbl);
			
	    txtf_x = new JTextField("3.0");
		this.setDimensionComponent(txtf_x, dimTxtf);
		
        JLabel lbl_y = new JLabel(" Y_ini = ");
		this.setDimensionComponent(lbl_y, dimLbl);
			
	    txtf_y = new JTextField("5.0");
		this.setDimensionComponent(txtf_y, dimTxtf);
		
        JLabel lbl_z = new JLabel(" Z_ini = ");
		this.setDimensionComponent(lbl_z, dimLbl);
			
	    txtf_z = new JTextField("0.0");
		this.setDimensionComponent(txtf_z, dimTxtf);
		
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setVgap(0);
        flow1.setHgap(0);
        
        JPanel panelL1 = new JPanel();
	    this.setDimensionComponent(panelL1, dimPanelLine);
        panelL1.setLayout(flow1);
        panelL1.add(lbl_x);
        panelL1.add(txtf_x);
        
        JPanel panelL2 = new JPanel();
	    this.setDimensionComponent(panelL2, dimPanelLine);
        panelL2.setLayout(flow1);
        panelL2.add(lbl_y);
        panelL2.add(txtf_y);
        
        JPanel panelL3 = new JPanel();
	    this.setDimensionComponent(panelL3, dimPanelLine);
        panelL3.setLayout(flow1);
        panelL3.add(lbl_z);
        panelL3.add(txtf_z);
        
        JPanel panelL4 = new JPanel();
	    this.setDimensionComponent(panelL4, dimPanelLine);
        panelL4.setLayout(flow1);
        panelL4.add(btn_Add);
        
        JPanel panelL5 = new JPanel();
	    this.setDimensionComponent(panelL5, dimPanelLine);
        panelL5.setLayout(flow1);
        panelL5.add(btn_Remove);
		
		//----------------------------------------------------------------------
           
        beanPanel1a.add(panelL4);
        beanPanel1a.add(this.includeSpace());
        beanPanel1a.add(panelL5);
        beanPanel1a.add(this.includeSpace());
        beanPanel1a.add(this.includeSpace());
        beanPanel1a.add(panelL1);
        beanPanel1a.add(panelL2);
        beanPanel1a.add(panelL3);

  		//----------------------------------------------------------------------
  		
        beanPanel.add(scrollPanel);
        beanPanel.add(beanPanel1a);
    	
  		return beanPanel;
    }   	    
    
//  ****************************************************************************    
    
    private JPanel getButtonsPanel()
    {
    	Dimension dimButtons  = new Dimension(85, 25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
	    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15 , 3));
    	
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
  	
  	/** Sets the dimensions for the components. */
  	private void setDimensionComponent(Component comp, Dimension dim)
  	{
  		comp.setSize(dim);
  		comp.setPreferredSize(dim);
  		comp.setMinimumSize(dim);
  		comp.setMaximumSize(dim);
  	}    
    
//  ****************************************************************************
    
    /** Returns the option_button. */
    public int getOptionButton()
    {
    	return this.option_Button;
    }
    
//  ****************************************************************************

    /** The actionPerformed method. */
    public void actionPerformed(ActionEvent e) {
        
        if(e.getSource() == btn_Ok)
        { 
            TableColumnModel columnModel = tableBeam.getColumnModel();
            columnModel.getColumn(1).getCellEditor().stopCellEditing();
            
        	comprVaos = new ArrayList<Double>();
        	
        	int nVaos = this.tableBeam.getRowCount();
    		try 
    		{
	        	for(int i=0; i<nVaos; i++)
	        	{
	        		double compr = Double.parseDouble((String)tableBeam.getModel().getValueAt(i, 1));
	        		comprVaos.add(compr);
	        	}
	        	Xini = Double.valueOf(txtf_x.getText());
	        	Yini = Double.valueOf(txtf_y.getText());
	        	Zini = Double.valueOf(txtf_z.getText());
	        	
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
        else if (e.getSource() == btn_Add)    { this.addBay(); }
        else if (e.getSource() == btn_Remove) { this.removeBay(); }
        else
        {
        	this.setVisible(false);
        	this.option_Button = CANCEL_OPTION;
        	this.dispose();
        }  
    }
    

    
//  ****************************************************************************    
    
    
    /** Adds a new line at load cases table */
    private void addBay()
    {
    	Object[] newLine = new Object[2];
    	newLine[0] = tableBeam.getRowCount() + 1;
    	newLine[1] = "0.0";
    	this.beanTabModel.addRow(newLine);
    }
    
//  **************************************************************************** 
    
    /** Removes the selected line at load cases table */
    private void removeBay()
    {
        TableColumnModel columnModel = tableBeam.getColumnModel();
        columnModel.getColumn(1).getCellEditor().stopCellEditing();
    	
        int sel = tableBeam.getSelectedRow();
    	
    	if (sel >=0)
    	{
	        beanTabModel.removeRow(sel);
	        
	        for (int i=0; i<tableBeam.getRowCount(); i++)
	        { 
	        	beanTabModel.setValueAt(i+1, i, 0); 
	        }
    	}
    }   
 
//	****************************************************************************    
   
    /**
	 * @return the comprVaos
	 */
	public ArrayList<Double> getComprVaos() {
		return comprVaos;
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
    	new BeamGeneratorDialog(null);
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
} //end       
        
      
         
    