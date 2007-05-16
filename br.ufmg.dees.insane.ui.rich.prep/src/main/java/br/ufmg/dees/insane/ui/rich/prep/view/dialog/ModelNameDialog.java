/**
 * Criado em 14/07/2005
 * Revisado em 20/04/2007
 * @author Reginaldo Lopes Ferreira
 */

package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.Border;

import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.ModelList;

/**
 * A dialog to read the model and view name <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since november 2006
 */
public class ModelNameDialog extends JDialog implements ActionListener{    
        
//-----------------------------------------------------------------------------
// Campos
//-----------------------------------------------------------------------------

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    
    private static Dimension dimDialog  	= new Dimension(285,140);
    private static Dimension dimPanel 		= new Dimension(285,30);
    private static Dimension dimButtons 	= new Dimension(75,25);
    private static Dimension dimLabels 		= new Dimension(80,20);
    private static Dimension dimTxtFields 	= new Dimension(30,20);
   
    private JButton btn_Ok, btn_Cancel;
    private boolean existModel;
    private int option_Button = CANCEL_OPTION;
    private JTextField txtf_Model, txtf_View;
    private Container container;
    private Interface desktop;
    
//-----------------------------------------------------------------------------
//Construtor
//-----------------------------------------------------------------------------
    
    public ModelNameDialog(JFrame owner)
    {
        super(owner, "New  Model", true);
        this.desktop = (Interface)owner;
        initialize();
        this.setSize(dimDialog);
		this.setMinimumSize(dimDialog);
		this.setMaximumSize(dimDialog);
        this.setPreferredSize(dimDialog);
      	this.setLocationRelativeTo(null);
      	this.setVisible(true);
    }
    
//  ****************************************************************************     
        
    /** Initializes the components of the dialog. */
    public void initialize()
    {   
        int n_mdl = ModelList.modelList.size() + 1;
        
        //----------------------------------------------------------------------
        // TextFields
        txtf_Model = new JTextField("Model "+n_mdl,15);
        txtf_Model.setSize(dimTxtFields);
        txtf_Model.setMinimumSize(dimTxtFields);
        txtf_Model.setMaximumSize(dimTxtFields);
        txtf_Model.setPreferredSize(dimTxtFields);
       
        txtf_View = new JTextField("V1",15);
        txtf_View.setSize(dimTxtFields);
        txtf_View.setMinimumSize(dimTxtFields);
        txtf_View.setMaximumSize(dimTxtFields);
        txtf_View.setPreferredSize(dimTxtFields);
        
        //----------------------------------------------------------------------
        // Labels
        JLabel lblModel = new JLabel("Model  name ");
        lblModel.setSize(dimLabels);
        lblModel.setMinimumSize(dimLabels);
        lblModel.setMaximumSize(dimLabels);
        lblModel.setPreferredSize(dimLabels);
        
        JLabel lblView  = new JLabel("View   name  ");
        lblView.setMinimumSize(dimLabels);
        lblView.setPreferredSize(dimLabels);
        
        //----------------------------------------------------------------------
        // Buttons
        btn_Ok = new JButton("Ok");
        btn_Ok.setPreferredSize(dimButtons);
        btn_Ok.addActionListener(this);

        btn_Cancel = new JButton("Cancel");
        btn_Cancel.setPreferredSize(dimButtons);
        btn_Cancel.addActionListener(this);
        getRootPane().setDefaultButton(btn_Cancel);
        
        //----------------------------------------------------------------------
        // Panels
        JPanel panel1 = new JPanel();
        panel1.setLayout(new FlowLayout(FlowLayout.LEFT));
        panel1.setSize(dimPanel);
        panel1.setMinimumSize(dimPanel);
        panel1.setMaximumSize(dimPanel);
        panel1.setPreferredSize(dimPanel);
        panel1.add(lblModel);
        panel1.add(txtf_Model);
        
        JPanel panel2 = new JPanel();
        panel2.setLayout(new FlowLayout(FlowLayout.LEFT));
        panel2.setSize(new Dimension(dimPanel));
        panel2.setMinimumSize(new Dimension(dimPanel));
        panel2.setMaximumSize(new Dimension(dimPanel));
        panel2.setPreferredSize(new Dimension(dimPanel));
        panel2.add(lblView);
        panel2.add(txtf_View);
        
        JPanel panelMain = new JPanel(); 
        Border borda = BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder());
        panelMain.setBorder(borda);
        panelMain.setLayout(new BorderLayout());
        panelMain.add(panel1, BorderLayout.NORTH);
        panelMain.add(panel2, BorderLayout.SOUTH);
        
        JPanel panelButtons = new JPanel();
        panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER));
        panelButtons.add(btn_Ok);
        panelButtons.add(btn_Cancel);
        
        
        // The Container
        container = getContentPane();
        container.setLayout(new BorderLayout());
        container.add(BorderLayout.CENTER, panelMain);
        container.add(BorderLayout.SOUTH,  panelButtons);
    }
    
//  ****************************************************************************
    
    public String getModelName()
    {
    	return this.txtf_Model.getText();
    }
    
//  ****************************************************************************
    
    public String getViewName()
    {
    	return this.txtf_View.getText();
    }    
    
//  ****************************************************************************
    
    public int getOptionButton()
    {
    	return this.option_Button;
    }     

//  ****************************************************************************

    public void actionPerformed(ActionEvent e) {
        
        if(e.getSource() == btn_Ok)
        {
        	if (modelNameExist() == false)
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
    }// fim do m�todo actionPerformed
    
    
//  **************************************************************************** 
    
    private boolean modelNameExist()
    {
    	this.existModel = false;
    	ArrayList lista = ModelList.modelList;
    	
    	if (lista.size() != 0)
    	{
    		for (int i=0; i<lista.size(); i++)
    		{
    			GeoPrepModel mdl = ModelList.modelList.get(i);
    			
    			if ( mdl.getName().equalsIgnoreCase(txtf_Model.getText()) )
    			{
    				String message = "A model with this name already exist !";
    				JOptionPane.showMessageDialog(desktop, message, "Information", 
						                     JOptionPane.INFORMATION_MESSAGE);
    				existModel = true;
    			}
    		}// end for
    	}
    	return this.existModel;

    }// end modelNameExist()
    
  
//  ****************************************************************************    
} //end       
        
      
         
    