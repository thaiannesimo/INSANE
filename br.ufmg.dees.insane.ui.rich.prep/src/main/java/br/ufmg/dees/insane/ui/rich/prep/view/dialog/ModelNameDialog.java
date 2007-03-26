/**
 * Modificado em 14/07/2005
 * @author Reginaldo Lopes Ferreira
 */

package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.BorderLayout;
import java.awt.Container;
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

import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;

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
   
    private JButton btn_Ok, btn_Cancel;
    private boolean existModel;
    private int option_Button = CANCEL_OPTION;
    private JTextField txtf_Model, txtf_View;
    private Container tela;
    private DesktopPrep desktop;
    
  
//-----------------------------------------------------------------------------
//Construtor
//-----------------------------------------------------------------------------
    public ModelNameDialog(JFrame owner)
    {
        super(owner, "New  Model", true);
        
        this.desktop = (DesktopPrep)owner;
        tela = getContentPane();

        BorderLayout layout = new BorderLayout();
        tela.setLayout(layout);
        
        JLabel lblModel = new JLabel("Model  name ");
        JLabel lblView  = new JLabel("View   name  ");
        
        int n_mdl = desktop.getModelList().size() + 1;
        txtf_Model = new JTextField("Model "+n_mdl,15);
        txtf_View = new JTextField("XY",15);
        
        // Button
        btn_Ok = new JButton("Ok");
        btn_Ok.addActionListener(this);

        btn_Cancel = new JButton("Cancel");
        btn_Cancel.addActionListener(this);
        
        getRootPane().setDefaultButton(btn_Cancel);
        
        // Panels
        JPanel panel1 = new JPanel();
        panel1.setLayout(new FlowLayout(FlowLayout.LEFT));
        panel1.add(lblModel);
        panel1.add(txtf_Model);
        
        JPanel panel2 = new JPanel();
        panel2.setLayout(new FlowLayout(FlowLayout.LEFT));
        panel2.add(lblView);
        panel2.add(txtf_View);
        
        JPanel mainPanel = new JPanel(); 
        //String titulo = "Dados do modelo:";
        Border borda = BorderFactory.createTitledBorder(
        		       BorderFactory.createEtchedBorder());
        mainPanel.setBorder(borda);
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(panel1, BorderLayout.NORTH);
        mainPanel.add(panel2, BorderLayout.SOUTH);
        
        JPanel inferior = new JPanel();
        inferior.setLayout(new FlowLayout(FlowLayout.CENTER));
        inferior.add(btn_Ok);
        inferior.add(btn_Cancel);
          
        tela.add(BorderLayout.CENTER, mainPanel);
        tela.add(BorderLayout.SOUTH,  inferior);
          
      	setSize(275, 140);
        setLocationRelativeTo(null);
        setVisible(true);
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
    }// fim do método actionPerformed
    
    
//  **************************************************************************** 
    
    private boolean modelNameExist()
    {
    	this.existModel = false;
    	ArrayList lista = desktop.getModelList();
    	
    	if (lista.size() != 0)
    	{
    		for (int i=0; i<lista.size(); i++)
    		{
    			GeoPrepModel mdl = (GeoPrepModel)desktop.getModelList().get(i);
    			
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
        
      
         
    