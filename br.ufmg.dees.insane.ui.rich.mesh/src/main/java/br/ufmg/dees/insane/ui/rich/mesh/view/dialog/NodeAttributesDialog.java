package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.BorderLayout;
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
import java.util.Iterator;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/** This class represents a dialog to set nodal attributes.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 27/09/2007
 */
public class NodeAttributesDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int option_Button = CANCEL_OPTION;
    private JButton btn_Cancel;
    private JButton btn_Ok;
    
    private JLabel lbl_Dx;
    private JLabel lbl_Dy;
    private JLabel lbl_Dz;
    private JLabel lbl_Rx;
    private JLabel lbl_Ry;
    private JLabel lbl_Rz;
    
    private JLabel lbl_Kx;
    private JLabel lbl_Ky;
    private JLabel lbl_Kz;
    private JLabel lbl_Krx;
    private JLabel lbl_Kry;
    private JLabel lbl_Krz;
    
    private JLabel lbl_Msx;
    private JLabel lbl_Msy;
    private JLabel lbl_Msz;
    private JLabel lbl_Msrx;
    private JLabel lbl_Msry;
    private JLabel lbl_Msrz;
    
    private JLabel lbl_Cx;
    private JLabel lbl_Cy;
    private JLabel lbl_Cz;
    private JLabel lbl_Crx;
    private JLabel lbl_Cry;
    private JLabel lbl_Crz;
    
    private JLabel lbl_AngleX;
    private JLabel lbl_AngleY;
    private JLabel lbl_AngleZ;

    private JCheckBox restraintRdx;
    private JCheckBox restraintRdy;
    private JCheckBox restraintRdz;
    private JCheckBox restraintRrx;
    private JCheckBox restraintRry;
    private JCheckBox restraintRrz;

    private JTextField txtf_Dx;
    private JTextField txtf_Dy;
    private JTextField txtf_Dz;
    private JTextField txtf_Rx;
    private JTextField txtf_Ry;
    private JTextField txtf_Rz;
    
    private JTextField txtf_Cx;
    private JTextField txtf_Cy;
    private JTextField txtf_Cz;
    private JTextField txtf_Crx;
    private JTextField txtf_Cry;
    private JTextField txtf_Crz;
    
    private JTextField txtf_Msx;
    private JTextField txtf_Msy;
    private JTextField txtf_Msz;
    private JTextField txtf_Msrx;
    private JTextField txtf_Msry;
    private JTextField txtf_Msrz;
    
    private JTextField txtf_Kx;
    private JTextField txtf_Ky;
    private JTextField txtf_Kz;
    private JTextField txtf_Krx;
    private JTextField txtf_Kry;
    private JTextField txtf_Krz;
    
    private JTextField txtf_AngleX;
    private JTextField txtf_AngleY;
    private JTextField txtf_AngleZ;

	public boolean Rdx, Rdy, Rdz, Rrx, Rry, Rrz;
	public double AngX, AngY, AngZ;
    public double Kx, Ky, Kz, Krx, Kry, Krz;
    public double Dx, Dy, Dz, Rx, Ry, Rz;
    public double Msx, Msy, Msz, Msrx, Msry, Msrz;
    public double Cx, Cy, Cz, Crx, Cry, Crz;
    
    private InternalInterfaceMesh intFrame;
    private int w;
    private Container container;
	private NumberFormat nf;
    private JTabbedPane tabbedPane;
    private ResourceBundle bundle;
	private MeshPrepModel meshModel;
	private Vertex firstVertex;
	private ArrayList<Vertex> vertexList;
	private String AnalysisType;
	
	private static Dimension dimPanelC1  = new Dimension(270, 190);
	private static Dimension dimPanelC2  = new Dimension(70, 190);
	private static Dimension dimPanelImg = new Dimension(160, 190);
	private static Dimension dim_lbl     = new Dimension(270,20);
	private static Dimension dim_txtf    = new Dimension(60,20);
	private static Dimension dimButtons  = new Dimension(85,25);
	

//	****************************************************************************  	
    
    public NodeAttributesDialog(InternalInterfaceMesh parent, ArrayList<Vertex> vertexList)
	{
    	this.intFrame = parent;
    	this.vertexList = vertexList;
    	this.firstVertex = vertexList.get(0);
    	this.meshModel = intFrame.getController().getMeshModel();
    	this.AnalysisType = meshModel.getGlobalAnalysisModel();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this. w = 520;
    	init();
    	this.setDimensionComponent(this, new Dimension(w,290));
        this.setLocationRelativeTo((InsaneInterface)intFrame.getOwner()); 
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
  	  	tabbedPane = new JTabbedPane();
        this.setDimensionComponent(tabbedPane, new Dimension(480, 215));
        tabbedPane.add(bundle.getString("dlgNodeAttr_msg1"), getTabRestraints());
        tabbedPane.add(bundle.getString("dlgNodeAttr_msg2"), getTabAngle());
        tabbedPane.add(bundle.getString("dlgNodeAttr_msg3"), getTabSprings());
        tabbedPane.add(bundle.getString("dlgNodeAttr_msg4"), getTabPreDesloc());
        tabbedPane.add(bundle.getString("dlgNodeAttr_msg5"), getTabMass());
        tabbedPane.add(bundle.getString("dlgNodeAttr_msg6"), getTabConstraints());
        
        //----------------------------------------------------------------------
  		
        nf = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
  		nf.setMaximumFractionDigits(3);
  		nf.setMinimumFractionDigits(3);
        this.initFields();

        //----------------------------------------------------------------------
        
        container = getContentPane();
        container.add(BorderLayout.CENTER, tabbedPane);
        container.add(BorderLayout.SOUTH,  this.getPanelButtons());
	} 
    
//  ****************************************************************************
    
    /** Initializes all fields. */
    private void initFields()
    {
    	boolean enableKey[] = new boolean[6];
    	String anType = "";
    	
    	if (AnalysisType.equals("Beam"))
    	{
    		enableKey[0] = false;
    		enableKey[1] = true;
    		enableKey[2] = false;
    		enableKey[3] = false;
    		enableKey[4] = false;
    		enableKey[5] = true;
    		anType = bundle.getString("dlgAnalysis_msg1");
    	}
    	else if (AnalysisType.equals("PlaneFrame"))
    	{
    		enableKey[0] = true;
    		enableKey[1] = true;
    		enableKey[2] = false;
    		enableKey[3] = false;
    		enableKey[4] = false;
    		enableKey[5] = true;
    		anType = bundle.getString("dlgAnalysis_msg2");
    	}
    	else if (AnalysisType.equals("PlaneTruss"))
    	{
    		enableKey[0] = true;
    		enableKey[1] = true;
    		enableKey[2] = false;
    		enableKey[3] = false;
    		enableKey[4] = false;
    		enableKey[5] = false;
    		anType = bundle.getString("dlgAnalysis_msg3");
    	}
    	else if (AnalysisType.equals("Grid"))
    	{
    		enableKey[0] = false;
    		enableKey[1] = true;
    		enableKey[2] = false;
    		enableKey[3] = true;
    		enableKey[4] = false;
    		enableKey[5] = true;
    		anType = bundle.getString("dlgAnalysis_msg4");
    	}
    	else if (AnalysisType.equals("SpaceFrame"))
    	{
    		enableKey[0] = true;
    		enableKey[1] = true;
    		enableKey[2] = true;
    		enableKey[3] = true;
    		enableKey[4] = true;
    		enableKey[5] = true;
    		anType = bundle.getString("dlgAnalysis_msg5");
    	}
    	else if (AnalysisType.equals("SpaceTruss"))
    	{
    		enableKey[0] = true;
    		enableKey[1] = true;
    		enableKey[2] = true;
    		enableKey[3] = false;
    		enableKey[4] = false;
    		enableKey[5] = false;
    		anType = bundle.getString("dlgAnalysis_msg6");
    	}
    	
    	this.setTitle(bundle.getString("dlgNodeAttr_msg0") + "  /  " 
    			+ bundle.getString("dlgAnalysis_msg0") + ":  " + anType);
    	
    	//----------------------------------------------------------------------
    	// Filling the restraints fields
    	restraintRdx.setEnabled(enableKey[0]); 
		restraintRdy.setEnabled(enableKey[1]);
		restraintRdz.setEnabled(enableKey[2]);
		restraintRrx.setEnabled(enableKey[3]);
		restraintRry.setEnabled(enableKey[4]);
		restraintRrz.setEnabled(enableKey[5]);
    	
		if (firstVertex.getValue("RESTRAINTS") != null)
		{
			BooleanPointValues bpv = (BooleanPointValues)firstVertex.getValue("RESTRAINTS");
			restraintRdx.setSelected(bpv.getBooleanPointValue(0));
			restraintRdy.setSelected(bpv.getBooleanPointValue(1));
			restraintRdz.setSelected(bpv.getBooleanPointValue(2));
			restraintRrx.setSelected(bpv.getBooleanPointValue(3));
			restraintRry.setSelected(bpv.getBooleanPointValue(4));
			restraintRrz.setSelected(bpv.getBooleanPointValue(5));	
		}
		else
		{
	    	Iterator<Vertex> itr = vertexList.iterator();
			while(itr.hasNext())
			{
				Vertex vertex = itr.next();
				
				BooleanPointValues restrVar = new BooleanPointValues();
				for(int i=0; i<6; i++) 
					{ restrVar.addPointValue(false); }
				vertex.setValue("RESTRAINTS", restrVar);
			}
		}
    
  
    	//----------------------------------------------------------------------
    	// Filling the prescribed displacement fields
	    txtf_Dx.setEnabled(enableKey[0]); 
	    txtf_Dy.setEnabled(enableKey[1]);
	    txtf_Dz.setEnabled(enableKey[2]);
	    txtf_Rx.setEnabled(enableKey[3]);
	    txtf_Ry.setEnabled(enableKey[4]);
	    txtf_Rz.setEnabled(enableKey[5]);
	    
	    if (firstVertex.getValue("PRE_STATE_VARIABLE") != null)
	    {
			DoublePointValues dpv = (DoublePointValues)firstVertex.getValue("PRE_STATE_VARIABLE");
			
			txtf_Dx.setText(nf.format(dpv.getDoublePointValue(0)));
			txtf_Dy.setText(nf.format(dpv.getDoublePointValue(1)));
			txtf_Dz.setText(nf.format(dpv.getDoublePointValue(2)));
			txtf_Rx.setText(nf.format(dpv.getDoublePointValue(3)));
			txtf_Ry.setText(nf.format(dpv.getDoublePointValue(4)));
			txtf_Rz.setText(nf.format(dpv.getDoublePointValue(5)));
	    }
	    else
	    {
	    	Iterator<Vertex> itr = vertexList.iterator();
			while(itr.hasNext())
			{
				Vertex vertex = itr.next();
				
				DoublePointValues dualVar = new DoublePointValues();
				for(int i=0; i<6; i++) 
					{ dualVar.addPointValue(0.0); }
				vertex.setValue("PRE_STATE_VARIABLE", dualVar);
			}
	    }
	    
	   
    	//----------------------------------------------------------------------
    	// Filling the masses fields
	    txtf_Msx.setEnabled(enableKey[0]); 
	    txtf_Msy.setEnabled(enableKey[1]);
	    txtf_Msz.setEnabled(enableKey[2]);
	    txtf_Msrx.setEnabled(enableKey[3]);
	    txtf_Msry.setEnabled(enableKey[4]);
	    txtf_Msrz.setEnabled(enableKey[5]);
	    
	    if (firstVertex.getValue("COEFFICIENTS_A") != null)
	    {
			DoublePointValues dpv = (DoublePointValues)firstVertex.getValue("COEFFICIENTS_A");
			
			txtf_Msx.setText(nf.format(dpv.getDoublePointValue(0)));
			txtf_Msy.setText(nf.format(dpv.getDoublePointValue(1)));
			txtf_Msz.setText(nf.format(dpv.getDoublePointValue(2)));
			txtf_Msrx.setText(nf.format(dpv.getDoublePointValue(3)));
			txtf_Msry.setText(nf.format(dpv.getDoublePointValue(4)));
			txtf_Msrz.setText(nf.format(dpv.getDoublePointValue(5)));
	    }
	    else
	    {
	    	Iterator<Vertex> itr = vertexList.iterator();
			while(itr.hasNext())
			{
				Vertex vertex = itr.next();
				
				DoublePointValues dualVar = new DoublePointValues();
				for(int i=0; i<6; i++) 
					{ dualVar.addPointValue(0.0); }
				vertex.setValue("COEFFICIENTS_A", dualVar);
			}
	    }	    
	    
	    
    	//----------------------------------------------------------------------
    	// Filling the constraints fields
	    txtf_Cx.setEnabled(enableKey[0]); 
	    txtf_Cy.setEnabled(enableKey[1]);
	    txtf_Cz.setEnabled(enableKey[2]);
	    txtf_Crx.setEnabled(enableKey[3]);
	    txtf_Cry.setEnabled(enableKey[4]);
	    txtf_Crz.setEnabled(enableKey[5]);
	    
	    if (firstVertex.getValue("COEFFICIENTS_B") != null)
	    {
			DoublePointValues dpv = (DoublePointValues)firstVertex.getValue("COEFFICIENTS_B");
			
			txtf_Cx.setText(nf.format(dpv.getDoublePointValue(0)));
			txtf_Cy.setText(nf.format(dpv.getDoublePointValue(1)));
			txtf_Cz.setText(nf.format(dpv.getDoublePointValue(2)));
			txtf_Crx.setText(nf.format(dpv.getDoublePointValue(3)));
			txtf_Cry.setText(nf.format(dpv.getDoublePointValue(4)));
			txtf_Crz.setText(nf.format(dpv.getDoublePointValue(5)));
	    }
	    else
	    {
	    	Iterator<Vertex> itr = vertexList.iterator();
			while(itr.hasNext())
			{
				Vertex vertex = itr.next();
				
				DoublePointValues dualVar = new DoublePointValues();
				for(int i=0; i<6; i++) 
					{ dualVar.addPointValue(0.0); }
				vertex.setValue("COEFFICIENTS_B", dualVar);
			}
	    }
	    
    	//----------------------------------------------------------------------
    	// Filling the angle fields	
	    
	    if (firstVertex.getValue("ANGLE") != null)
	    {
			DoublePointValues dpv = (DoublePointValues)firstVertex.getValue("ANGLE");
			
			txtf_AngleX.setText(nf.format(dpv.getDoublePointValue(0)));
			txtf_AngleY.setText(nf.format(dpv.getDoublePointValue(1)));
			txtf_AngleZ.setText(nf.format(dpv.getDoublePointValue(2)));
	    }
	    else
	    {
	    	Iterator<Vertex> itr = vertexList.iterator();
			while(itr.hasNext())
			{
				Vertex vertex = itr.next();
				
				DoublePointValues dualVar = new DoublePointValues();
				for(int i=0; i<3; i++) 
					{ dualVar.addPointValue(0.0); }
				vertex.setValue("ANGLE", dualVar);
			}
	    }
	    
	    
    	//----------------------------------------------------------------------
    	// Filling the springs fields
	    txtf_Kx.setEnabled(enableKey[0]); 
	    txtf_Ky.setEnabled(enableKey[1]);
	    txtf_Kz.setEnabled(enableKey[2]);
	    txtf_Krx.setEnabled(enableKey[3]);
	    txtf_Kry.setEnabled(enableKey[4]);
	    txtf_Krz.setEnabled(enableKey[5]);
	    
		if ((firstVertex.getValue("RESTRAINTS") != null) && 
		    (firstVertex.getValue("COEFFICIENTS_C") != null))
		{
			BooleanPointValues bpv = (BooleanPointValues)firstVertex.getValue("RESTRAINTS");
			DoublePointValues  dpv = (DoublePointValues)firstVertex.getValue("COEFFICIENTS_C");
			DoublePointValues  ang = (DoublePointValues)firstVertex.getValue("ANGLE");

			txtf_Kx.setText(nf.format(dpv.getDoublePointValue(0)));
			txtf_Ky.setText(nf.format(dpv.getDoublePointValue(1)));
			txtf_Kz.setText(nf.format(dpv.getDoublePointValue(2)));
			txtf_Krx.setText(nf.format(dpv.getDoublePointValue(3)));
			txtf_Kry.setText(nf.format(dpv.getDoublePointValue(4)));
			txtf_Krz.setText(nf.format(dpv.getDoublePointValue(5)));

			if (bpv.getBooleanPointValue(0) || ang.getDoublePointValue(0) == 0.0)
				txtf_Kx.setEnabled(false);
			if (bpv.getBooleanPointValue(1) || ang.getDoublePointValue(1) == 0.0)
				txtf_Ky.setEnabled(false);
			if (bpv.getBooleanPointValue(2) || ang.getDoublePointValue(2) == 0.0)
				txtf_Kz.setEnabled(false);
			if (bpv.getBooleanPointValue(3) || ang.getDoublePointValue(1) == 0.0)
				txtf_Krx.setEnabled(false);
			if (bpv.getBooleanPointValue(4) || ang.getDoublePointValue(2) == 0.0)
				txtf_Kry.setEnabled(false);
			if (bpv.getBooleanPointValue(5) || ang.getDoublePointValue(3) == 0.0)
				txtf_Krz.setEnabled(false);
		}
	    else
	    {
	    	Iterator<Vertex> itr = vertexList.iterator();
			while(itr.hasNext())
			{
				Vertex vertex = itr.next();
				
				DoublePointValues dualVar = new DoublePointValues();
				for(int i=0; i<6; i++) 
					{ dualVar.addPointValue(0.0); }
				vertex.setValue("COEFFICIENTS_C", dualVar);
			}
	    }
    }
    

//  ****************************************************************************  
    
    /** Return the tab Restraints. */
    private JPanel getTabRestraints()
    {
        JPanel panelRestraints = new JPanel();
        panelRestraints.setLayout(new BoxLayout(panelRestraints, BoxLayout.X_AXIS));
	    this.setDimensionComponent(panelRestraints, new Dimension(w,190));
    	
	    Dimension dimCheckBox = new Dimension(210,20);
    	
	    restraintRdx = new JCheckBox("Impedir deslocamento X");
        this.setDimensionComponent(restraintRdx, dimCheckBox);
        
	    restraintRdy = new JCheckBox("Impedir deslocamento Y");
        this.setDimensionComponent(restraintRdy, dimCheckBox);
        
	    restraintRdz = new JCheckBox("Impedir deslocamento Z");
        this.setDimensionComponent(restraintRdz, dimCheckBox);
        
	    restraintRrx = new JCheckBox("Impedir rota\u00e7\u00e3o em X");
        this.setDimensionComponent(restraintRrx, dimCheckBox);
        
	    restraintRry = new JCheckBox("Impedir rota\u00e7\u00e3o em Y");
        this.setDimensionComponent(restraintRry, dimCheckBox);
        
	    restraintRrz = new JCheckBox("Impedir rota\u00e7\u00e3o em Z");
        this.setDimensionComponent(restraintRrz, dimCheckBox);
	    
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setHgap(10);
        flow1.setVgap(10);
        
        JPanel panelC1 = new JPanel();
	    this.setDimensionComponent(panelC1, dimPanelC1);
        panelC1.setLayout(flow1);
        panelC1.add(restraintRdx);
        panelC1.add(restraintRdy);
        panelC1.add(restraintRdz);
        panelC1.add(restraintRrx);
        panelC1.add(restraintRry);
        panelC1.add(restraintRrz);
        
        JPanel panelC2 = new JPanel();
	    this.setDimensionComponent(panelC2, dimPanelC2);
        panelC2.setLayout(flow1);

        ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAtt-01.gif"));
        panelRestraints.add(getImagePanel(img));
        panelRestraints.add(panelC1);
        panelRestraints.add(panelC2);

    	return panelRestraints;
    }
    
//  ****************************************************************************  
    
    /** Return the tab Springs. */
    private JPanel getTabSprings()
    {
        JPanel panelSprings = new JPanel();
        panelSprings.setLayout(new BoxLayout(panelSprings, BoxLayout.X_AXIS));
	    this.setDimensionComponent(panelSprings, new Dimension(w,190));
	    
	    lbl_Kx = new JLabel("Kx:  coef. de mola \u00e0 transla\u00e7\u00e3o X");
	    this.setDimensionComponent(lbl_Kx, dim_lbl);

	    txtf_Kx = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Kx, dim_txtf);

	    lbl_Ky = new JLabel("Ky:  coef. de mola \u00e0 transla\u00e7\u00e3o Y");
	    this.setDimensionComponent(lbl_Ky, dim_lbl);

	    txtf_Ky = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Ky, dim_txtf);

	    lbl_Kz = new JLabel("Kz:  coef. de mola \u00e0 transla\u00e7\u00e3o Z");
	    this.setDimensionComponent(lbl_Kz, dim_lbl);

	    txtf_Kz = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Kz, dim_txtf);

	    lbl_Krx = new JLabel("Krx: coef. de mola \u00e0 rota\u00e7\u00e3o em X");
	    this.setDimensionComponent(lbl_Krx, dim_lbl);

	    txtf_Krx = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Krx, dim_txtf);

	    lbl_Kry = new JLabel("Kry: coef. de mola \u00e0 rota\u00e7\u00e3o em Y");
	    this.setDimensionComponent(lbl_Kry, dim_lbl);

	    txtf_Kry = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Kry, dim_txtf);

	    lbl_Krz = new JLabel("Krz: coef. de mola \u00e0 rota\u00e7\u00e3o em Z");
	    this.setDimensionComponent(lbl_Krz, dim_lbl);

	    txtf_Krz = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Krz, dim_txtf);
	    
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setHgap(10);
        flow1.setVgap(10);
        
        JPanel panelC1 = new JPanel();
	    this.setDimensionComponent(panelC1, dimPanelC1);
        panelC1.setLayout(flow1);
        panelC1.add(lbl_Kx);
        panelC1.add(lbl_Ky);
        panelC1.add(lbl_Kz);
        panelC1.add(lbl_Krx);
        panelC1.add(lbl_Kry);
        panelC1.add(lbl_Krz);
        
        JPanel panelC2 = new JPanel();
	    this.setDimensionComponent(panelC2, dimPanelC2);
        panelC2.setLayout(flow1);
        panelC2.add(txtf_Kx);
        panelC2.add(txtf_Ky);
        panelC2.add(txtf_Kz);
        panelC2.add(txtf_Krx);
        panelC2.add(txtf_Kry);
        panelC2.add(txtf_Krz); 
	    
        ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeSpring.gif"));
        panelSprings.add(getImagePanel(img));
        panelSprings.add(panelC1);
        panelSprings.add(panelC2);
    	
	    return panelSprings;
    }

//  ****************************************************************************  
    
    /** Return the tab PreDesloc. */
    private JPanel getTabPreDesloc()
    {
    
        JPanel panelPreDesloc = new JPanel();
        panelPreDesloc.setLayout(new BoxLayout(panelPreDesloc, BoxLayout.X_AXIS));
	    this.setDimensionComponent(panelPreDesloc, new Dimension(w,195));

	    lbl_Dx = new JLabel("Dx:  deslocamento X");
	    this.setDimensionComponent(lbl_Dx, dim_lbl);

	    txtf_Dx = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Dx, dim_txtf);

	    lbl_Dy = new JLabel("Dy:  deslocamento Y");
	    this.setDimensionComponent(lbl_Dy, dim_lbl);

	    txtf_Dy = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Dy, dim_txtf);

	    lbl_Dz = new JLabel("Dz:  deslocamento Z");
	    this.setDimensionComponent(lbl_Dz, dim_lbl);

	    txtf_Dz = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Dz, dim_txtf);

	    lbl_Rx = new JLabel("Rx: rotação em X");
	    this.setDimensionComponent(lbl_Rx, dim_lbl);

	    txtf_Rx = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Rx, dim_txtf);

	    lbl_Ry = new JLabel("Ry: rotação em Y");
	    this.setDimensionComponent(lbl_Ry, dim_lbl);

	    txtf_Ry = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Ry, dim_txtf);

	    lbl_Rz = new JLabel("Rz: rotação em Z");
	    this.setDimensionComponent(lbl_Rz, dim_lbl);

	    txtf_Rz = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Rz, dim_txtf);
	    
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setHgap(10);
        flow1.setVgap(10);
        
        JPanel panelC1 = new JPanel();
	    this.setDimensionComponent(panelC1, dimPanelC1);
        panelC1.setLayout(flow1);
        panelC1.add(lbl_Dx);
        panelC1.add(lbl_Dy);
        panelC1.add(lbl_Dz);
        panelC1.add(lbl_Rx);
        panelC1.add(lbl_Ry);
        panelC1.add(lbl_Rz);
        
        JPanel panelC2 = new JPanel();
	    this.setDimensionComponent(panelC2, dimPanelC2);
        panelC2.setLayout(flow1);
        panelC2.add(txtf_Dx);
        panelC2.add(txtf_Dy);
        panelC2.add(txtf_Dz);
        panelC2.add(txtf_Rx);
        panelC2.add(txtf_Ry);
        panelC2.add(txtf_Rz);         
 
        ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodePreDisplac.gif"));
        panelPreDesloc.add(getImagePanel(img));
        panelPreDesloc.add(panelC1);
        panelPreDesloc.add(panelC2);
        
	    return panelPreDesloc;
    }      
    
//  ****************************************************************************  
    
    /** Return the tab Massa. */
    private JPanel getTabMass()
    {
        JPanel panelMass = new JPanel();
        panelMass.setLayout(new BoxLayout(panelMass, BoxLayout.X_AXIS));
	    this.setDimensionComponent(panelMass, new Dimension(w,195));
        
	    lbl_Msx = new JLabel("Msx:  direção X");
	    this.setDimensionComponent(lbl_Msx, dim_lbl);

	    txtf_Msx = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Msx, dim_txtf);

	    lbl_Msy = new JLabel("Msy:  direção Y");
	    this.setDimensionComponent(lbl_Msy, dim_lbl);

	    txtf_Msy = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Msy, dim_txtf);

	    lbl_Msz = new JLabel("Msz:  direção Z");
	    this.setDimensionComponent(lbl_Msz, dim_lbl);

	    txtf_Msz = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Msz, dim_txtf);

	    lbl_Msrx = new JLabel("Msrx: rotação em X");
	    this.setDimensionComponent(lbl_Msrx, dim_lbl);

	    txtf_Msrx = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Msrx, dim_txtf);

	    lbl_Msry = new JLabel("Msry: rotação em Y");
	    this.setDimensionComponent(lbl_Msry, dim_lbl);

	    txtf_Msry = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Msry, dim_txtf);

	    lbl_Msrz = new JLabel("Msrz: rotação em Z");
	    this.setDimensionComponent(lbl_Msrz, dim_lbl);

	    txtf_Msrz = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Msrz, dim_txtf);
	    
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setHgap(10);
        flow1.setVgap(10);
        
        JPanel panelC1 = new JPanel();
	    this.setDimensionComponent(panelC1, dimPanelC1);
        panelC1.setLayout(flow1);
        panelC1.add(lbl_Msx);
        panelC1.add(lbl_Msy);
        panelC1.add(lbl_Msz);
        panelC1.add(lbl_Msrx);
        panelC1.add(lbl_Msry);
        panelC1.add(lbl_Msrz);
        
        JPanel panelC2 = new JPanel();
	    this.setDimensionComponent(panelC2, dimPanelC2);
        panelC2.setLayout(flow1);
        panelC2.add(txtf_Msx);
        panelC2.add(txtf_Msy);
        panelC2.add(txtf_Msz);
        panelC2.add(txtf_Msrx);
        panelC2.add(txtf_Msry);
        panelC2.add(txtf_Msrz);
	    
        ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
        panelMass.add(getImagePanel(img));
        panelMass.add(panelC1);
        panelMass.add(panelC2);
        
	    return panelMass;
    } 
    
//  ****************************************************************************  
    
    /** Return the tab Constraints. */
    private JPanel getTabConstraints()
    {
        JPanel panelConstraints = new JPanel();
        panelConstraints.setLayout(new BoxLayout(panelConstraints, BoxLayout.X_AXIS));
	    this.setDimensionComponent(panelConstraints, new Dimension(w,195));

	    lbl_Cx = new JLabel("Cx:  direção X");
	    this.setDimensionComponent(lbl_Cx, dim_lbl);

	    txtf_Cx = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Cx, dim_txtf);

	    lbl_Cy = new JLabel("Cy:  direção Y");
	    this.setDimensionComponent(lbl_Cy, dim_lbl);

	    txtf_Cy = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Cy, dim_txtf);

	    lbl_Cz = new JLabel("Cz:  direção Z");
	    this.setDimensionComponent(lbl_Cz, dim_lbl);

	    txtf_Cz = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Cz, dim_txtf);

	    lbl_Crx = new JLabel("Crx: rotação em X");
	    this.setDimensionComponent(lbl_Crx, dim_lbl);

	    txtf_Crx = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Crx, dim_txtf);

	    lbl_Cry = new JLabel("Cry: rotação em Y");
	    this.setDimensionComponent(lbl_Cry, dim_lbl);

	    txtf_Cry = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Cry, dim_txtf);

	    lbl_Crz = new JLabel("Crz: rotação em Z");
	    this.setDimensionComponent(lbl_Crz, dim_lbl);

	    txtf_Crz = new JTextField("0.000");
	    this.setDimensionComponent(txtf_Crz, dim_txtf);
	    
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setHgap(10);
        flow1.setVgap(10);
        
        JPanel panelC1 = new JPanel();
	    this.setDimensionComponent(panelC1, dimPanelC1);
        panelC1.setLayout(flow1);
        panelC1.add(lbl_Cx);
        panelC1.add(lbl_Cy);
        panelC1.add(lbl_Cz);
        panelC1.add(lbl_Crx);
        panelC1.add(lbl_Cry);
        panelC1.add(lbl_Crz);
        
        JPanel panelC2 = new JPanel();
	    this.setDimensionComponent(panelC2, dimPanelC2);
        panelC2.setLayout(flow1);
        panelC2.add(txtf_Cx);
        panelC2.add(txtf_Cy);
        panelC2.add(txtf_Cz);
        panelC2.add(txtf_Crx);
        panelC2.add(txtf_Cry);
        panelC2.add(txtf_Crz);
	       	
        ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
        panelConstraints.add(getImagePanel(img));
        panelConstraints.add(panelC1);
        panelConstraints.add(panelC2);

	    return panelConstraints;
    } 
    
//  ****************************************************************************  
    
    /** Return the tab Angle. */
    private JPanel getTabAngle()
    {
        JPanel panelAngle = new JPanel();
        panelAngle.setLayout(new BoxLayout(panelAngle, BoxLayout.X_AXIS));
	    this.setDimensionComponent(panelAngle, new Dimension(w,195));
  
	    lbl_AngleX = new JLabel("x / X: ângulo entre eixo x local e X Global");
	    this.setDimensionComponent(lbl_AngleX, dim_lbl);

	    txtf_AngleX = new JTextField("0.000");
	    this.setDimensionComponent(txtf_AngleX, dim_txtf);

	    lbl_AngleY = new JLabel("y / Y: ângulo entre eixo y local e Y Global");
	    this.setDimensionComponent(lbl_AngleY, dim_lbl);

	    txtf_AngleY = new JTextField("0.000");
	    this.setDimensionComponent(txtf_AngleY, dim_txtf);

	    lbl_AngleZ = new JLabel("z / Z: ângulo entre eixo z local e Z Global");
	    this.setDimensionComponent(lbl_AngleZ, dim_lbl);

	    txtf_AngleZ = new JTextField("0.000");
	    this.setDimensionComponent(txtf_AngleZ, dim_txtf);
	    
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setHgap(10);
        flow1.setVgap(10);
        
        JPanel panelC1 = new JPanel();
	    this.setDimensionComponent(panelC1, dimPanelC1);
        panelC1.setLayout(flow1);
        panelC1.add(lbl_AngleX);
        panelC1.add(lbl_AngleY);
        panelC1.add(lbl_AngleZ);
        
        JPanel panelC2 = new JPanel();
	    this.setDimensionComponent(panelC2, dimPanelC2);
        panelC2.setLayout(flow1);
        panelC2.add(txtf_AngleX);
        panelC2.add(txtf_AngleY);
        panelC2.add(txtf_AngleZ);
        
        ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAngle64.gif"));
        panelAngle.add(getImagePanel(img));
        panelAngle.add(panelC1);
        panelAngle.add(panelC2);

	    return panelAngle;
    }     
    
//  ****************************************************************************
    
    /** Returns a panel with a image. */
    private JPanel getImagePanel(ImageIcon img)
    {
        JPanel panelImage = new JPanel();
	    this.setDimensionComponent(panelImage, dimPanelImg);
        panelImage.setBorder(BorderFactory.createLoweredBevelBorder());
        //panelImage.setBackground(Color.BLACK);
        panelImage.setLayout(new GridLayout(1,1,2,2));
        panelImage.add(new JLabel(img));
        
        return panelImage;
    }
        
//  ****************************************************************************    
    
    private JPanel getPanelButtons()
    {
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
    		try {
    			Rdx = restraintRdx.isSelected();
    			Rdy = restraintRdy.isSelected();
    			Rdz = restraintRdz.isSelected();
    			Rrx = restraintRrx.isSelected();
    			Rry = restraintRry.isSelected();
    			Rrz = restraintRrz.isSelected();
    			
    		    AngX = Double.valueOf(this.txtf_AngleX.getText());
    		    AngY = Double.valueOf(this.txtf_AngleX.getText());
    		    AngZ = Double.valueOf(this.txtf_AngleX.getText());
    			    			
    		    Kx = Double.valueOf(this.txtf_Kx.getText());
    		    Ky = Double.valueOf(this.txtf_Ky.getText());
    		    Kz = Double.valueOf(this.txtf_Kz.getText());
    		    Krx = Double.valueOf(this.txtf_Krx.getText());
    		    Kry = Double.valueOf(this.txtf_Kry.getText());
    		    Krz = Double.valueOf(this.txtf_Krz.getText());
   
    		    Dx = Double.valueOf(this.txtf_Dx.getText());
    		    Dy = Double.valueOf(this.txtf_Dy.getText());
    		    Dz = Double.valueOf(this.txtf_Dz.getText());
    		    Rx = Double.valueOf(this.txtf_Rx.getText());
    		    Ry = Double.valueOf(this.txtf_Ry.getText());
    		    Rz = Double.valueOf(this.txtf_Rz.getText());
    		    
    		    Msx = Double.valueOf(this.txtf_Msx.getText());
    		    Msy = Double.valueOf(this.txtf_Msy.getText());
    		    Msz = Double.valueOf(this.txtf_Msz.getText());
    		    Msrx = Double.valueOf(this.txtf_Msrx.getText());
    		    Msry = Double.valueOf(this.txtf_Msry.getText());
    		    Msrz = Double.valueOf(this.txtf_Msrz.getText());
    		    
    		    Cx = Double.valueOf(this.txtf_Cx.getText());
    		    Cy = Double.valueOf(this.txtf_Cy.getText());
    		    Cz = Double.valueOf(this.txtf_Cz.getText());
    		    Crx = Double.valueOf(this.txtf_Crx.getText());
    		    Cry = Double.valueOf(this.txtf_Cry.getText());
    		    Crz = Double.valueOf(this.txtf_Crz.getText());

        		this.option_Button = OK_OPTION;
        		this.setVisible(false);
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
    		this.option_Button = CANCEL_OPTION;
    		this.setVisible(false);
    	}  
    }  
    
//	****************************************************************************
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	new NodeAttributesDialog(null, null);
    }    
    	
//  ****************************************************************************
}
