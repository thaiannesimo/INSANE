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
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;

/**
 * A dialog to Mirror Commnad  <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 01/06/2007
 * @version 01/05/2007
 */
public class ScaleDialog extends JDialog implements ActionListener{    
        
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
    private JCheckBox chk_Uniform;
    private JTextField txtf_Sx, txtf_Sy, txtf_Sz, txtf_CoordX, txtf_CoordY, txtf_CoordZ;
    private double sfx, sfy, sfz, px, py, pz;
    
//-----------------------------------------------------------------------------
//  Construtor
//-----------------------------------------------------------------------------
    
    /** The default Constructor. */
    public ScaleDialog(JFrame owner)
    {
        super(owner, null, true);
        
        this.frame = (InsaneInterface)owner;
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
        this.setTitle(bundle.getString("dlgScale_msg1"));
        this.setDimensionComponent(this, new Dimension(240,215));
      	this.setLocationRelativeTo(frame);
      	this.setAlwaysOnTop(true);
      	this.setResizable(false);
        initialize();
    }
    
//  ****************************************************************************     
        
    /** Initializes the components of the dialog. */
    public void initialize()
    {   
        //----------------------------------------------------------------------
        // TextFields
    	Dimension dimTxtFields = new Dimension(35,25);
    	
    	txtf_Sx = new JTextField("1");
        this.setDimensionComponent(txtf_Sx, dimTxtFields);
        
    	txtf_Sy = new JTextField("1");
        this.setDimensionComponent(txtf_Sy, dimTxtFields);
        
    	txtf_Sz = new JTextField("1");
        this.setDimensionComponent(txtf_Sz, dimTxtFields);
        
    	txtf_CoordX = new JTextField("0");
        this.setDimensionComponent(txtf_CoordX, dimTxtFields);
        
    	txtf_CoordY = new JTextField("0");
        this.setDimensionComponent(txtf_CoordY, dimTxtFields);
        
    	txtf_CoordZ = new JTextField("0");
        this.setDimensionComponent(txtf_CoordZ, dimTxtFields);
        
        //----------------------------------------------------------------------
        // Labels
        
        //----------------------------------------------------------------------
        // CheckBox
        chk_Uniform = new JCheckBox();
        chk_Uniform.setPreferredSize(new Dimension(200, 25));
        chk_Uniform.setText(bundle.getString("dlgScale_msg4"));
        chk_Uniform.setSelected(false);
        chk_Uniform.addActionListener(this);        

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
        // panel ScaleFactor
        JPanel panelScaleFactor = new JPanel();
        panelScaleFactor.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgScale_msg2")));
        panelScaleFactor.setLayout(new BoxLayout(panelScaleFactor, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelScaleFactor, new Dimension(240,90));
        
        JPanel panel_ln1 = new JPanel();
        panel_ln1.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setDimensionComponent(panel_ln1, new Dimension(240,30));
        panel_ln1.add(chk_Uniform);
        
        JPanel panel_ln2 = new JPanel();
        panel_ln2.setLayout(new FlowLayout(FlowLayout.CENTER));
        this.setDimensionComponent(panel_ln2, new Dimension(240,30));
        panel_ln2.add(new JLabel("Sx="));
        panel_ln2.add(txtf_Sx);
        panel_ln2.add(new JLabel("Sy="));
        panel_ln2.add(txtf_Sy);
        panel_ln2.add(new JLabel("Sz="));
        panel_ln2.add(txtf_Sz);
        
        panelScaleFactor.add(panel_ln1);
        panelScaleFactor.add(panel_ln2);

        //----------------------------------------------------------------------
        // panel BasePoint        
        JPanel panelBasePoint = new JPanel();
        panelBasePoint.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgScale_msg3")));
        panelBasePoint.setLayout(new FlowLayout(FlowLayout.CENTER));
        this.setDimensionComponent(panelBasePoint, new Dimension(240,60));
        panelBasePoint.add(new JLabel("X="));
        panelBasePoint.add(txtf_CoordX);
        panelBasePoint.add(new JLabel("Y="));
        panelBasePoint.add(txtf_CoordY);
        panelBasePoint.add(new JLabel("Z="));
        panelBasePoint.add(txtf_CoordZ);
        
        //----------------------------------------------------------------------
        // panelNorth 
        JPanel panelNorth = new JPanel();
        panelNorth.setLayout(new BoxLayout(panelNorth, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelNorth, new Dimension(240,200));
        panelNorth.add(panelScaleFactor);
        panelNorth.add(panelBasePoint);
        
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
        
        if (e.getSource() == btn_Ok)
        {
    		try 
    		{
    			sfx = Double.valueOf(this.txtf_Sx.getText());
    			sfy = Double.valueOf(this.txtf_Sy.getText());
    			sfz = Double.valueOf(this.txtf_Sz.getText());
    			px  = Double.valueOf(this.txtf_CoordX.getText());
    			py  = Double.valueOf(this.txtf_CoordY.getText());
    			pz  = Double.valueOf(this.txtf_CoordZ.getText());
    			if (chk_Uniform.isSelected()) { sfy = sfx;  sfz = sfx; }
    			this.option_Button = OK_OPTION;
    			this.setVisible(false);
    		}
    		catch (Exception exc) 
    		{
    			String msg = bundle.getString("dlgAlertMsg2");
    			JOptionPane.showMessageDialog(this, msg,
    				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
    			txtf_Sx.requestFocus();
    		}    		
        }
        else if (e.getSource() == chk_Uniform)
        {
        	if (chk_Uniform.isSelected())
        	{
        		txtf_Sy.setText(txtf_Sx.getText());
        		txtf_Sz.setText(txtf_Sx.getText());
        		txtf_Sy.setEnabled(false);
        		txtf_Sz.setEnabled(false);
        	}
        	else
    		{ 
        		txtf_Sy.setEnabled(true);
        		txtf_Sz.setEnabled(true);
        		txtf_Sy.setText("1");
        		txtf_Sz.setText("1");
    		}
        }
        else
        {
        	this.option_Button = CANCEL_OPTION;
        	this.setVisible(false);
        }  
    }
    
//  ****************************************************************************    
	/**
	 * @return the px
	 */
	public double getPx() {
		return px;
	}

	/**
	 * @return the py
	 */
	public double getPy() {
		return py;
	}

	/**
	 * @return the pz
	 */
	public double getPz() {
		return pz;
	}

	/**
	 * @return the sfx
	 */
	public double getSfx() {
		return sfx;
	}

	/**
	 * @return the sfy
	 */
	public double getSfy() {
		return sfy;
	}

	/**
	 * @return the sfz
	 */
	public double getSfz() {
		return sfz;
	}
  
   
//  ****************************************************************************    
} //end       
        
      
         
    