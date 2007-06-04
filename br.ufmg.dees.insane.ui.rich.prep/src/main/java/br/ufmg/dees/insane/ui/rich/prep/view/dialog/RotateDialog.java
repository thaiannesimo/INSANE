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
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Transformation;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.util.IMatrix;

/**
 * A dialog to Mirror Commnad  <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 01/06/2007
 * @version 01/05/2007
 */
public class RotateDialog extends JDialog implements ActionListener{    
        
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
    private JRadioButton rdbAxisX, rdbAxisY, rdbAxisZ;
    private JCheckBox chk_Delete;
    private JTextField txtf_Axis1, txtf_Axis2, txtf_Angle;
    private JLabel lbl_Axis1, lbl_Axis2, lbl_Angle;
    private double coord1, coord2, angle;
    private boolean deleteOriginal;
    private IMatrix matrixTransform;
    
//-----------------------------------------------------------------------------
//  Construtor
//-----------------------------------------------------------------------------
    
    /** The default Constructor. */
    public RotateDialog(JFrame owner)
    {
        super(owner, null, true);
        
        this.frame = (InsaneInterface)owner;
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
        this.setTitle(bundle.getString("dlgRotate_msg1"));
      	this.coord1 = 0.0;
      	this.coord2 = 0.0;
      	this.angle = 0.0;
      	this.deleteOriginal = false;
      	matrixTransform = new IMatrix(4,4);
        this.setDimensionComponent(this, new Dimension(240,245));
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
    	Dimension dimTxtFields = new Dimension(35,25);
    	
    	txtf_Axis1 = new JTextField("0");
        this.setDimensionComponent(txtf_Axis1, dimTxtFields);
        
    	txtf_Axis2 = new JTextField("0");
        this.setDimensionComponent(txtf_Axis2, dimTxtFields);
        
    	txtf_Angle = new JTextField("90");
        this.setDimensionComponent(txtf_Angle, dimTxtFields);
        
        //----------------------------------------------------------------------
        // Labels
        
        lbl_Axis1 = new JLabel("X= ");
        this.setDimensionComponent(lbl_Axis1, new Dimension(30,25));
        
        lbl_Axis2 = new JLabel("Y= ");
        this.setDimensionComponent(lbl_Axis2, new Dimension(30,25));
        
        lbl_Angle = new JLabel(bundle.getString("dlgRotate_msg2"));
        this.setDimensionComponent(lbl_Angle, new Dimension(130,25));
        
        //----------------------------------------------------------------------
        // CheckBox
        chk_Delete = new JCheckBox();
        chk_Delete.setPreferredSize(new Dimension(200, 25));
        chk_Delete.setText(bundle.getString("dlgRotate_msg3"));
        chk_Delete.setSelected(false);
        chk_Delete.addActionListener(this);
        
        
        //----------------------------------------------------------------------
        // Radio Buttons
    	Dimension dimRadioBtn = new Dimension(65,25);
    	
        rdbAxisX = new JRadioButton();
        this.setDimensionComponent(rdbAxisX, dimRadioBtn);
        rdbAxisX.setText("X");
        rdbAxisX.setSelected(false);
        rdbAxisX.addActionListener(this);
        
        rdbAxisY = new JRadioButton();
        this.setDimensionComponent(rdbAxisY, dimRadioBtn);
        rdbAxisY.setText("Y");
        rdbAxisY.setSelected(false);
        rdbAxisY.addActionListener(this);
        
        rdbAxisZ = new JRadioButton();
        this.setDimensionComponent(rdbAxisY, dimRadioBtn);
        rdbAxisZ.setText("Z");
        rdbAxisZ.setSelected(true);
        rdbAxisZ.addActionListener(this);
        
        ButtonGroup radioGroup1 = new ButtonGroup();
        radioGroup1.add(rdbAxisX);
        radioGroup1.add(rdbAxisY);
        radioGroup1.add(rdbAxisZ);
        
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
        panelRadioGroup1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgRotate_msg4")));
        panelRadioGroup1.setLayout(new FlowLayout(FlowLayout.CENTER));
        this.setDimensionComponent(panelRadioGroup1, new Dimension(240,55));
        panelRadioGroup1.add(rdbAxisX);
        panelRadioGroup1.add(rdbAxisY);
        panelRadioGroup1.add(rdbAxisZ);
        
        //----------------------------------------------------------------------
        // panelFeatures        
        JPanel panelFeatures = new JPanel();
        panelFeatures.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgRotate_msg5")));
        panelFeatures.setLayout(new BoxLayout(panelFeatures, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelFeatures, new Dimension(240,120));
        
        JPanel panelFeatures_ln1 = new JPanel(); 
        panelFeatures_ln1.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setDimensionComponent(panelFeatures_ln1, new Dimension(240,30));
        panelFeatures_ln1.add(lbl_Axis1);
        panelFeatures_ln1.add(txtf_Axis1); 
        panelFeatures_ln1.add(lbl_Axis2);
        panelFeatures_ln1.add(txtf_Axis2);
        
        JPanel panelFeatures_ln2 = new JPanel();; 
        panelFeatures_ln2.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setDimensionComponent(panelFeatures_ln2, new Dimension(240,30));
        panelFeatures_ln2.add(lbl_Angle);
        panelFeatures_ln2.add(txtf_Angle);
        
        JPanel panelFeatures_ln3 = new JPanel();; 
        panelFeatures_ln3.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setDimensionComponent(panelFeatures_ln3, new Dimension(240,30));
        panelFeatures_ln3.add(chk_Delete);
        
        panelFeatures.add(panelFeatures_ln1);
        panelFeatures.add(panelFeatures_ln2);
        panelFeatures.add(panelFeatures_ln3);
        
        
        //----------------------------------------------------------------------
        // panelNorth 
        JPanel panelNorth = new JPanel();
        panelNorth.setLayout(new BoxLayout(panelNorth, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelNorth, new Dimension(240,170));
        panelNorth.add(panelRadioGroup1);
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
    			coord1 = Double.valueOf(this.txtf_Axis1.getText());
    			coord2 = Double.valueOf(this.txtf_Axis2.getText());
    			angle  = Double.valueOf(this.txtf_Angle.getText());
    			this.setTranformations();
    			this.option_Button = OK_OPTION;
    			this.setVisible(false);
    		}
    		catch (Exception exc) 
    		{
    			String msg = bundle.getString("dlgAlertMsg6");
    			JOptionPane.showMessageDialog(this, msg,
    				bundle.getString("dlgAlertMsg"), JOptionPane.INFORMATION_MESSAGE);
    			txtf_Axis1.requestFocus();
    		}    		
        }
        else if (e.getSource() == rdbAxisX)
        {
        	lbl_Axis1.setText("Y =");
        	lbl_Axis2.setText("Z =");
        }
        else if (e.getSource() == rdbAxisY)
        {
        	lbl_Axis1.setText("X =");
        	lbl_Axis2.setText("Z =");
        }
        else if (e.getSource() == rdbAxisZ)
        {
        	lbl_Axis1.setText("X =");
        	lbl_Axis2.setText("Y =");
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
    	Transformation rotation = null;
    	Translation translation1 = null;
    	Translation translation2 = null;
    	IMatrix matResult1 = new IMatrix(4,4);
   
    	Double T1 = coord1;
    	Double T2 = coord2;

    	if (this.rdbAxisX.isSelected()) // rotation about X.
    	{
    		translation1 = new Translation(0,-T1,-T2);
    		rotation = new RotationInX(angle);
    		translation2 = new Translation(0,T1,T2);
    	}
    	if (this.rdbAxisY.isSelected()) // rotation about Y.
    	{
    		translation1 = new Translation(-T1,0,-T2);
    		rotation = new RotationInY(angle);
    		translation2 = new Translation(T1,0,T2);
    	}
    	if (this.rdbAxisZ.isSelected()) // rotation about Z.
    	{
    		translation1 = new Translation(-T1,-T2,0);
    		rotation = new RotationInZ(angle);
    		translation2 = new Translation(T1,T2,0);
    	}   
    	
    	IMatrix matTranslation1 = translation1.getMatrix();
		IMatrix matRotation = rotation.getMatrix();
		IMatrix matTranslation2 = translation2.getMatrix();

		matResult1.mul(matTranslation1, matRotation);
		matrixTransform.mul(matResult1, matTranslation2);
    }
    
//	****************************************************************************
    
    /** Returns the the matrix of the transformation. */
    public IMatrix getMatrixTransform()
    {
    	return this.matrixTransform;
    }
    
//	****************************************************************************  
	/** Return the delete original option. */
    public boolean isDeleteOriginal()
    {
		return deleteOriginal;
	}   
   
//  ****************************************************************************    
} //end       
        
      
         
    