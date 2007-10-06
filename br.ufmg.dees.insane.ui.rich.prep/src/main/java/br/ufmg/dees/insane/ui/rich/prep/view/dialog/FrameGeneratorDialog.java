package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/03/2007
 */ 
public class FrameGeneratorDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    
    private JButton btnCancel, btnOk;
    private JTextField txtfColumns, txtfLevels, txtfZPlane, txtfWidth, txtfHeight, txtfZDeep;
    private JTextField txtfX, txtfY, txtfZ;
    private JLabel lblColumns, lblLevels, lblZPlane, lblWidth, lblHeight, lblZDeep;
    private JLabel lblX, lblY, lblZ;
    private JPanel panelImage;
	private JRadioButton rbtnPlane, rbtnSpace;
    private Container container;
    private InternalInterface intFrame;
    private int w;
	private int option_Button = CANCEL_OPTION;
	private int nColumns, nLevels, nZPlane;
	private double cWidth, lHeight, zDeep;
	private double x0, y0, z0;
	private ResourceBundle bundle;
	
	private static ImageIcon img1 = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame1.gif"));
	private static ImageIcon img2 = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Frame2.gif"));
	

//	****************************************************************************  	
    
    public FrameGeneratorDialog(JInternalFrame parent)
	{
    	this.intFrame = (InternalInterface)parent;
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.setTitle(bundle.getString("dlgFrameGen_msg1"));
        w = 600;
    	initialize();
    	this.setDimensionComponent(this, new Dimension(w,285));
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
        //----------------------------------------------------------------------
        // Buttons
    	Dimension dimButtons = new Dimension(85,25);
    	
        btnOk = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btnOk, new Dimension(dimButtons));
        btnOk.addActionListener(this);
        getRootPane().setDefaultButton(btnOk);
        
        btnCancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btnCancel, new Dimension(dimButtons));
        btnCancel.addActionListener(this);
        
        //----------------------------------------------------------------------
        // Labels 
        Dimension dimLabels1 = new Dimension(120,25);

		lblColumns = new JLabel();
		lblColumns.setText(bundle.getString("dlgFrameGen_msg2"));
        this.setDimensionComponent(lblColumns, new Dimension(dimLabels1));
		lblColumns.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblLevels = new JLabel();
		lblLevels.setText(bundle.getString("dlgFrameGen_msg3"));
        this.setDimensionComponent(lblLevels, new Dimension(dimLabels1));
		lblLevels.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblZPlane = new JLabel();
		lblZPlane.setText(bundle.getString("dlgFrameGen_msg4"));
        this.setDimensionComponent(lblZPlane, new Dimension(dimLabels1));
		lblZPlane.setHorizontalAlignment(SwingConstants.LEFT);
		
		
        Dimension dimLabels2 = new Dimension(80,25);
		
		lblWidth = new JLabel();
		lblWidth.setText(bundle.getString("dlgFrameGen_msg5"));
        this.setDimensionComponent(lblWidth, new Dimension(dimLabels2));
		lblWidth.setHorizontalAlignment(SwingConstants.LEFT);

		lblHeight = new JLabel();
		lblHeight.setText(bundle.getString("dlgFrameGen_msg6"));
        this.setDimensionComponent(lblHeight, new Dimension(dimLabels2));
		lblHeight.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblZDeep = new JLabel();
		lblZDeep.setText(bundle.getString("dlgFrameGen_msg7"));
        this.setDimensionComponent(lblZDeep, new Dimension(dimLabels2));
		lblZDeep.setHorizontalAlignment(SwingConstants.LEFT);
		
		
        Dimension dimLabels3 = new Dimension(25,25);
        
		lblX = new JLabel();
		lblX.setText("X=");
        this.setDimensionComponent(lblX, new Dimension(dimLabels3));
		lblX.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblY = new JLabel();
		lblY.setText(" Y=");
	    this.setDimensionComponent(lblY, new Dimension(dimLabels3));
		lblY.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblZ = new JLabel();
		lblZ.setText(" Z=");
	    this.setDimensionComponent(lblZ, new Dimension(dimLabels3));
		lblZ.setHorizontalAlignment(SwingConstants.LEFT);
		

        //----------------------------------------------------------------------
        // TextFields
        Dimension dimTxtf = new Dimension(40,25);

		
        txtfColumns = new JTextField("3");
	    this.setDimensionComponent(txtfColumns, new Dimension(dimTxtf));
        txtfColumns.setHorizontalAlignment(SwingConstants.LEFT);
        txtfColumns.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfLevels = new JTextField("3");
	    this.setDimensionComponent(txtfLevels, new Dimension(dimTxtf));
        txtfLevels.setHorizontalAlignment(SwingConstants.LEFT);
        txtfLevels.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfZPlane = new JTextField("1");
        txtfZPlane.setEnabled(false);
	    this.setDimensionComponent(txtfZPlane, new Dimension(dimTxtf));
        txtfZPlane.setHorizontalAlignment(SwingConstants.LEFT);
        txtfZPlane.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);

        
        txtfWidth = new JTextField("3.0");
	    this.setDimensionComponent(txtfWidth, new Dimension(dimTxtf));
        txtfWidth.setHorizontalAlignment(SwingConstants.LEFT);
        txtfWidth.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfHeight = new JTextField("3.0");
	    this.setDimensionComponent(txtfHeight, new Dimension(dimTxtf));
        txtfHeight.setHorizontalAlignment(SwingConstants.LEFT);
        txtfHeight.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfZDeep = new JTextField("3.0");
    	txtfZDeep.setEnabled(false);
	    this.setDimensionComponent(txtfZDeep, new Dimension(dimTxtf));
        txtfZDeep.setHorizontalAlignment(SwingConstants.LEFT);
        txtfZDeep.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfX = new JTextField("2.0");
	    this.setDimensionComponent(txtfX, new Dimension(dimTxtf));
        txtfX.setHorizontalAlignment(SwingConstants.LEFT);
        txtfX.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfY = new JTextField("2.0");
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
        container.add(BorderLayout.EAST, this.getPanelExample());
        container.add(BorderLayout.CENTER,  this.getPanelFeatures());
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
        
    	return panelButtons;
    }
    
//  **************************************************************************** 
    
    private JPanel getPanelFeatures()
    {
        JPanel panelFeatures = new JPanel();
        panelFeatures.setLayout(new BoxLayout(panelFeatures, BoxLayout.Y_AXIS));
		panelFeatures.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFrameGen_msg8")));
	    this.setDimensionComponent(panelFeatures, new Dimension(w,200));
		
        JPanel panelRow0 = new JPanel();
	    this.setDimensionComponent(panelRow0, new Dimension(w, 40));
        panelRow0.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 0));
        
		rbtnPlane = new JRadioButton();
		rbtnPlane.setText(bundle.getString("dlgFrameGen_msg10"));
		rbtnPlane.setSelected(true);
		rbtnPlane.addActionListener(this);
		
		rbtnSpace = new JRadioButton();
		rbtnSpace.setText(bundle.getString("dlgFrameGen_msg11"));
		rbtnSpace.addActionListener(this);
		
        ButtonGroup btn_grupo = new ButtonGroup();
        btn_grupo.add(rbtnPlane);
        btn_grupo.add(rbtnSpace);
        panelRow0.add(rbtnPlane);
        panelRow0.add(rbtnSpace);
        
	    
        JPanel panelRow1 = new JPanel();
	    this.setDimensionComponent(panelRow1, new Dimension(w, 30));
        panelRow1.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelRow1.add(lblColumns);
        panelRow1.add(txtfColumns);
        panelRow1.add(lblWidth);
        panelRow1.add(txtfWidth);
        
        
        JPanel panelRow2 = new JPanel();
	    this.setDimensionComponent(panelRow2, new Dimension(w, 30));
        panelRow2.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelRow2.add(lblLevels);
        panelRow2.add(txtfLevels);
        panelRow2.add(lblHeight);
        panelRow2.add(txtfHeight);
        
        
        JPanel panelRow3 = new JPanel();
	    this.setDimensionComponent(panelRow3, new Dimension(w, 30));
        panelRow3.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelRow3.add(lblZPlane);
        panelRow3.add(txtfZPlane);
        panelRow3.add(lblZDeep);
        panelRow3.add(txtfZDeep);
        
        JPanel panelRow4 = new JPanel();
	    this.setDimensionComponent(panelRow4, new Dimension(w, 60));
		panelRow4.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
		panelRow4.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFrameGen_msg9")));
		panelRow4.add(lblX);
		panelRow4.add(txtfX);
		panelRow4.add(lblY);
		panelRow4.add(txtfY);
		panelRow4.add(lblZ);
		panelRow4.add(txtfZ);
        
        panelFeatures.add(panelRow0);
        panelFeatures.add(panelRow1);
		panelFeatures.add(panelRow2); 
		panelFeatures.add(panelRow3);
		panelFeatures.add(panelRow4);
		
    	return panelFeatures;
    }
    
//  **************************************************************************** 
    
    /** Returns the panel example. */
    private JPanel getPanelExample()
    {	
    	JPanel panelExample = new JPanel();
        panelExample.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panelExample.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgFrameGen_msg12")));
	    this.setDimensionComponent(panelExample, new Dimension(250,200));
	    
    	panelImage = new JPanel();
	    this.setDimensionComponent(panelImage, new Dimension(235, 190));
	    panelImage.setLayout(new GridLayout(1,1,2,2));
	    panelImage.setBorder(BorderFactory.createLoweredBevelBorder());
	    panelImage.setBackground(Color.BLACK);
	    panelImage.add(new JLabel(img1));

	    panelExample.add(panelImage);
	    
        return panelExample;        
    }
    
//  ****************************************************************************

    public void actionPerformed(ActionEvent e) {
        
        if (e.getSource() == btnOk)
        {
    		try 
    		{
    			nColumns = Integer.valueOf(this.txtfColumns.getText());
    			nLevels  = Integer.valueOf(this.txtfLevels.getText());
    			nZPlane  = Integer.valueOf(this.txtfZPlane.getText());
    			cWidth   = Double.valueOf(this.txtfWidth.getText());
    			lHeight  = Double.valueOf(this.txtfHeight.getText());
    			zDeep    = Double.valueOf(this.txtfZDeep.getText());
    			x0       = Double.valueOf(this.txtfX.getText());
    			y0       = Double.valueOf(this.txtfY.getText());
    			z0       = Double.valueOf(this.txtfZ.getText());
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
        else if (e.getSource() == rbtnPlane)
        {
        	txtfZPlane.setText("1");
        	txtfZPlane.setEnabled(false);
        	txtfZDeep.setEnabled(false);
        	panelImage.removeAll();
        	panelImage.add(new JLabel(img1));
        	panelImage.updateUI();
        }
        else if (e.getSource() == rbtnSpace)
        {
        	txtfZPlane.setText("3");
        	txtfZPlane.setEnabled(true);
        	txtfZDeep.setEnabled(true);
        	panelImage.removeAll();
        	panelImage.add(new JLabel(img2));
        	panelImage.updateUI();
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
    public int getNumberOfColumns()
    {
    	return nColumns;
    } 
    
//	****************************************************************************
    
    /** */
    public int getNumberOfLevels()
    {
    	return nLevels;
    }
    
//	****************************************************************************
    
    /** */
    public int getNumberOfZPlane()
    {
    	return nZPlane;
    }    
    
//	****************************************************************************
    
    /** */
    public Double getColumnsWidth()
    {
    	return cWidth;
    } 
    
//	****************************************************************************
    
    /** */
    public Double getLevelsHeight()
    {
    	return lHeight;
    }  
    
    
//	****************************************************************************
    
    /** */
    public Double getZDeep()
    {
    	return zDeep;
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
    	FrameGeneratorDialog dlg = new FrameGeneratorDialog(null);
    	dlg.setVisible(true);
    }
    
//	****************************************************************************   
}//end of this class


