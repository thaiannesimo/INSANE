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
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/** This class represents a dialog to set a cross section in a FEM Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 27/09/2007
 */
public class ModelCrossSectionDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private JButton Btn_Close;
    private JButton btn_New, btn_Remove, btn_Modify, btn_Apply;
    
    private JLabel lbl_Area;
    private JLabel lbl_Ix;
    private JLabel lbl_Iy;
    private JLabel lbl_Iz;
    private JLabel lbl_H;
    private JLabel lbl_Th;
    private JLabel lbl_FormFactorY;
    private JLabel lbl_FormFactorZ;

    private JTextField txtf_Area;
    private JTextField txtf_Ix;
    private JTextField txtf_Iy;
    private JTextField txtf_Iz;
    private JTextField txtf_H;
    private JTextField txtf_Th;
    private JTextField txtf_FormFactorY;
    private JTextField txtf_FormFactorZ;
    
    private JPanel propertiesPanel;
    
    private JList listPanel;
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private int w;
    private Container container;
	private NumberFormat nf;
    private ResourceBundle bundle;
	private FemModel femModel;
	private int newSecIndex;

	
//	****************************************************************************  	
    
    public ModelCrossSectionDialog(InternalInterfaceMesh parent)
	{
    	this.intFrame = parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.femModel = intFrame.getController().getMeshModel().getFemModel();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.w = 480;
    	init();
    	this.setTitle(bundle.getString("dlgCrossSec_msg0"));
    	this.setDimensionComponent(this, new Dimension(w,405)); 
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
        container.add(BorderLayout.NORTH,  getSectionPanel());
        container.add(BorderLayout.SOUTH,  getButtonsPanel());
	} 

//  ****************************************************************************  
    
    /** Return the tab Restraints. */
    private JPanel getSectionPanel()
    {
        JPanel sectionPanel = new JPanel();
	    this.setDimensionComponent(sectionPanel, new Dimension(w,270));
	    sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.X_AXIS));
        sectionPanel.add(getSectionsListPanel());
        sectionPanel.add(getPropertiesPanel());

    	return sectionPanel;
    }    
    
//  ****************************************************************************
    
    private JPanel getSectionsListPanel()
    {
    	Dimension dimSectionsPanel   = new Dimension(180, 270);
    	Dimension dimScrollPanel     = new Dimension(170, 240);
    			
    	JPanel sectionsPanel = new JPanel();
    	sectionsPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg1")));
  		this.setDimensionComponent(sectionsPanel, dimSectionsPanel);
    	
    	listPanel = new JList(updatesSectionNames());
    	listPanel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    	listPanel.setSelectedIndex(0);
    	listPanel.setVisibleRowCount(10);
    	listPanel.setFixedCellHeight(20);
    	listPanel.setAutoscrolls(true);
    	listPanel.addListSelectionListener(
                new ListSelectionListener() {
             	   public void valueChanged(ListSelectionEvent e) {

 						if(listPanel.getSelectedValues().length!=0)
 					    {
 							enablePropertiesFields(false);
 						    
 							btn_Apply.setEnabled(false);
 						    btn_New.setEnabled(true);
 						    btn_Remove.setEnabled(true);
 						    btn_Modify.setEnabled(true);
 							
 							int i = listPanel.getSelectedIndex();
 							
 							ArrayList<Degeneration> dgList = femModel.getDegenerationsList();
 							PrescribedDegeneration pdg = (PrescribedDegeneration)dgList.get(i);
 							
 							txtf_Area.setText(nf.format(pdg.getArea()));
 						    txtf_Ix.setText(nf.format(pdg.getIx()));
 						    txtf_Iy.setText(nf.format(pdg.getIy()));
 						    txtf_Iz.setText(nf.format(pdg.getIz()));
 						    txtf_H.setText(nf.format(pdg.getHeight()));
 						    txtf_Th.setText(nf.format(pdg.getThickness()));
 						    txtf_FormFactorY.setText(nf.format(pdg.getFormFactorY()));
 						    txtf_FormFactorZ.setText(nf.format(pdg.getFormFactorZ()));
 						}
 					}
 				});
  		
  		JScrollPane scrollPanel = new JScrollPane(listPanel);
  		this.setDimensionComponent(scrollPanel, dimScrollPanel);
  		
  		sectionsPanel.add(scrollPanel);
    	
  		return sectionsPanel;
    }
    
//  ****************************************************************************  
    
    /** Updates the names CrossSections. */
    private String[] updatesSectionNames()
    {    	    	
    	ArrayList<Degeneration> degenerationList = femModel.getDegenerationsList();
           
    	int nSec = degenerationList.size();
    	String[] sectionsName = new String[nSec];

    	for(int i=0; i<nSec; i++)
    	{ 
    		sectionsName[i] = degenerationList.get(i).getLabel();
    	}
           
         return sectionsName;
   }     
    
//  ****************************************************************************
    
    private JPanel getPropertiesPanel()
    {
    	Dimension dimPanelC2  = new Dimension(290, 270);
    	Dimension dimLbl  = new Dimension(205, 20);
    	Dimension dimTxtf  = new Dimension(60, 20);
    	Dimension dimPanelLine  = new Dimension(290, 30);
    	
    	propertiesPanel = new JPanel();
    	propertiesPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg2")));
    	propertiesPanel.setLayout(new BoxLayout(propertiesPanel, BoxLayout.Y_AXIS));
  		this.setDimensionComponent(propertiesPanel, dimPanelC2);
  		
  		//----------------------------------------------------------------------
		
  		lbl_Area = new JLabel("Area da seção");
		this.setDimensionComponent(lbl_Area, dimLbl);
		
		lbl_Ix = new JLabel("Mom. de Inércia à torsão ( Ix )");
		this.setDimensionComponent(lbl_Ix, dimLbl);
		
		lbl_Iy = new JLabel("Mom. de Inércia à flexão y ( Iy )");
		this.setDimensionComponent(lbl_Iy, dimLbl);
		
		lbl_Iz = new JLabel("Mom. de Inércia à flexão z ( Iz )");
		this.setDimensionComponent(lbl_Iz, dimLbl);
		
		lbl_H = new JLabel("Altura da seção");
		this.setDimensionComponent(lbl_H, dimLbl);
		
		lbl_Th = new JLabel("Espessura");
		this.setDimensionComponent(lbl_Th, dimLbl);
		
		lbl_FormFactorY = new JLabel("Fator de forma Y");
		this.setDimensionComponent(lbl_FormFactorY, dimLbl);
		
		lbl_FormFactorZ = new JLabel("Fator de forma Z");
		this.setDimensionComponent(lbl_FormFactorZ, dimLbl);
		
  	    //----------------------------------------------------------------------
		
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
	    
	    txtf_Th = new JTextField("");
		this.setDimensionComponent(txtf_Th, dimTxtf);
	    
	    txtf_FormFactorY = new JTextField("");
		this.setDimensionComponent(txtf_FormFactorY, dimTxtf);
	    
	    txtf_FormFactorZ = new JTextField("");
		this.setDimensionComponent(txtf_FormFactorZ, dimTxtf);
		
		ArrayList<Degeneration> dgList = femModel.getDegenerationsList();

		if (!dgList.isEmpty())
		{
			PrescribedDegeneration pdg = (PrescribedDegeneration)dgList.get(0);
			txtf_Area.setText(nf.format(pdg.getArea()));
			txtf_Ix.setText(nf.format(pdg.getIx()));
			txtf_Iy.setText(nf.format(pdg.getIy()));
			txtf_Iz.setText(nf.format(pdg.getIz()));
			txtf_H.setText(nf.format(pdg.getHeight()));
			txtf_Th.setText(nf.format(pdg.getThickness()));
			txtf_FormFactorY.setText(nf.format(pdg.getFormFactorY()));
			txtf_FormFactorZ.setText(nf.format(pdg.getFormFactorZ()));
		}
				
		//----------------------------------------------------------------------
		
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setVgap(10);
        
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
        panelL6.add(lbl_Th);
        panelL6.add(txtf_Th);
        
        JPanel panelL7 = new JPanel();
	    this.setDimensionComponent(panelL7, dimPanelLine);
        panelL7.setLayout(flow1);
        panelL7.add(lbl_FormFactorY);
        panelL7.add(txtf_FormFactorY);
        
        
        JPanel panelL8 = new JPanel();
	    this.setDimensionComponent(panelL8, dimPanelLine);
        panelL8.setLayout(flow1);
        panelL8.add(lbl_FormFactorZ);
        panelL8.add(txtf_FormFactorZ);
    	
        propertiesPanel.add(panelL1);
        propertiesPanel.add(panelL2);
        propertiesPanel.add(panelL3);
        propertiesPanel.add(panelL4);
        propertiesPanel.add(panelL5);
        propertiesPanel.add(panelL6);
        propertiesPanel.add(panelL7);
        propertiesPanel.add(panelL8);
        
        this.enablePropertiesFields(false);
        
  		return propertiesPanel;
    }   
        

//  ****************************************************************************    
    
    private JPanel getButtonsPanel()
    {
        JPanel panelButtons = new JPanel();
        panelButtons.setLayout(new BoxLayout(panelButtons, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelButtons, new Dimension(w,100));
  
        //----------------------------------------------------------------------
    	Dimension dimButtons  = new Dimension(100, 25);

    	btn_New = new JButton(bundle.getString("btnNew"));
        this.setDimensionComponent(btn_New, dimButtons);
        btn_New.addActionListener(this);
        
    	btn_Remove = new JButton(bundle.getString("btnRemove"));
        this.setDimensionComponent(btn_Remove, dimButtons);
        btn_Remove.addActionListener(this);
        
    	btn_Modify = new JButton(bundle.getString("btnModify"));
        this.setDimensionComponent(btn_Modify, dimButtons);
        btn_Modify.addActionListener(this);
        
    	JPanel panelButtons1 = new JPanel();
    	panelButtons1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCrossSec_msg3")));
    	panelButtons1.setLayout(new FlowLayout(FlowLayout.CENTER, 15 , 0));
	    this.setDimensionComponent(panelButtons1, new Dimension(w, 60));
	    
    	btn_Apply = new JButton(bundle.getString("btnApply"));
        this.setDimensionComponent(btn_Apply, dimButtons);
        btn_Apply.addActionListener(this);
        getRootPane().setDefaultButton(btn_Apply);
        
	    panelButtons1.add(btn_New);
	    panelButtons1.add(btn_Remove);
	    panelButtons1.add(btn_Modify);
	    panelButtons1.add(btn_Apply);
	    
	    btn_Apply.setEnabled(false);
	    btn_New.setEnabled(true);
	    btn_Remove.setEnabled(true);
	    btn_Modify.setEnabled(true);
	    
    	//----------------------------------------------------------------------

        Btn_Close = new JButton(bundle.getString("btnClose"));
        this.setDimensionComponent(Btn_Close, dimButtons);
        Btn_Close.addActionListener(this);
        getRootPane().setDefaultButton(Btn_Close);
    	        
        JPanel panelButtons2 = new JPanel();
	    this.setDimensionComponent(panelButtons2, new Dimension(w, 35));
        panelButtons2.setLayout(new FlowLayout(FlowLayout.CENTER, 15 , 5));

        panelButtons2.add(Btn_Close);
        
        //----------------------------------------------------------------------
        
        panelButtons.add(panelButtons1);
        panelButtons.add(panelButtons2);
        
    	return panelButtons;
    }  
    
//	****************************************************************************
    
    /** Adds a new cross section to a FEM Model*/
    private void newCrossSection()
    {
    	ArrayList<Degeneration> degen = femModel.getDegenerationsList();
    	
    	ArrayList<String> labelList = new ArrayList<String>();
    	for (int i=0; i<degen.size(); i++)
    	{
    		labelList.add(degen.get(i).getLabel());
    	}
    		
    	CrossSectionNameDialog dlg = new CrossSectionNameDialog(frame, this, labelList);
    	

		if (dlg.getOptionButton() == 0)
		{
			String sec_name = dlg.getName();
			
			PrescribedDegeneration pdg = new PrescribedDegeneration();
			pdg.setLabel(sec_name);
			femModel.getDegenerationsList().add(pdg);
			
			listPanel.setListData(this.updatesSectionNames());
			listPanel.repaint();
			listPanel.setSelectedValue(sec_name, true);
			newSecIndex = listPanel.getSelectedIndex();
			
			this.enablePropertiesFields(true);

		    txtf_Area.setText("0.");
		    txtf_Ix.setText("0.");
		    txtf_Iy.setText("0.");
		    txtf_Iz.setText("0.");
		    txtf_H.setText("1.");
		    txtf_Th.setText("1.");
		    txtf_FormFactorY.setText("0.");
		    txtf_FormFactorZ.setText("0.");
		    
		    btn_Apply.setEnabled(true);
		    btn_New.setEnabled(false);
		    btn_Remove.setEnabled(false);
		    btn_Modify.setEnabled(false);
		}
    }
    
//	****************************************************************************
    
    /** Removes a cross section from a FEM Model*/
    private void removeCrossSection()
    {
		if(listPanel.getSelectedValues().length != 0)
		{
			int i = listPanel.getSelectedIndex();
			String secName = femModel.getDegenerationsList().get(i).getLabel();
			
			int value;
			value = JOptionPane.showConfirmDialog(this,
				bundle.getString("dlgCrossSec_msg6") + secName,
				bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (value == JOptionPane.YES_OPTION)
			{
				femModel.getDegenerationsList().remove(i);
				listPanel.setListData(this.updatesSectionNames());
				listPanel.repaint();
				listPanel.setSelectedIndex(0);
			}
		}
		if(listPanel.getSelectedValues().length == 0)
		{
		    txtf_Area.setText("");
		    txtf_Ix.setText("");
		    txtf_Iy.setText("");
		    txtf_Iz.setText("");
		    txtf_H.setText("");
		    txtf_Th.setText("");
		    txtf_FormFactorY.setText("");
		    txtf_FormFactorZ.setText("");
		}
    }
    
//	****************************************************************************
    
    /** Modifies a cross section from a FEM Model*/
    private void modifyCrossSection()
    {
		if(listPanel.getSelectedValues().length != 0)
		{
			newSecIndex = listPanel.getSelectedIndex();
			
			this.enablePropertiesFields(true);
			
		    btn_Apply.setEnabled(true);
		    btn_New.setEnabled(false);
		    btn_Remove.setEnabled(false);
		    btn_Modify.setEnabled(false);
		}
    }
    
//  ****************************************************************************
    
    /** This method is used to enable or disable the properties fields. */
    private void enablePropertiesFields(boolean op)
    {
		txtf_Area.setEditable(op);
	    txtf_Ix.setEditable(op);
	    txtf_Iy.setEditable(op);
	    txtf_Iz.setEditable(op);
	    txtf_H.setEditable(op);
	    txtf_Th.setEditable(op);
	    txtf_FormFactorY.setEditable(op);
	    txtf_FormFactorZ.setEditable(op);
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
    		try {
    			ArrayList<Degeneration> degen = femModel.getDegenerationsList();
    			PrescribedDegeneration pdg = (PrescribedDegeneration)degen.get(this.newSecIndex);

    			pdg.setArea(Double.valueOf(this.txtf_Area.getText()));
    			pdg.setIx(Double.valueOf(this.txtf_Ix.getText()));
    			pdg.setIy(Double.valueOf(this.txtf_Iy.getText()));
    			pdg.setIz(Double.valueOf(this.txtf_Iz.getText()));
    			pdg.setHeight(Double.valueOf(this.txtf_H.getText()));
    			pdg.setThickness(Double.valueOf(this.txtf_Th.getText()));
    			pdg.setFormFactorY(Double.valueOf(this.txtf_FormFactorY.getText()));
    			pdg.setFormFactorZ(Double.valueOf(this.txtf_FormFactorZ.getText()));
    			
    			this.enablePropertiesFields(false);
        		
			    btn_Apply.setEnabled(false);
			    btn_New.setEnabled(true);
			    btn_Remove.setEnabled(true);
			    btn_Modify.setEnabled(true);
        		this.setVisible(true);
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
    	else if (e.getSource() == btn_New)    { this.newCrossSection(); }
    	else if (e.getSource() == btn_Remove) { this.removeCrossSection(); }
    	else if (e.getSource() == btn_Modify) { this.modifyCrossSection(); }
    	else { this.setVisible(false); }  
    }  
    
//	****************************************************************************
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	new ModelCrossSectionDialog(null);
    }    
    	
//  ****************************************************************************
}
