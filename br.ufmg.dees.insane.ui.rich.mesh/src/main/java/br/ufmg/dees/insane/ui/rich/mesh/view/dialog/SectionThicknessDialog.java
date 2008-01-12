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
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshThicknessSection;

/** This class represents a dialog to set a thickness section to a MesModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 31/10/2007
 */
public class SectionThicknessDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int option_Button = CANCEL_OPTION;
    
    private JButton btn_Ok, btn_Cancel;
    private JLabel lbl_t;
    private JTextField txtf_t;
    private JTextField txtf_Name;
    
    private int w;
    private Container container;
	private NumberFormat nf;
    private ResourceBundle bundle;
	private MeshPrepModel meshModel;
	private ArrayList<String> listNames;
    private JPanel materialPanel;
    private MeshThicknessSection currentSection, newSection;
    private JComboBox cmb_Material;

//	****************************************************************************  	
    
    public SectionThicknessDialog(InsaneInterface frame, MeshPrepModel meshModel, MeshSection currentSection)
	{
    	this.currentSection = (MeshThicknessSection)currentSection;
    	this.meshModel = meshModel;
    	this.listNames = meshModel.getSectionsLabels();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    	this.w = 300;
    	init();
    	this.setTitle(bundle.getString("dlgCrossSec_msg13"));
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
    	
 		lbl_t = new JLabel(bundle.getString("dlgSecThickness_msg1"));
		this.setDimensionComponent(lbl_t, dimLbl);
		
	    txtf_t = new JTextField("");
		this.setDimensionComponent(txtf_t, dimTxtf);
	    
		
		//----------------------------------------------------------------------
		
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setVgap(5);
        flow1.setHgap(0);
        
        JPanel panelL1 = new JPanel();
	    this.setDimensionComponent(panelL1, dimPanelLine);
        panelL1.setLayout(flow1);
        panelL1.add(lbl_t);
        panelL1.add(txtf_t);
        
        JPanel panelL2 = new JPanel();
	    this.setDimensionComponent(panelL2, new Dimension(280, 65));
        panelL2.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 10));
        panelL2.add(this.initMaterialPanel());  
    	
        sectionPanel.add(panelL1);
        sectionPanel.add(panelL2);
        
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
    			newSection.setLabel(txtf_Name.getText());
    			newSection.setThickness(Double.valueOf(this.txtf_t.getText()));
    			
    			MeshMaterial mat = meshModel.getMaterialsList().get(this.cmb_Material.getSelectedIndex());
    			newSection.setMaterial(mat);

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
			if (this.currentSection == null) {
				meshModel.getSectionsList().remove(newSection);
			}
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
  		
    	if (this.currentSection == null)
		{ 
    		newSection = new MeshThicknessSection();
			newSection.setType(bundle.getString("dlgCrossSec_msg13")); // Thickness
			newSection.setMaterial(meshModel.getMaterialsList().get(0));
			meshModel.getSectionsList().add(newSection);
        	txtf_Name.setText(bundle.getString("dlgCrossSec_msg5") + (listNames.size() + 1));
        	txtf_t.setText(nf.format(0.0));
		}
    	else
		{ 
    		newSection = currentSection; 
        	txtf_Name.setText(currentSection.getLabel());
        	txtf_t.setText(nf.format(currentSection.getThickness()));
        	cmb_Material.setSelectedItem(currentSection.getMaterial().getLabel());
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
    	new SectionThicknessDialog(null, null, null);
    }    
    	
//  ****************************************************************************
}
