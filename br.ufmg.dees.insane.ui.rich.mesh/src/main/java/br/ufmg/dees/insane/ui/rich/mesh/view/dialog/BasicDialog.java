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
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/** This class represents a dialog to set nodal attributes.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 27/09/2007
 */
public class BasicDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int option_Button = CANCEL_OPTION;
    private JButton btn_Cancel;
    private JButton btn_Ok;
    
    //private JLabel lbl_;
    //private JCheckBox ckb_;
    //private JTextField txtf_;
    
    @SuppressWarnings("unused")
	private InternalInterfaceMesh intFrame;
    private int w;
    private Container container;
	private NumberFormat nf;
    private ResourceBundle bundle;
	//private FemModel femModel;
	
	private static Dimension dimPanelC1  = new Dimension(270, 190);
	//private static Dimension dimPanelC2  = new Dimension(70, 190);
	private static Dimension dimPanelImg = new Dimension(160, 190);
	//private static Dimension dim_lbl     = new Dimension(270,20);
	//private static Dimension dim_txtf    = new Dimension(60,20);
	private static Dimension dimButtons  = new Dimension(85,25);
	

//	****************************************************************************  	
    
    public BasicDialog(InternalInterfaceMesh parent)
	{
    	this.intFrame = parent;
    	//this.femModel = intFrame.getController().getMeshModel().getFemModel();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", getLocale());
    	this. w = 520;
    	init();
    	this.setDimensionComponent(this, new Dimension(w,290));
    	this.setLocationRelativeTo(null); 
        //this.setLocationRelativeTo((InsaneInterface)intFrame.getOwner()); 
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
        //container.add(BorderLayout.CENTER, tabbedPane);
        container.add(BorderLayout.SOUTH,  this.getPanelButtons());
	} 
    
//  ****************************************************************************
    


//  ****************************************************************************  
    
    /** Return the tab Restraints. */
    @SuppressWarnings("unused")
	private JPanel getPanel1()
    {
        JPanel panelH = new JPanel();
        panelH.setLayout(new BoxLayout(panelH, BoxLayout.X_AXIS));
	    this.setDimensionComponent(panelH, new Dimension(w,190));
    	
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setHgap(10);
        flow1.setVgap(10);
        
        JPanel panelC1 = new JPanel();
	    this.setDimensionComponent(panelC1, dimPanelC1);
        panelC1.setLayout(flow1);
        //panelC1.add(null);

        panelH.add(panelC1);

    	return panelH;
    }
    
    
//  ****************************************************************************
    
    /** Returns a panel with a image. */
    @SuppressWarnings("unused")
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
    	new BasicDialog(null);
    }    
    	
//  ****************************************************************************
}
