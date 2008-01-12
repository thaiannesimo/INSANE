package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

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
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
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
import br.ufmg.dees.insane.model.prep.mesh.section.MeshISection;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;

/** This class represents a dialog to set a generic section to MeshModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 31/10/2007
 */
public class SectionShapeIDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int option_Button = CANCEL_OPTION;
    
    private JButton btn_Ok, btn_Cancel, btn_Apply;
    
    private JLabel lbl_Area;
    private JLabel lbl_Ix;
    private JLabel lbl_Iy;
    private JLabel lbl_Iz;
    private JLabel lbl_h;
    private JLabel lbl_bf;
    private JLabel lbl_tf;
    private JLabel lbl_tw;
    private JLabel lbl_FormFactorY;
    private JLabel lbl_FormFactorZ;

    private JTextField txtf_Area;
    private JTextField txtf_Ix;
    private JTextField txtf_Iy;
    private JTextField txtf_Iz;
    private JTextField txtf_h;
    private JTextField txtf_bf;
    private JTextField txtf_tf;
    private JTextField txtf_tw;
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
    private MeshISection currentSection, newSection;
    private JComboBox cmb_Material;

//	****************************************************************************  	
    
    public SectionShapeIDialog(InsaneInterface frame, MeshPrepModel meshModel, MeshSection currentDegen)
	{
    	this.currentSection = (MeshISection)currentDegen;
    	this.meshModel = meshModel;
    	this.listNames = meshModel.getSectionsLabels();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    	this.w = 520;
    	init();
    	this.setTitle(bundle.getString("dlgCrossSec_msg25"));
    	this.setDimensionComponent(this, new Dimension(w,380)); 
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
	    this.setDimensionComponent(mainPanel, new Dimension(w,310));
	    mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.X_AXIS));
	    
	    mainPanel.add(getColumn1Panel());
	    mainPanel.add(getColumn2Panel());
	    this.updateFields();

    	return mainPanel;
    }
    
//  ****************************************************************************  
    
    /** Return the column1 panel. */
    private JPanel getColumn1Panel()
    {
    	int wc1 = 185;
    	Dimension dimC1Panel    = new Dimension(wc1, 310);
    	Dimension dimImgPanel   = new Dimension(wc1-20, 180);
    	Dimension dimLbl        = new Dimension(100, 20);
    	Dimension dimTxtf       = new Dimension(65, 20);
    	Dimension dimPanelLine  = new Dimension(wc1-20, 25);
    	
        JPanel column1Panel = new JPanel();
	    column1Panel.setLayout(new BoxLayout(column1Panel, BoxLayout.Y_AXIS));
	    column1Panel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg23")));
	    this.setDimensionComponent(column1Panel, dimC1Panel);
	    
        JPanel imagePanel = new JPanel();
	    this.setDimensionComponent(imagePanel, dimImgPanel);
        imagePanel.setLayout(new GridLayout(1,1,2,2));
        imagePanel.setBackground(Color.BLACK);
	    imagePanel.add(new JLabel(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SectionI.gif"))));
	    
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setVgap(5);
        flow1.setHgap(0);
        
		lbl_bf = new JLabel("bf =");
		this.setDimensionComponent(lbl_bf, dimLbl);
			
	    txtf_bf = new JTextField("");
		this.setDimensionComponent(txtf_bf, dimTxtf);
		
		lbl_h = new JLabel("d =");
		this.setDimensionComponent(lbl_h, dimLbl);
			
	    txtf_h = new JTextField("");
		this.setDimensionComponent(txtf_h, dimTxtf);
		
		lbl_tf = new JLabel("tf =");
		this.setDimensionComponent(lbl_tf, dimLbl);
			
	    txtf_tf = new JTextField("");
		this.setDimensionComponent(txtf_tf, dimTxtf);
		
		lbl_tw = new JLabel("tw =");
		this.setDimensionComponent(lbl_tw, dimLbl);
			
	    txtf_tw = new JTextField("");
		this.setDimensionComponent(txtf_tw, dimTxtf);
	    
        JPanel panelL1 = new JPanel();
	    this.setDimensionComponent(panelL1, dimPanelLine);
        panelL1.setLayout(flow1);
        panelL1.add(lbl_bf);
        panelL1.add(txtf_bf);
        
        JPanel panelL2 = new JPanel();
	    this.setDimensionComponent(panelL2, dimPanelLine);
        panelL2.setLayout(flow1);
        panelL2.add(lbl_tf);
        panelL2.add(txtf_tf);
        
        JPanel panelL3 = new JPanel();
	    this.setDimensionComponent(panelL3, dimPanelLine);
        panelL3.setLayout(flow1);
        panelL3.add(lbl_h);
        panelL3.add(txtf_h);
        
        JPanel panelL4 = new JPanel();
	    this.setDimensionComponent(panelL4, dimPanelLine);
        panelL4.setLayout(flow1);
        panelL4.add(lbl_tw);
        panelL4.add(txtf_tw);
		
        
	    column1Panel.add(imagePanel);
	    column1Panel.add(panelL1);
	    column1Panel.add(panelL2);
	    column1Panel.add(panelL3);
	    column1Panel.add(panelL4);

    	return column1Panel;
    }  
    
//  ****************************************************************************  
    
    /** Return the column2 panel. */
    private JPanel getColumn2Panel()
    {
        JPanel column2Panel = new JPanel();
	    this.setDimensionComponent(column2Panel, new Dimension(325,310));
	    column2Panel.setLayout(new BoxLayout(column2Panel, BoxLayout.Y_AXIS));
	    
	    column2Panel.add(getNamePanel());
	    column2Panel.add(getSectionPanel());

    	return column2Panel;
    }      
        
//  ****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public JPanel getNamePanel()
    {   
        Dimension dimPanel 		= new Dimension(325,55);
        Dimension dimTxtf 	    = new Dimension(305,25);
        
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
    	Dimension dimPanel      = new Dimension(w, 255);
    	Dimension dimPanelLine  = new Dimension(w-20, 25);
    	Dimension dimLbl        = new Dimension(200, 20);
    	Dimension dimTxtf       = new Dimension(105, 20);
    	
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
		
		lbl_FormFactorY = new JLabel(bundle.getString("dlgSecGeneric_msg6"));
		this.setDimensionComponent(lbl_FormFactorY, dimLbl);
		
		lbl_FormFactorZ = new JLabel(bundle.getString("dlgSecGeneric_msg7"));
		this.setDimensionComponent(lbl_FormFactorZ, dimLbl);
			
	    txtf_Area = new JTextField("");
	    txtf_Area.setEditable(false);
	    txtf_Area.setCaretPosition(0);
		this.setDimensionComponent(txtf_Area, dimTxtf);
	    
	    txtf_Ix = new JTextField("");
	    txtf_Ix.setEditable(false);
	    txtf_Ix.setCaretPosition(0);
		this.setDimensionComponent(txtf_Ix, dimTxtf);
	    
	    txtf_Iy = new JTextField("");
	    txtf_Iy.setEditable(false);
		this.setDimensionComponent(txtf_Iy, dimTxtf);
	    
	    txtf_Iz = new JTextField("");
	    txtf_Iz.setEditable(false);
		this.setDimensionComponent(txtf_Iz, dimTxtf);
	    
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
	    this.setDimensionComponent(panelL8, new Dimension(305, 75));
        panelL8.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 15));
        panelL8.add(this.initMaterialPanel());  
    	
        sectionPanel.add(panelL1);
        sectionPanel.add(panelL2);
        sectionPanel.add(panelL3);
        sectionPanel.add(panelL4);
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
        
        btn_Apply = new JButton(bundle.getString("btnApply"));
        this.setDimensionComponent(btn_Apply, dimButtons);
        btn_Apply.addActionListener(this);
    	
	    panelButtons.add(btn_Apply);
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
  		this.setDimensionComponent(materialPanel, new Dimension(300,55));
  		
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
  		
		cmb_Material.setPreferredSize(new Dimension(280,25));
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
    			newSection.setBf(Double.valueOf(this.txtf_bf.getText()));
    			newSection.setD(Double.valueOf(this.txtf_h.getText()));
    			newSection.setTf(Double.valueOf(this.txtf_tf.getText()));
    			newSection.setTw(Double.valueOf(this.txtf_tw.getText()));
    			newSection.setArea(newSection.getArea());
    			newSection.setIx(newSection.getIx());
    			newSection.setIy(newSection.getIy());
    			newSection.setIz(newSection.getIz());
    			newSection.setFormFactorY(Double.valueOf(this.txtf_FormFactorY.getText()));
    			newSection.setFormFactorZ(Double.valueOf(this.txtf_FormFactorZ.getText()));
    			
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
    	else if (e.getSource() == btn_Apply)
    	{
			newSection.setBf(Double.valueOf(this.txtf_bf.getText()));
			newSection.setD(Double.valueOf(this.txtf_h.getText()));
			newSection.setTf(Double.valueOf(this.txtf_tf.getText()));
			newSection.setTw(Double.valueOf(this.txtf_tw.getText()));
			
        	txtf_Area.setText(nf.format(newSection.getArea()));
        	txtf_Ix.setText(nf.format(newSection.getIx()));
        	txtf_Iy.setText(nf.format(newSection.getIy()));
        	txtf_Iz.setText(nf.format(newSection.getIz()));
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
    		newSection = new MeshISection();
			newSection.setType(bundle.getString("dlgCrossSec_msg25")); // Perfil I
			newSection.setMaterial(meshModel.getMaterialsList().get(0));
			meshModel.getSectionsList().add(newSection);
        	txtf_Name.setText(bundle.getString("dlgCrossSec_msg5") + (listNames.size() + 1));
        	txtf_bf.setText(nf.format(10.0));
        	txtf_h.setText(nf.format(15.0));
        	txtf_tf.setText(nf.format(1.0));
        	txtf_tw.setText(nf.format(1.0));
        	txtf_Area.setText(nf.format(1.0));
        	txtf_Ix.setText(nf.format(1.0));
        	txtf_Iy.setText(nf.format(1.0));
        	txtf_Iz.setText(nf.format(1.0));
        	txtf_FormFactorY.setText(nf.format(0.0));
        	txtf_FormFactorZ.setText(nf.format(0.0));
		}
    	else
		{ 
    		newSection = currentSection; 
        	txtf_Name.setText(currentSection.getLabel());
        	txtf_bf.setText(nf.format(currentSection.getBf()));
        	txtf_h.setText(nf.format(currentSection.getD()));
        	txtf_tf.setText(nf.format(currentSection.getTf()));
        	txtf_tw.setText(nf.format(currentSection.getTw()));
        	txtf_Area.setText(nf.format(currentSection.getArea()));
        	txtf_Ix.setText(nf.format(currentSection.getIx()));
        	txtf_Iy.setText(nf.format(currentSection.getIy()));
        	txtf_Iz.setText(nf.format(currentSection.getIz()));
        	txtf_FormFactorY.setText(nf.format(currentSection.getFormFactorY()));
        	txtf_FormFactorZ.setText(nf.format(currentSection.getFormFactorZ()));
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
        	
//  ****************************************************************************
}
