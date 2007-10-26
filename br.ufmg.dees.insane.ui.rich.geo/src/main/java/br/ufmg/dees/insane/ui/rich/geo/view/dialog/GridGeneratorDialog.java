package br.ufmg.dees.insane.ui.rich.geo.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.ShowImageDialog;

/** 
 * This class represents a dialog to input grid dimensions.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/03/2007
 */ 
public class GridGeneratorDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    
    private JButton btnCancel, btnOk, btnInfo;
    private JTextField txtfLx, txtfLz, txtfNumEspX, txtfNumEspZ, txtfEspX, txtfEspZ;
    private JTextField txtfX, txtfY, txtfZ;
    private JLabel lblDimX, lblDimZ, lblNumEspX, lblNumEspZ, lblEspX, lblEspZ;
    private JLabel lblX, lblY, lblZ;
    private Container container;
    private InternalInterface intFrame;
    private int w;
	private int option_Button = CANCEL_OPTION;
	private double dimX, dimZ;
	private int nEspX, nEspZ;
	private double x0, y0, z0;
	private NumberFormat numberFormat;
	private ResourceBundle bundle;

//	****************************************************************************  	
    
    public GridGeneratorDialog(JInternalFrame parent)
	{
    	this.intFrame = (InternalInterface)parent;
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.setTitle(bundle.getString("dlgGridGen_msg1"));
        w = 355;
    	initialize();
    	this.setDimensionComponent(this, new Dimension(w,210));
        this.setLocationRelativeTo(this.intFrame); 
        this.setResizable(false);
        this.setModal(true);
        this.validate();
        this.setAlwaysOnTop(true);
	}
    
//	****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public void initialize()
    {    	
  		numberFormat = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
  		numberFormat.setMaximumFractionDigits(3);
  		numberFormat.setMinimumFractionDigits(3);
    	
        //----------------------------------------------------------------------
        // Buttons
    	Dimension dimButtons = new Dimension(85,25);
    	
        btnOk = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btnOk, new Dimension(dimButtons));
        btnOk.setPreferredSize(new Dimension(75, 25));
        btnOk.addActionListener(this);
        getRootPane().setDefaultButton(btnOk);
        
        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, new Dimension(dimButtons));
        btnCancel.addActionListener(this);
        
        btnInfo = new JButton(bundle.getString("btnExample"));
        this.setDimensionComponent(btnInfo, new Dimension(dimButtons));
        btnInfo.addActionListener(this);
        
        //----------------------------------------------------------------------
        // Labels 
        Dimension dimLabels1 = new Dimension(20,25);

		lblDimX = new JLabel();
		lblDimX.setText(bundle.getString("dlgGridGen_msg4"));
        this.setDimensionComponent(lblDimX, new Dimension(dimLabels1));
		lblDimX.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblDimZ = new JLabel();
		lblDimZ.setText(bundle.getString("dlgGridGen_msg5"));
        this.setDimensionComponent(lblDimZ, new Dimension(dimLabels1));
		lblDimZ.setHorizontalAlignment(SwingConstants.LEFT);

		
        Dimension dimLabels2 = new Dimension(55,25);
		
		lblNumEspX = new JLabel();
		lblNumEspX.setText(bundle.getString("dlgGridGen_msg2"));
        this.setDimensionComponent(lblNumEspX, new Dimension(dimLabels2));
		lblNumEspX.setHorizontalAlignment(SwingConstants.LEFT);

		lblNumEspZ = new JLabel();
		lblNumEspZ.setText(bundle.getString("dlgGridGen_msg3"));
        this.setDimensionComponent(lblNumEspZ, new Dimension(dimLabels2));
		lblNumEspZ.setHorizontalAlignment(SwingConstants.LEFT);
		
		
        Dimension dimLabels3 = new Dimension(90,25);
		
		lblEspX = new JLabel();
		lblEspX.setText(bundle.getString("dlgGridGen_msg8"));
        this.setDimensionComponent(lblEspX, new Dimension(dimLabels3));
		lblEspX.setHorizontalAlignment(SwingConstants.LEFT);

		lblEspZ = new JLabel();
		lblEspZ.setText(bundle.getString("dlgGridGen_msg9"));
        this.setDimensionComponent(lblEspZ, new Dimension(dimLabels3));
		lblEspZ.setHorizontalAlignment(SwingConstants.LEFT);

			
        Dimension dimLabels4 = new Dimension(25,25);
        
		lblX = new JLabel();
		lblX.setText("X=");
        this.setDimensionComponent(lblX, new Dimension(dimLabels4));
		lblX.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblY = new JLabel();
		lblY.setText(" Y=");
	    this.setDimensionComponent(lblY, new Dimension(dimLabels4));
		lblY.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblZ = new JLabel();
		lblZ.setText(" Z=");
	    this.setDimensionComponent(lblZ, new Dimension(dimLabels4));
		lblZ.setHorizontalAlignment(SwingConstants.LEFT);
		

        //----------------------------------------------------------------------
        // TextFields
        Dimension dimTxtf = new Dimension(35,25);

        txtfLx = new JTextField("3.0");
	    this.setDimensionComponent(txtfLx, new Dimension(dimTxtf));
        txtfLx.setHorizontalAlignment(SwingConstants.LEFT);
        txtfLx.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        txtfLx.addActionListener(this);
        
        txtfLz = new JTextField("2.40");
	    this.setDimensionComponent(txtfLz, new Dimension(dimTxtf));
        txtfLz.setHorizontalAlignment(SwingConstants.LEFT);
        txtfLz.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        txtfLz.addActionListener(this);
         
        txtfNumEspX = new JTextField("5");
	    this.setDimensionComponent(txtfNumEspX, new Dimension(dimTxtf));
        txtfNumEspX.setHorizontalAlignment(SwingConstants.LEFT);
        txtfNumEspX.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        txtfNumEspX.addActionListener(this);
        
        txtfNumEspZ = new JTextField("4");
	    this.setDimensionComponent(txtfNumEspZ, new Dimension(dimTxtf));
        txtfNumEspZ.setHorizontalAlignment(SwingConstants.LEFT);
        txtfNumEspZ.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        txtfNumEspZ.addActionListener(this);
        
        txtfEspX = new JTextField("0.600");
	    this.setDimensionComponent(txtfEspX, new Dimension(dimTxtf));
        txtfEspX.setHorizontalAlignment(SwingConstants.LEFT);
        txtfEspX.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        txtfEspX.setEditable(false);
        
        txtfEspZ = new JTextField("0.600");
	    this.setDimensionComponent(txtfEspZ, new Dimension(dimTxtf));
        txtfEspZ.setHorizontalAlignment(SwingConstants.LEFT);
        txtfEspZ.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        txtfEspZ.setEditable(false);
        
        txtfX = new JTextField("2.0");
	    this.setDimensionComponent(txtfX, new Dimension(dimTxtf));
        txtfX.setHorizontalAlignment(SwingConstants.LEFT);
        txtfX.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfY = new JTextField("3.0");
	    this.setDimensionComponent(txtfY, new Dimension(dimTxtf));
        txtfY.setHorizontalAlignment(SwingConstants.LEFT);
        txtfY.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfZ = new JTextField("0.0");
	    this.setDimensionComponent(txtfZ, new Dimension(dimTxtf));
        txtfZ.setHorizontalAlignment(SwingConstants.LEFT);
        txtfZ.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        
        //----------------------------------------------------------------------
        // Container
        container = getContentPane();
        container.add(BorderLayout.NORTH,  this.getPanelFeatures());
        container.add(BorderLayout.CENTER, this.getPanelStartAt());
        container.add(BorderLayout.SOUTH,  this.getPanelButtons());
	} 
    
//  ****************************************************************************    
    
    private JPanel getPanelButtons()
    {
        JPanel panelButtons = new JPanel();
        FlowLayout flow = new FlowLayout();
        flow.setAlignment(FlowLayout.CENTER);
        flow.setHgap(15);
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
        panelButtons.setLayout(flow);
        panelButtons.add(btnOk);
        panelButtons.add(btnCancel);
        panelButtons.add(btnInfo);
        
    	return panelButtons;
    }
    
//  **************************************************************************** 
    
    private JPanel getPanelFeatures()
    {
        JPanel panelFeatures = new JPanel();
        panelFeatures.setLayout(new BoxLayout(panelFeatures, BoxLayout.Y_AXIS));
		panelFeatures.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgGridGen_msg6")));
	    this.setDimensionComponent(panelFeatures, new Dimension(w,90));
		
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setHgap(10);
        flow1.setVgap(2);
        JPanel panelRow1 = new JPanel();
	    this.setDimensionComponent(panelRow1, new Dimension(w, 30));
        panelRow1.setLayout(flow1);
        panelRow1.add(lblDimX);
        panelRow1.add(txtfLx);
        panelRow1.add(lblNumEspX);
        panelRow1.add(txtfNumEspX);
        panelRow1.add(lblEspX);
        panelRow1.add(txtfEspX);
        
        FlowLayout flow2 = new FlowLayout();
        flow2.setAlignment(FlowLayout.LEFT);
        flow2.setHgap(10);
        flow2.setVgap(2);
        JPanel panelRow2 = new JPanel();
	    this.setDimensionComponent(panelRow2, new Dimension(w, 30));
        panelRow2.setLayout(flow2);
        panelRow2.add(lblDimZ);
        panelRow2.add(txtfLz);
        panelRow2.add(lblNumEspZ);
        panelRow2.add(txtfNumEspZ);
        panelRow2.add(lblEspZ);
        panelRow2.add(txtfEspZ);

        panelFeatures.add(panelRow1);
		panelFeatures.add(panelRow2); 

    	return panelFeatures;
    }
   
//  **************************************************************************** 
    
    private JPanel getPanelStartAt()
    {
		FlowLayout flow;
        flow = new FlowLayout();
        flow.setAlignment(FlowLayout.CENTER);
        flow.setHgap(10);
        flow.setVgap(0);
        JPanel panelStartAt = new JPanel();
		panelStartAt.setLayout(flow);
		panelStartAt.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgGridGen_msg7")));
	    this.setDimensionComponent(panelStartAt, new Dimension(w, 30));
		panelStartAt.add(lblX);
		panelStartAt.add(txtfX);
		panelStartAt.add(lblY);
		panelStartAt.add(txtfY);
		panelStartAt.add(lblZ);
		panelStartAt.add(txtfZ);
        
        return panelStartAt;        
    }
    
//  ****************************************************************************

    public void actionPerformed(ActionEvent e) {
        
        if (e.getSource() == btnOk)
        {
    		try 
    		{
    			dimX  = Double.valueOf(this.txtfLx.getText());
    			dimZ  = Double.valueOf(this.txtfLz.getText());
    			nEspX = Integer.valueOf(this.txtfNumEspX.getText());
    			nEspZ = Integer.valueOf(this.txtfNumEspZ.getText());
    			x0    = Double.valueOf(this.txtfX.getText());
    			y0    = Double.valueOf(this.txtfY.getText());
    			z0    = Double.valueOf(this.txtfZ.getText());
    			this.option_Button = OK_OPTION;
    			this.setVisible(false);
    		}
        	catch (Exception exc) 
        	{
    			String msg = bundle.getString("dlgAlertMsg2");
    			JOptionPane.showMessageDialog(this, msg,
    				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
        	}
        }
        else if ((e.getSource() == txtfNumEspX) || (e.getSource() == txtfLx))
        {
			dimX  = Double.valueOf(this.txtfLx.getText());
			dimZ  = Double.valueOf(this.txtfLz.getText());
			nEspX = Integer.valueOf(this.txtfNumEspX.getText());
			nEspZ = Integer.valueOf(this.txtfNumEspZ.getText());
        	txtfEspX.setText(numberFormat.format(dimX/nEspX));
        }
        else if ((e.getSource() == txtfNumEspZ) || (e.getSource() == txtfLz))
        {
			dimX  = Double.valueOf(this.txtfLx.getText());
			dimZ  = Double.valueOf(this.txtfLz.getText());
			nEspX = Integer.valueOf(this.txtfNumEspX.getText());
			nEspZ = Integer.valueOf(this.txtfNumEspZ.getText());
        	txtfEspZ.setText(numberFormat.format(dimZ/nEspZ));
        }
        else if (e.getSource() == btnInfo)
        {
	    	String titulo = "Grid";
	    	String fig    = "Grid-Ex.gif";
	    	new ShowImageDialog(this, titulo, fig);
        }
        else
        {
        	this.option_Button = CANCEL_OPTION;
        	this.setVisible(false);
        }  
    }// fim do m�todo actionPerformed
    
    
//	****************************************************************************
	
	/** Return the button (Ok or Cancel) that was pressed. */
    public int getOptionButton()
    {
    	return this.option_Button;
    } 
    
//	****************************************************************************
    
    /** */
    public double getDimensionX()
    {
    	return dimX;
    } 
    
//	****************************************************************************
    
    /** */
    public double getDimensionZ()
    {
    	return dimZ;
    }
    
//	****************************************************************************
    
    /** */
    public int getNumEspX()
    {
    	return nEspX;
    } 
    
//	****************************************************************************
    
    /** */
    public int getNumEspZ()
    {
    	return nEspZ;
    }  
   
//	****************************************************************************
    
    /** */
    public Double getXini()
    { return this.x0; } 
    
    /** */
    public Double getYini()
    { return this.y0; }    
    
    /** */
    public Double getZini()
    { return this.z0; }    
    
//  ****************************************************************************
  	
  	/** Sets the dimensions for the components. */
  	private void setDimensionComponent(Component comp, Dimension dim)
  	{
  		comp.setSize(dim);
  		comp.setPreferredSize(dim);
  		comp.setMinimumSize(dim);
  		comp.setMaximumSize(dim);
  	}    
    
//	****************************************************************************
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	GridGeneratorDialog dlg = new GridGeneratorDialog(null);
    	dlg.setVisible(true);
    }
    
//	****************************************************************************   
}//end of this class


