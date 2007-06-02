/**
 * Criado em 14/07/2005
 * Revisado em 20/04/2007
 * @author Reginaldo Lopes Ferreira
 */

package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.ReflexionPlaneXY;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.ReflexionPlaneXZ;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.ReflexionPlaneYZ;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Transformation;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.util.IMatrix;

/**
 * A dialog to Mirror Commnad  <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 01/06/2007
 * @version 01/05/2007
 */
public class MirrorDialog0 extends JDialog implements ActionListener{    
        
//-----------------------------------------------------------------------------
// Campos
//-----------------------------------------------------------------------------

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private JButton btn_Ok, btn_Cancel;
    private int option_Button = CANCEL_OPTION;
    private Container container;
    private InsaneInterface frame;
    private ResourceBundle bundle;
    private JRadioButton rdbPlaneXY, rdbPlaneXZ, rdbPlaneYZ;
    private JRadioButton rdbAxisX, rdbAxisY, rdbAxisZ;
    private JCheckBox chk_Delete;
    private JTextField txtf_Position;
    private JLabel lbl_Position;
    private double position;
    private boolean deleteOriginal;
    private int mirrorAxis;
    private IMatrix matrixTransform;
    
//-----------------------------------------------------------------------------
//  Construtor
//-----------------------------------------------------------------------------
    
    /** The default Constructor. */
    public MirrorDialog0(JFrame owner)
    {
        super(owner, null, true);
        
        this.frame = (InsaneInterface)owner;
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
        this.setTitle(bundle.getString("dlgMirror_msg1"));
      	this.position = 0.0;
      	this.deleteOriginal = false;
      	this.mirrorAxis = 1;
      	matrixTransform = new IMatrix(4,4);
        this.setDimensionComponent(this, new Dimension(240,270));
      	this.setLocationRelativeTo(frame);
      	this.setAlwaysOnTop(true);
        initialize();
    }
    
//  ****************************************************************************     
        
    /** Initializes the components of the dialog. */
    public void initialize()
    {   
        //----------------------------------------------------------------------
        // TextFields
    	Dimension dimTxtFields = new Dimension(40,25);
    	
    	txtf_Position = new JTextField("0");
        this.setDimensionComponent(txtf_Position, dimTxtFields);
        
        //----------------------------------------------------------------------
        // Labels
        
        lbl_Position = new JLabel(bundle.getString("dlgMirror_msg2") + "Y");
        this.setDimensionComponent(lbl_Position, new Dimension(160,25));
        
        //----------------------------------------------------------------------
        // CheckBox
        chk_Delete = new JCheckBox();
        chk_Delete.setPreferredSize(new Dimension(200, 25));
        chk_Delete.setText(bundle.getString("dlgMirror_msg3"));
        chk_Delete.setSelected(false);
        chk_Delete.addActionListener(this);
        
        
        //----------------------------------------------------------------------
        // Radio Buttons
    	Dimension dimRadioBtn = new Dimension(60,25);
    	
        rdbPlaneXY = new JRadioButton();
        this.setDimensionComponent(rdbPlaneXY, dimRadioBtn);
        rdbPlaneXY.setText("XY");
        rdbPlaneXY.setSelected(true);
        rdbPlaneXY.addActionListener(this);
        
        rdbPlaneXZ = new JRadioButton();
        this.setDimensionComponent(rdbPlaneXZ, dimRadioBtn);
        rdbPlaneXZ.setText("XZ");
        rdbPlaneXZ.setSelected(false);
        rdbPlaneXZ.addActionListener(this);
        
        rdbPlaneYZ = new JRadioButton();
        this.setDimensionComponent(rdbPlaneXZ, dimRadioBtn);
        rdbPlaneYZ.setText("YZ");
        rdbPlaneYZ.setSelected(false);
        rdbPlaneYZ.addActionListener(this);
        
        // >>>> Remover depois <<<<
        rdbPlaneXZ.setEnabled(false);
        rdbPlaneYZ.setEnabled(false);
        
        ButtonGroup radioGroup1 = new ButtonGroup();
        radioGroup1.add(rdbPlaneXY);
        radioGroup1.add(rdbPlaneXZ);
        radioGroup1.add(rdbPlaneYZ);
        
        //---------------------------------------------
        
        rdbAxisX = new JRadioButton();
        this.setDimensionComponent(rdbAxisX, dimRadioBtn);
        rdbAxisX.setText("X-X");
        rdbAxisX.setSelected(true);
        rdbAxisX.addActionListener(this);
        
        rdbAxisY = new JRadioButton();
        this.setDimensionComponent(rdbAxisY, dimRadioBtn);
        rdbAxisY.setText("Y-Y");
        rdbAxisY.setSelected(true);
        rdbAxisY.addActionListener(this);
        
        rdbAxisZ = new JRadioButton();
        this.setDimensionComponent(rdbAxisZ, dimRadioBtn);
        rdbAxisZ.setText("Z-Z");
        rdbAxisZ.setSelected(true);
        rdbAxisZ.addActionListener(this);
        
        // >>>> Remover depois <<<<
        rdbAxisZ.setEnabled(false);
        
        ButtonGroup radioGroup2 = new ButtonGroup();
        radioGroup2.add(rdbAxisX);
        radioGroup2.add(rdbAxisY);
        radioGroup2.add(rdbAxisZ);


        //----------------------------------------------------------------------
        // Buttons
        Dimension dimButtons = new Dimension(85,25);
        
        btn_Ok = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btn_Ok, dimButtons);
        btn_Ok.addActionListener(this);

        btn_Cancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btn_Cancel, dimButtons);
        btn_Cancel.addActionListener(this);
        getRootPane().setDefaultButton(btn_Cancel);
        
        
        //----------------------------------------------------------------------
        // panelRadioGroup1
        JPanel panelRadioGroup1 = new JPanel();
        panelRadioGroup1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMirror_msg4")));
        panelRadioGroup1.setLayout(new FlowLayout(FlowLayout.CENTER));
        this.setDimensionComponent(panelRadioGroup1, new Dimension(240,55));
        panelRadioGroup1.add(rdbPlaneXY);
        panelRadioGroup1.add(rdbPlaneXZ);
        panelRadioGroup1.add(rdbPlaneYZ);
        
        
        //----------------------------------------------------------------------
        // panelRadioGroup2        
        JPanel panelRadioGroup2 = new JPanel();
        panelRadioGroup2.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMirror_msg5")));
        panelRadioGroup2.setLayout(new FlowLayout(FlowLayout.CENTER));
        this.setDimensionComponent(panelRadioGroup2, new Dimension(240,55));
        panelRadioGroup2.add(rdbAxisX);
        panelRadioGroup2.add(rdbAxisY);
        panelRadioGroup2.add(rdbAxisZ);
        
        
        //----------------------------------------------------------------------
        // panelFeatures        
        JPanel panelFeatures = new JPanel();
        panelFeatures.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMirror_msg6")));
        panelFeatures.setLayout(new BoxLayout(panelFeatures, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelFeatures, new Dimension(240,90));
        
        JPanel panelFeatures_ln1 = new JPanel();; 
        panelFeatures_ln1.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setDimensionComponent(panelFeatures_ln1, new Dimension(240,30));
        panelFeatures_ln1.add(lbl_Position);
        panelFeatures_ln1.add(txtf_Position); 
        
        JPanel panelFeatures_ln2 = new JPanel();; 
        panelFeatures_ln2.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setDimensionComponent(panelFeatures_ln2, new Dimension(240,30));
        panelFeatures_ln2.add(chk_Delete);
        
        panelFeatures.add(panelFeatures_ln1);
        panelFeatures.add(panelFeatures_ln2);
        
        
        //----------------------------------------------------------------------
        // panelNorth 
        JPanel panelNorth = new JPanel();
        panelNorth.setLayout(new BoxLayout(panelNorth, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelNorth, new Dimension(240,170));
        panelNorth.add(panelRadioGroup1);
        panelNorth.add(panelRadioGroup2);
        panelNorth.add(panelFeatures);

        //----------------------------------------------------------------------
        // panelButtons 
        JPanel panelButtons = new JPanel();
		FlowLayout layout = new FlowLayout(FlowLayout.CENTER);
		layout.setHgap(20);
        panelButtons.setLayout(layout);
        this.setDimensionComponent(panelButtons, new Dimension(240,35));
        panelButtons.add(btn_Ok);
        panelButtons.add(btn_Cancel);
        
        
        //----------------------------------------------------------------------
        // The Container
        container = getContentPane();
        container.setLayout(new BorderLayout());
        container.add(BorderLayout.CENTER, panelNorth);
        container.add(BorderLayout.SOUTH,  panelButtons);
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
    		try 
    		{
    			position = Double.valueOf(this.txtf_Position.getText());
    			this.setTranformations();
    			this.option_Button = OK_OPTION;
    			this.setVisible(false);
    		}
    		catch (Exception exc) 
    		{
    			String msg = bundle.getString("dlgAlertMsg7");
    			JOptionPane.showMessageDialog(this, msg,
    				bundle.getString("dlgAlertMsg"), JOptionPane.INFORMATION_MESSAGE);
    			txtf_Position.requestFocus();
    		}    		
        }
        else if (e.getSource() == rdbPlaneXY)
        {
        	this.rdbAxisX.setEnabled(true);
        	this.rdbAxisY.setEnabled(true);
        	this.rdbAxisZ.setEnabled(false);
        	this.rdbAxisX.setSelected(true);

        }
        else if (e.getSource() == rdbPlaneXZ)
        {
        	this.rdbAxisX.setEnabled(true);
        	this.rdbAxisY.setEnabled(false);
        	this.rdbAxisZ.setEnabled(true);
        	this.rdbAxisX.setSelected(true);
        }
        else if (e.getSource() == rdbPlaneYZ)
        {
        	this.rdbAxisX.setEnabled(false);
        	this.rdbAxisY.setEnabled(true);
        	this.rdbAxisZ.setEnabled(true);
        	this.rdbAxisY.setSelected(true);
        }
        else if (e.getSource() == rdbAxisX)
        {
        	this.mirrorAxis = 1;
        	this.getAxisReference();
        	lbl_Position.setText(bundle.getString("dlgMirror_msg2") + getAxisReference());
        }
        else if (e.getSource() == rdbAxisY)
        {
        	this.mirrorAxis = 2;
        	this.getAxisReference();
        	lbl_Position.setText(bundle.getString("dlgMirror_msg2") + getAxisReference());
        }
        else if (e.getSource() == rdbAxisZ)
        {
        	this.mirrorAxis = 3;
        	this.getAxisReference();
        	lbl_Position.setText(bundle.getString("dlgMirror_msg2") + getAxisReference());
        }
        else if (e.getSource() == chk_Delete)
        {
        	if (chk_Delete.isSelected())
        		{ this.deleteOriginal = true; }
        	else
        		{ this.deleteOriginal = false; }
        }
        else
        {
        	this.option_Button = CANCEL_OPTION;
        	this.setVisible(false);
        }  
    }
    
//  ****************************************************************************
    
    /** Sets the transformation matrix to refletion. */
    public void setTranformations()
    {
    	Transformation reflexion = null;
    	Translation translation = null;
   
    	Double T = 2 * position;

    	if (this.rdbPlaneXY.isSelected()) // the Z coordinates wiil be inverted.
    	{
    		reflexion = new ReflexionPlaneXY();
    		translation = new Translation(T,T,0);
    	}
    	if (this.rdbPlaneXZ.isSelected()) // the Y coordinates wiil be inverted.
    	{
    		reflexion = new ReflexionPlaneXZ();
    		translation = new Translation(T,0,T);
    	}
    	if (this.rdbPlaneYZ.isSelected()) // the X coordinates wiil be inverted.
    	{
    		reflexion = new ReflexionPlaneYZ();
    		translation = new Translation(0,T,T);
    	}   
    	
		IMatrix matReflexion = reflexion.getMatrix();
		IMatrix matTranslation = translation.getMatrix();

		matrixTransform.mul(matReflexion,matTranslation);
    }
    
//	****************************************************************************
    
    /** Returns the the matrix of the transformation. */
    public IMatrix getMatrixTransform()
    {
    	return this.matrixTransform;
    }
    
//	****************************************************************************
    
    private String getAxisReference()
    {
    	String txt_axis = "";
    	if (rdbPlaneXY.isSelected() && rdbAxisX.isSelected()) { txt_axis = "Y"; }
    	if (rdbPlaneXY.isSelected() && rdbAxisY.isSelected()) { txt_axis = "X"; }
    	
    	if (rdbPlaneXZ.isSelected() && rdbAxisX.isSelected()) { txt_axis = "Z"; }
    	if (rdbPlaneXZ.isSelected() && rdbAxisZ.isSelected()) { txt_axis = "X"; }
    	
    	if (rdbPlaneYZ.isSelected() && rdbAxisY.isSelected()) { txt_axis = "Z"; }
    	if (rdbPlaneYZ.isSelected() && rdbAxisZ.isSelected()) { txt_axis = "Y"; }
    	
    	return txt_axis;
    }
    
//	****************************************************************************    
    
    /** Returns the mirrorAxis. */
	public int getMirrorAxis()
	{
		return mirrorAxis;
	} 
    
//	****************************************************************************     
    
    /** Returns the relative position of the mirror. */
    public double getPosition()
    {
		return position;
	}
    
//	****************************************************************************  
	/** Return the delete original option. */
    public boolean isDeleteOriginal()
    {
		return deleteOriginal;
	}   
    
//	****************************************************************************
    
	/** The main method to test this dialog. */
    public static void main(String[] args)
    {
    	MirrorDialog0 dlg = new MirrorDialog0(null);
    	dlg.setVisible(true);
    }

//  ****************************************************************************    
} //end       
        
      
         
    