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
public class DrawCircleDialog extends JDialog implements ActionListener{    
        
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
    private JTextField txtf_Radius;
    private JLabel lbl_Radius;
    private double radius;
    
//-----------------------------------------------------------------------------
//  Construtor
//-----------------------------------------------------------------------------
    
    /** The default Constructor. */
    public DrawCircleDialog(JFrame owner)
    {
        super(owner, null, true);
        
        this.frame = (InsaneInterface)owner;
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
        this.setTitle(bundle.getString("dlgCircle_msg1"));
        this.setDimensionComponent(this, new Dimension(240,130));
      	this.setLocationRelativeTo(frame);
      	this.setAlwaysOnTop(true);
      	this.setResizable(false);
        initialize();
        this.setVisible(true);
    }
    
//  ****************************************************************************     
        
    /** Initializes the components of the dialog. */
    public void initialize()
    {   
        //----------------------------------------------------------------------
        // TextFields
    	Dimension dimTxtFields = new Dimension(35,25);
    	
    	txtf_Radius = new JTextField("1.0");
        this.setDimensionComponent(txtf_Radius, dimTxtFields);

        //----------------------------------------------------------------------
        // Labels
        lbl_Radius = new JLabel(bundle.getString("dlgCircle_msg2"));
        this.setDimensionComponent(lbl_Radius, new Dimension(50,25));
                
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
        // panel Radius
        JPanel panelDimCircle = new JPanel();
        panelDimCircle.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgCircle_msg3")));
        panelDimCircle.setLayout(new BoxLayout(panelDimCircle, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelDimCircle, new Dimension(240,45));
        
        JPanel panel_ln1 = new JPanel();
        panel_ln1.setLayout(new FlowLayout(FlowLayout.CENTER));
        this.setDimensionComponent(panel_ln1, new Dimension(240,30));
        panel_ln1.add(lbl_Radius);
        panel_ln1.add(txtf_Radius);

        panelDimCircle.add(panel_ln1);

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
        container.add(BorderLayout.CENTER, panelDimCircle);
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

    /** The actionPerformed method. */
    public void actionPerformed(ActionEvent e) {
        
        if (e.getSource() == btn_Ok)
        {
    		try 
    		{
    			radius = Double.valueOf(this.txtf_Radius.getText());
    			this.option_Button = OK_OPTION;
    			this.setVisible(false);
    		}
    		catch (Exception exc) 
    		{
    			String msg = bundle.getString("dlgAlertMsg2");
    			JOptionPane.showMessageDialog(this, msg,
    				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
    			txtf_Radius.requestFocus();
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
	 * @return the radius
	 */
	public double getRadius() {
		return radius;
	}
	
//	****************************************************************************
	
	/** Return the button (Ok or Cancel) that was pressed. */
    public int getOptionButton()
    {
    	return this.option_Button;
    }		


 
//  ****************************************************************************    
} //end       
        
      
         
    