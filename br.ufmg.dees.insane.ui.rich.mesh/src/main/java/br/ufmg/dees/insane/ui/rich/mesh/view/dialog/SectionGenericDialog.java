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
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;

/** This class represents a dialog to set a cross section in a FEM Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 27/09/2007
 */
public class SectionGenericDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int option_Button = CANCEL_OPTION;
    
    private JButton btn_Ok, btn_Cancel;
    
    private JLabel lbl_Area;
    private JLabel lbl_Ix;
    private JLabel lbl_Iy;
    private JLabel lbl_Iz;
    private JLabel lbl_H;
    private JLabel lbl_FormFactorY;
    private JLabel lbl_FormFactorZ;

    private JTextField txtf_Area;
    private JTextField txtf_Ix;
    private JTextField txtf_Iy;
    private JTextField txtf_Iz;
    private JTextField txtf_H;
    private JTextField txtf_FormFactorY;
    private JTextField txtf_FormFactorZ;
    private JTextField txtf_Name;
    
    private int w;
    private Container container;
	private NumberFormat nf;
    private ResourceBundle bundle;
	private MeshPrepModel meshModel;
	private ArrayList<String> listNames;
    private JPanel materialPanel;
    private Degeneration currentDegen;
    private PrescribedDegeneration pdg;
    private JComboBox cmb_Material;

//	****************************************************************************  	
    
    public SectionGenericDialog(InsaneInterface frame, MeshPrepModel meshModel, Degeneration currentDegen)
	{
    	this.currentDegen = currentDegen;
    	this.meshModel = meshModel;
    	this.listNames = meshModel.getDegenerationLabels();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    	this.w = 300;
    	init();
    	this.setTitle(bundle.getString("dlgCrossSec_msg10"));
    	this.setDimensionComponent(this, new Dimension(w,395)); 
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
	    this.setDimensionComponent(mainPanel, new Dimension(w,325));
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
    	Dimension dimPanel      = new Dimension(w, 270);
    	Dimension dimPanelLine  = new Dimension(w-20, 25);
    	Dimension dimLbl        = new Dimension(220, 20);
    	Dimension dimTxtf       = new Dimension(60, 20);
    	
    	JPanel sectionPanel = new JPanel();
    	sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.Y_AXIS));
    	sectionPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg2")));
  		this.setDimensionComponent(sectionPanel, dimPanel);
    	
 		lbl_Area = new JLabel(bundle.getString("dlgSecGeneric_msg1"));
		this.setDimensionComponent(lbl_Area, dimLbl);
		
		lbl_Ix = new JLabel(bundle.getString("dlgSecGeneric_msg2"));
		this.setDimensionComponent(lbl_Ix, dimLbl);
		
		lbl_Iy = new JLabel(bundle.getString("dlgSecGeneric_msg3"));
		this.setDimensionComponent(lbl_Iy, dimLbl);
		
		lbl_Iz = new JLabel(bundle.getString("dlgSecGeneric_msg4"));
		this.setDimensionComponent(lbl_Iz, dimLbl);
		
		lbl_H = new JLabel(bundle.getString("dlgSecGeneric_msg5"));
		this.setDimensionComponent(lbl_H, dimLbl);
		
		lbl_FormFactorY = new JLabel(bundle.getString("dlgSecGeneric_msg6"));
		this.setDimensionComponent(lbl_FormFactorY, dimLbl);
		
		lbl_FormFactorZ = new JLabel(bundle.getString("dlgSecGeneric_msg7"));
		this.setDimensionComponent(lbl_FormFactorZ, dimLbl);
			
	    txtf_Area = new JTextField("");
		this.setDimensionComponent(txtf_Area, dimTxtf);
	    
	    txtf_Ix = new JTextField("");
		this.setDimensionComponent(txtf_Ix, dimTxtf);
	    
	    txtf_Iy = new JTextField("");
		this.setDimensionComponent(txtf_Iy, dimTxtf);
	    
	    txtf_Iz = new JTextField("");
		this.setDimensionComponent(txtf_Iz, dimTxtf);
	    
	    txtf_H = new JTextField("");
		this.setDimensionComponent(txtf_H, dimTxtf);
	    
	    txtf_FormFactorY = new JTextField("");
		this.setDimensionComponent(txtf_FormFactorY, dimTxtf);
	    
	    txtf_FormFactorZ = new JTextField("");
		this.setDimensionComponent(txtf_FormFactorZ, dimTxtf);
				
		//----------------------------------------------------------------------
		
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setVgap(5);
        flow1.setHgap(0);
        
        JPanel panelL1 = new JPanel();
	    this.setDimensionComponent(panelL1, dimPanelLine);
        panelL1.setLayout(flow1);
        panelL1.add(lbl_Area);
        panelL1.add(txtf_Area);
        
        JPanel panelL2 = new JPanel();
	    this.setDimensionComponent(panelL2, dimPanelLine);
        panelL2.setLayout(flow1);
        panelL2.add(lbl_Ix);
        panelL2.add(txtf_Ix);
        
        JPanel panelL3 = new JPanel();
	    this.setDimensionComponent(panelL3, dimPanelLine);
        panelL3.setLayout(flow1);
        panelL3.add(lbl_Iy);
        panelL3.add(txtf_Iy);
        
        JPanel panelL4 = new JPanel();
	    this.setDimensionComponent(panelL4, dimPanelLine);
        panelL4.setLayout(flow1);
        panelL4.add(lbl_Iz);
        panelL4.add(txtf_Iz);
        
        JPanel panelL5 = new JPanel();
	    this.setDimensionComponent(panelL5, dimPanelLine);
        panelL5.setLayout(flow1);
        panelL5.add(lbl_H);
        panelL5.add(txtf_H);
        
        JPanel panelL6 = new JPanel();
	    this.setDimensionComponent(panelL6, dimPanelLine);
        panelL6.setLayout(flow1);
        panelL6.add(lbl_FormFactorY);
        panelL6.add(txtf_FormFactorY);
        
        JPanel panelL7 = new JPanel();
	    this.setDimensionComponent(panelL7, dimPanelLine);
        panelL7.setLayout(flow1);
        panelL7.add(lbl_FormFactorZ);
        panelL7.add(txtf_FormFactorZ);
        
        JPanel panelL8 = new JPanel();
	    this.setDimensionComponent(panelL8, new Dimension(280, 65));
        panelL8.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 10));
        panelL8.add(this.initMaterialPanel());  
    	
        sectionPanel.add(panelL1);
        sectionPanel.add(panelL2);
        sectionPanel.add(panelL3);
        sectionPanel.add(panelL4);
        sectionPanel.add(panelL5);
        sectionPanel.add(panelL6);
        sectionPanel.add(panelL7);
        sectionPanel.add(panelL8);
        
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
    
    private JPanel initMaterialPanel()
    {
    	materialPanel = new JPanel();
    	materialPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMaterial_msg0")));
    	materialPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0 , 0));
  		this.setDimensionComponent(materialPanel, new Dimension(275,55));
  		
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
  		materialPanel.add(cmb_Material);
  		
  		return materialPanel;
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
    		try 
    		{	
    			pdg.setLabel(txtf_Name.getText());
    			pdg.setOriginalLabel(bundle.getString("dlgCrossSec_msg16")); // Generic
    			pdg.setArea(Double.valueOf(this.txtf_Area.getText()));
    			pdg.setIx(Double.valueOf(this.txtf_Ix.getText()));
    			pdg.setIy(Double.valueOf(this.txtf_Iy.getText()));
    			pdg.setIz(Double.valueOf(this.txtf_Iz.getText()));
    			pdg.setHeight(Double.valueOf(this.txtf_H.getText()));
    			pdg.setFormFactorY(Double.valueOf(this.txtf_FormFactorY.getText()));
    			pdg.setFormFactorZ(Double.valueOf(this.txtf_FormFactorZ.getText()));
    			
    			Material mat = meshModel.getMaterialsList().get(this.cmb_Material.getSelectedIndex());
    			pdg.setMaterial(mat);

    			if (this.currentDegen == null) 
    			{ meshModel.getDegenerationsList().add(pdg); }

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
    	else
    	{ 
    		this.setVisible(false); 
        	this.option_Button = CANCEL_OPTION;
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
    		pdg = new PrescribedDegeneration();
        	txtf_Name.setText(bundle.getString("dlgCrossSec_msg5") + (listNames.size() + 1));
        	txtf_Area.setText(nf.format(0.0));
        	txtf_Ix.setText(nf.format(0.0));
        	txtf_Iy.setText(nf.format(0.0));
        	txtf_Iz.setText(nf.format(0.0));
        	txtf_H.setText(nf.format(0.0));
        	txtf_FormFactorY.setText(nf.format(0.0));
        	txtf_FormFactorZ.setText(nf.format(0.0));
		}
    	else
		{ 
    		pdg = (PrescribedDegeneration)currentDegen; 
        	txtf_Name.setText(pdg.getLabel());
        	txtf_Area.setText(nf.format(pdg.getArea()));
        	txtf_Ix.setText(nf.format(pdg.getIx()));
        	txtf_Iy.setText(nf.format(pdg.getIy()));
        	txtf_Iz.setText(nf.format(pdg.getIz()));
        	txtf_H.setText(nf.format(pdg.getHeight()));
        	txtf_FormFactorY.setText(nf.format(pdg.getFormFactorY()));
        	txtf_FormFactorZ.setText(nf.format(pdg.getFormFactorZ()));
        	cmb_Material.setSelectedItem(pdg.getMaterial().getLabel());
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
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	new SectionGenericDialog(null, null, null);
    }    
    	
//  ****************************************************************************
}
