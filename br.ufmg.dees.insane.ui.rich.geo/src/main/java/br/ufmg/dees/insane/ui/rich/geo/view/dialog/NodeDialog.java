package br.ufmg.dees.insane.ui.rich.geo.view.dialog;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.command.AddPointDialogCommand;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since november 2006
 * @version 09/05/2007
 */ 
public class NodeDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	private JTextField txtf_x, txtf_y, txtf_z;
	private JLabel lbl_lastP;
    private JButton btn_add, btn_Close;
    private Container container;
    private double x,y,z;
    private InternalInterfaceGeo intFrame;

//	****************************************************************************  	
    public NodeDialog(InternalInterface parent)
	{
    	this.intFrame = (InternalInterfaceGeo)parent;
    	
    	// labels 
        lbl_lastP     = new JLabel("Last (. , . , .)");
    	JLabel lbl_x  = new JLabel("Coord. X: ");
    	JLabel lbl_y  = new JLabel("Coord. Y: ");
    	JLabel lbl_z  = new JLabel("Coord. Z: ");
    	
    	
        // Textfiels
        txtf_x  = new JTextField("",6);
        txtf_y  = new JTextField("",6);
        txtf_z  = new JTextField("",6);

        
        // Buttons
        btn_add = new JButton("Add");
        btn_add.addActionListener(this);
        
        btn_Close = new JButton("Close");
        btn_Close.addActionListener(this);
        getRootPane().setDefaultButton(btn_add);

        
        // Central Panel
        JPanel central1 = new JPanel();
        central1.setLayout(new FlowLayout(FlowLayout.RIGHT));
        central1.add(lbl_x);
        central1.add(txtf_x);
        
        JPanel central2 = new JPanel();
        central2.setLayout(new FlowLayout(FlowLayout.RIGHT));
        central2.add(lbl_y);
        central2.add(txtf_y);
        
        JPanel central3 = new JPanel();
        central3.setLayout(new FlowLayout(FlowLayout.RIGHT));
        central3.add(lbl_z);
        central3.add(txtf_z);
        
        JPanel central4 = new JPanel();
        central4.setLayout(new FlowLayout(FlowLayout.CENTER));
        central4.add(lbl_lastP);
        
        JPanel central = new JPanel();
        central.setLayout(new GridLayout(4,1,1,1)); 
        central.setBorder(BorderFactory.createTitledBorder(" New "));
        central.add(central1);
        central.add(central2);
        central.add(central3);
        central.add(central4);
        

        // Panel for buttons
        JPanel inferior = new JPanel();
        inferior.setLayout(new GridLayout(2,1,1,2));
        inferior.setBorder(BorderFactory.createEtchedBorder());
        inferior.add(btn_add);
        inferior.add(btn_Close);
        
        
        // Container
        container = getContentPane();
        container.add(BorderLayout.CENTER, central);
        container.add(BorderLayout.SOUTH,  inferior);
        
        
        // Properties
        this.setTitle("Points");
        this.setSize(155, 220);
        this.setLocationRelativeTo(this.intFrame);
        this.setVisible(true);  
        this.setResizable(false);
        this.setModal(true);
		this.setAlwaysOnTop(true);
    }
    
//  ****************************************************************************

    public void actionPerformed(ActionEvent e) {
        
        if(e.getSource() == btn_add)
        {
        	String s1, s2, s3;
        	s1 = txtf_x.getText();
        	s2 = txtf_y.getText();
        	s3 = txtf_z.getText();
    		try
    		{
    			this.x = Double.valueOf(s1);
    	    	this.y = Double.valueOf(s2);
    	    	this.z = Double.valueOf(s3);
    			AddPointDialogCommand cmd = new AddPointDialogCommand(this.intFrame);
    			cmd.setP3d(new IPoint3d(this.x,this.y,this.z));
    			cmd.execute();
        		lbl_lastP.setText("Last:  ( " + s1 + " , " + s2 + " , " + s3 + " )");
        		txtf_z.setText("");
        		txtf_y.setText("");
        		txtf_x.setText("");
        		txtf_x.requestFocus();
    		}
    		catch (Exception exc)
    		{
    			String msg = "Impossible to convert one of the values to Double!";
    			JOptionPane.showMessageDialog(this, msg,
    					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    			txtf_x.requestFocus();
    		}
			this.setVisible(true);
        }
        else
        {
        	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText("<Points Dialog>  was closed.");
        	this.setVisible(false);
        }  
    }// fim do m�todo actionPerformed
    
    
//  ****************************************************************************
  	
//  	/** Sets the dimensions for the components. */
//  	private void setDimensionComponent(Component comp, Dimension dim)
//  	{
//  		comp.setSize(dim);
//  		comp.setPreferredSize(dim);
//  		comp.setMinimumSize(dim);
//  		comp.setMaximumSize(dim);
//  	} 
  	
//	****************************************************************************   
}//end of this class


