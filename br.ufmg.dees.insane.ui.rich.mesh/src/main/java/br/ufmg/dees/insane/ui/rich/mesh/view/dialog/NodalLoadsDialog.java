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
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/** This class represents a dialog to set nodal attributes.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 26/09/2007
 */
public class NodalLoadsDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int option_Button = CANCEL_OPTION;
    private JButton btn_Cancel;
    private JButton btn_Ok;

    private JLabel lbl_Fx;
    private JLabel lbl_Fy;
    private JLabel lbl_Fz;
    private JLabel lbl_Mx;
    private JLabel lbl_My;
    private JLabel lbl_Mz;

    private JTextField txtf_Fx;
    private JTextField txtf_Fy;
    private JTextField txtf_Fz;
    private JTextField txtf_Mx;
    private JTextField txtf_My;
    private JTextField txtf_Mz;
    
    public double Fx, Fy, Fz, Mx, My, Mz;

    private InternalInterfaceMesh intFrame;
    private int w;
    private Container container;
	private NumberFormat nf;
    private JTabbedPane tabbedPane;
    private ResourceBundle bundle;
	private FemModel femModel;
	private Node firstNode;
	private ArrayList<Node> nodeList;
	private String AnalysisType;
		

//	****************************************************************************  	
    
    public NodalLoadsDialog(InternalInterfaceMesh parent, ArrayList<Node> nodelist)
	{
    	//this.intFrame = parent;
    	//this.nodeList = nodelist;
    	//this.firstNode = nodelist.get(0);
    	//this.femModel = intFrame.getController().getMeshModel().getFemModel();
    	//this.AnalysisType = femModel.getGlobalAnalysisModel().getLabel();
    	
    	this.AnalysisType = "SpaceFrame";
    	
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", getLocale());
    	this. w = 350;
    	init();
    	this.setTitle("Cargas nos Nós");
    	this.setDimensionComponent(this, new Dimension(w,310));
        
    	//this.setLocationRelativeTo((InsaneInterface)intFrame.getOwner()); 
        
        this.setLocationRelativeTo(null); 
        this.setResizable(false);
        this.setModal(true);
        this.validate();
        this.setAlwaysOnTop(true);
        this.setVisible(true);
	}
    
//	****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public void init()
    {    	
        nf = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
  		nf.setMaximumFractionDigits(3);
  		nf.setMinimumFractionDigits(3);

        //----------------------------------------------------------------------
        
        container = getContentPane();
        container.add(BorderLayout.NORTH, getMainPanel());
        container.add(BorderLayout.SOUTH, getPanelButtons());
	} 
    
//  ****************************************************************************  
    
    private JPanel getMainPanel()
    {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEtchedBorder());
	    this.setDimensionComponent(mainPanel, new Dimension(w,250));
	    
	    mainPanel.add(getNodalLoadsPanel());
	    mainPanel.add(getLoadingPanel());
	    
	    return mainPanel;
    }
    
//  ****************************************************************************  
    
    /** Return the tab Forces. */
    private JPanel getLoadingPanel()
    {
    	Dimension dimLoadingPanel  = new Dimension(350, 55);
    	//Dimension dim_chk          = new Dimension(180,25);
    	Dimension dimComboBox      = new Dimension(135, 25);

        JPanel loadingPanel = new JPanel();
        loadingPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
        loadingPanel.setBorder(BorderFactory.createTitledBorder("Incluir no carregamento"));
	    this.setDimensionComponent(loadingPanel, dimLoadingPanel);
	    
	    JComboBox cmb_Loading = new JComboBox();
	    cmb_Loading.addItem("Peso Proprio");
	    cmb_Loading.addItem("Sobrecarga 1");
	    cmb_Loading.setPreferredSize(dimComboBox);

	    cmb_Loading.setSelectedIndex(0);
	    
	    //JCheckBox chk_visible = new JCheckBox("Visível");
        //this.setDimensionComponent(chk_visible, dim_chk);
	    
	    loadingPanel.add(cmb_Loading);
        //loadingPanel.add(chk_visible);

	    return loadingPanel;
    }
        
//  ****************************************************************************  
    
    /** Return the tab Forces. */
    private JPanel getNodalLoadsPanel()
    {
    	Dimension dimPanelC1 = new Dimension(270, 190);
    	Dimension dim_lbl    = new Dimension(260,20);
    	
    	Dimension dimPanelC2 = new Dimension(70, 190);
    	Dimension dim_txtf   = new Dimension(60,20);
    	
        JPanel nodalLoadsPanel = new JPanel();
        nodalLoadsPanel.setLayout(new BoxLayout(nodalLoadsPanel, BoxLayout.X_AXIS));
	    this.setDimensionComponent(nodalLoadsPanel, new Dimension(w,190));

        lbl_Fx = new JLabel("Fx: for\u00e7a na dire\u00e7\u00e3o X");
        this.setDimensionComponent(lbl_Fx, dim_lbl);

        txtf_Fx = new JTextField("0.000");
        this.setDimensionComponent(txtf_Fx, dim_txtf);

        lbl_Fy = new JLabel("Fy: for\u00e7a na dire\u00e7\u00e3o Y");
        this.setDimensionComponent(lbl_Fy, dim_lbl);

        txtf_Fy = new JTextField("0.000");
        this.setDimensionComponent(txtf_Fy, dim_txtf);

        lbl_Fz = new JLabel("Fz: for\u00e7a na dire\u00e7\u00e3o Z");
        this.setDimensionComponent(lbl_Fz, dim_lbl);

        txtf_Fz = new JTextField("0.000");
        this.setDimensionComponent(txtf_Fz, dim_txtf);

        lbl_Mx = new JLabel("Mx: momento em torno do eixo X");
        this.setDimensionComponent(lbl_Mx, dim_lbl);

        txtf_Mx = new JTextField("0.000");
        this.setDimensionComponent(txtf_Mx, dim_txtf);

        lbl_My = new JLabel("My: momento em torno do eixo Y");
        this.setDimensionComponent(lbl_My, dim_lbl);

        txtf_My = new JTextField("0.000");
        this.setDimensionComponent(txtf_My, dim_txtf);

        lbl_Mz = new JLabel("Mz: momento em torno do eixo Z");
        this.setDimensionComponent(lbl_Mz, dim_lbl);

        txtf_Mz = new JTextField("0.000");
        this.setDimensionComponent(txtf_Mz, dim_txtf);
	    
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setVgap(10);
        
        JPanel panelC1 = new JPanel();
	    this.setDimensionComponent(panelC1, dimPanelC1);
        panelC1.setLayout(flow1);
        panelC1.add(lbl_Fx);
        panelC1.add(lbl_Fy);
        panelC1.add(lbl_Fz);
        panelC1.add(lbl_Mx);
        panelC1.add(lbl_My);
        panelC1.add(lbl_Mz);
        
        JPanel panelC2 = new JPanel();
	    this.setDimensionComponent(panelC2, dimPanelC2);
        panelC2.setLayout(flow1);
        panelC2.add(txtf_Fx);
        panelC2.add(txtf_Fy);
        panelC2.add(txtf_Fz);
        panelC2.add(txtf_Mx);
        panelC2.add(txtf_My);
        panelC2.add(txtf_Mz);   
        
        nodalLoadsPanel.add(panelC1);
        nodalLoadsPanel.add(panelC2);
        
        this.enableTextFields();

	    return nodalLoadsPanel;
    }
    
    
//  ****************************************************************************
    
    /** Initializes all fields. */
    private void enableTextFields()
    {
    	boolean enableKey[] = new boolean[6];
    	
    	if (AnalysisType.equals("Beam"))
    	{
    		enableKey[0] = false;
    		enableKey[1] = true;
    		enableKey[2] = false;
    		enableKey[3] = false;
    		enableKey[4] = false;
    		enableKey[5] = true;
    	}
    	else if (AnalysisType.equals("PlaneFrame"))
    	{
    		enableKey[0] = true;
    		enableKey[1] = true;
    		enableKey[2] = false;
    		enableKey[3] = false;
    		enableKey[4] = false;
    		enableKey[5] = true;
    	}
    	else if (AnalysisType.equals("PlaneTruss"))
    	{
    		enableKey[0] = true;
    		enableKey[1] = true;
    		enableKey[2] = false;
    		enableKey[3] = false;
    		enableKey[4] = false;
    		enableKey[5] = false;
    	}
    	else if (AnalysisType.equals("Grid"))
    	{
    		enableKey[0] = false;
    		enableKey[1] = true;
    		enableKey[2] = false;
    		enableKey[3] = true;
    		enableKey[4] = false;
    		enableKey[5] = true;
    	}
    	else if (AnalysisType.equals("SpaceFrame"))
    	{
    		enableKey[0] = true;
    		enableKey[1] = true;
    		enableKey[2] = true;
    		enableKey[3] = true;
    		enableKey[4] = true;
    		enableKey[5] = true;
    	}
    	else if (AnalysisType.equals("SpaceTruss"))
    	{
    		enableKey[0] = true;
    		enableKey[1] = true;
    		enableKey[2] = true;
    		enableKey[3] = false;
    		enableKey[4] = false;
    		enableKey[5] = false;
    	}
    	
    	//----------------------------------------------------------------------
    	// Filling the forces fields
	    txtf_Fx.setEnabled(enableKey[0]); 
	    txtf_Fy.setEnabled(enableKey[1]);
	    txtf_Fz.setEnabled(enableKey[2]);
	    txtf_Mx.setEnabled(enableKey[3]);
	    txtf_My.setEnabled(enableKey[4]);
	    txtf_Mz.setEnabled(enableKey[5]);
	    
//	    if (firstNode.getNodeValues(Node.DUAL_VARIABLE) != null)
//	    {
//			DoublePointValues dpv = (DoublePointValues)firstNode.getNodeValues(Node.DUAL_VARIABLE);
//			
//			txtf_Fx.setText(nf.format(dpv.getDoublePointValue(0)));
//			txtf_Fy.setText(nf.format(dpv.getDoublePointValue(1)));
//			txtf_Fz.setText(nf.format(dpv.getDoublePointValue(2)));
//			txtf_Mx.setText(nf.format(dpv.getDoublePointValue(3)));
//			txtf_My.setText(nf.format(dpv.getDoublePointValue(4)));
//			txtf_Mz.setText(nf.format(dpv.getDoublePointValue(5)));
//	    }
//	    else
//	    {
//	    	Iterator<Node> itr = nodeList.iterator();
//			while(itr.hasNext())
//			{
//				Node node = itr.next();
//				
//				DoublePointValues dualVar = new DoublePointValues();
//				for(int i=0; i<6; i++) 
//					{ dualVar.addPointValue(0.0); }
//				node.setNodeValues(Node.DUAL_VARIABLE, dualVar);
//			}
//	    }
    }    
        
//  ****************************************************************************    
    
    private JPanel getPanelButtons()
    {
    	Dimension dimButtons = new Dimension(85,25);
    	
    	btn_Ok = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btn_Ok, dimButtons);
        btn_Ok.addActionListener(this);
        getRootPane().setDefaultButton(btn_Ok);
        
        btn_Cancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btn_Cancel, dimButtons);
        btn_Cancel.addActionListener(this);
    	
	    FlowLayout flow = new FlowLayout();
        flow.setAlignment(FlowLayout.CENTER);
        flow.setHgap(15);
        
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
        panelButtons.setLayout(flow);
        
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

    	if (e.getSource() == btn_Ok)
    	{
    		try
    		{			
    			Fx = Double.valueOf(this.txtf_Fx.getText());
    			Fy = Double.valueOf(this.txtf_Fy.getText());
    			Fz = Double.valueOf(this.txtf_Fz.getText());
    			Mx = Double.valueOf(this.txtf_Mx.getText());
    			My = Double.valueOf(this.txtf_My.getText());
    			Mz = Double.valueOf(this.txtf_Mz.getText());
        		this.option_Button = OK_OPTION;
        		this.setVisible(false);
    		}
    		catch (Exception ex) 
    		{
    			Toolkit.getDefaultToolkit().beep();
    			this.setVisible(false);
    		}
    	}
    	else
    	{
    		this.option_Button = CANCEL_OPTION;
    		this.setVisible(false);
    		this.dispose();
    	}  
    }  
    
//	****************************************************************************
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	new NodalLoadsDialog(null, null);
    }    
    	
//  ****************************************************************************
}
