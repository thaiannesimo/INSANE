package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;

/** A dialog to read a cross section name. <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/09/2007
 * @version 04/10/2007
 */
public class MaterialNameDialog extends JDialog implements ActionListener{    
        
//-----------------------------------------------------------------------------
// Fields
//-----------------------------------------------------------------------------

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private JButton btn_Ok, btn_Cancel;
    private boolean existName;
    private int option_Button = CANCEL_OPTION;
    private JTextField txtf_Name;
    private Container container;
    private ResourceBundle bundle;
    private String[] materialNames;
    private String currentMatMedia;
    
//-----------------------------------------------------------------------------
// Constructor
//-----------------------------------------------------------------------------
    
	/** The default Constructor. */
    public MaterialNameDialog(InsaneInterface frame, JDialog dlg, 
    		                  String[] materialNames, String matType)
    {
        super(dlg, null, true);
        this.materialNames = materialNames;
        this.currentMatMedia = matType;
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
        this.setTitle(bundle.getString("dlgMaterial_msg8"));
        initialize();
        this.setDimensionComponent(this, new Dimension(290,100));
      	this.setLocationRelativeTo(dlg);
      	this.setVisible(true);
    }
    
//  ****************************************************************************     
        
    /** Initializes the components of the dialog. */
    public void initialize()
    {   
        Dimension dimPanel 		= new Dimension(290,35);
        Dimension dimButtons 	= new Dimension(85,25);
        Dimension dimTxtFields 	= new Dimension(200,20);
        Dimension dimLabels 	= new Dimension(50,20);
        
        //----------------------------------------------------------------------
        // Labels
        JLabel lblName = new JLabel(bundle.getString("dlgMaterial_msg9"));
        this.setDimensionComponent(lblName, dimLabels);
        
        //----------------------------------------------------------------------
        // TextFields
        int next = (materialNames.length + 1);
        txtf_Name = new JTextField("M" + next + "-" + currentMatMedia);
        this.setDimensionComponent(txtf_Name, dimTxtFields);
        
        //----------------------------------------------------------------------
        // Buttons
        btn_Ok = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btn_Ok, dimButtons);
        btn_Ok.addActionListener(this);

        btn_Cancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btn_Cancel, dimButtons);
        btn_Cancel.addActionListener(this);
        getRootPane().setDefaultButton(btn_Cancel);
        
        //----------------------------------------------------------------------
        // Panels
        JPanel panel1 = new JPanel();
        panel1.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setDimensionComponent(panel1, dimPanel);
        panel1.add(lblName);
        panel1.add(txtf_Name);

        JPanel panelButtons = new JPanel();
        panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15 , 0));
        this.setDimensionComponent(panelButtons, dimPanel);
        panelButtons.add(btn_Ok);
        panelButtons.add(btn_Cancel);
        
        //----------------------------------------------------------------------
        // The Container
        container = getContentPane();
        container.setLayout(new BorderLayout());
        container.add(BorderLayout.CENTER, panel1);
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
    
  	/** Returns the name. */
    public String getName()
    {
    	return this.txtf_Name.getText();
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
        	if (nameExist() == false)
        	{
    			this.setVisible(false);
    			this.option_Button = OK_OPTION;	
        	}
        	else
        		this.setVisible(true);
        }
        else
        {
        	this.setVisible(false);
        	this.option_Button = CANCEL_OPTION;
        }  
    }
    
    
//  **************************************************************************** 
    
    /** Verify if the name of the model already exist. */
    private boolean nameExist()
    {
    	this.existName = false;
    	
    	if (materialNames.length != 0)
    	{
    		for (int i=0; i<materialNames.length; i++)
    		{
    			String name = materialNames[i];
    			
    			if ( name.equalsIgnoreCase(txtf_Name.getText()) )
    			{
    				
    				String message = bundle.getString("dlgMaterial_msg10");
    				JOptionPane.showMessageDialog(this, message, 
    						bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
    				existName = true;
    			}
    		}// end for
    	}
    	return this.existName;

    }
    
//  ****************************************************************************    
} //end       
        
      
         
    