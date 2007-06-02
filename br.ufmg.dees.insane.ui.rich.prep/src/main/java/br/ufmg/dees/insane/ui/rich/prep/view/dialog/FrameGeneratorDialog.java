package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/03/2007
 */ 
public class FrameGeneratorDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    
    private JButton btnCancel, btnOk, btnInfo;
    private JTextField txtfColumns, txtfLevels, txtfZPlane, txtfWidth, txtfHeight, txtfZDeep;
    private JTextField txtfX, txtfY, txtfZ;
    private JLabel lblColumns, lblLevels, lblZPlane, lblWidth, lblHeight, lblZDeep;
    private JLabel lblX, lblY, lblZ;
    private Container container;
    private InternalInterface intFrame;
    private int w, h;
	private int option_Button = CANCEL_OPTION;
	private int nColumns, nLevels, nZPlane;
	private double cWidth, lHeight, zDeep;
	private double x0, y0, z0;

//	****************************************************************************  	
    
    public FrameGeneratorDialog(JInternalFrame parent)
	{
    	this.intFrame = (InternalInterface)parent;
    	initialize();
        this.setTitle("Draw Frame 2D/3D");
        w = 300;
        h = 250;
        this.setSize(w, h);
        this.setPreferredSize(new Dimension(w, h));
		this.setMinimumSize(new Dimension(w, h));
		this.setMaximumSize(new Dimension(w, h));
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
        btnOk = new JButton("Ok");
        btnOk.setPreferredSize(new Dimension(75, 25));
        btnOk.addActionListener(this);
        getRootPane().setDefaultButton(btnOk);
        
        btnCancel = new JButton("Cancel");
        btnCancel.setPreferredSize(new Dimension(75, 25));
        btnCancel.addActionListener(this);
        
        btnInfo = new JButton("Sketch");
        btnInfo.setPreferredSize(new Dimension(75, 25));
        btnInfo.addActionListener(this);
        
        //----------------------------------------------------------------------
        // Labels 
        int lblW1 = 120;
        int lblH1 = 20;

		lblColumns = new JLabel();
		lblColumns.setText("Number of Columns");
		lblColumns.setPreferredSize(new Dimension(lblW1, lblH1));
		lblColumns.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblLevels = new JLabel();
		lblLevels.setText("Number of Levels");
		lblLevels.setPreferredSize(new Dimension(lblW1, lblH1));
		lblLevels.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblZPlane = new JLabel();
		lblZPlane.setText("Number of Z Planes");
		lblZPlane.setPreferredSize(new Dimension(lblW1, lblH1));
		lblZPlane.setHorizontalAlignment(SwingConstants.LEFT);
		
		
        int lblW2 = 40;
        int lblH2 = 20;
		
		lblWidth = new JLabel();
		lblWidth.setText("Width");
		lblWidth.setPreferredSize(new Dimension(lblW2, lblH2));
		lblWidth.setHorizontalAlignment(SwingConstants.LEFT);

		lblHeight = new JLabel();
		lblHeight.setText("Height");
		lblHeight.setPreferredSize(new Dimension(lblW2, lblH2));
		lblHeight.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblZDeep = new JLabel();
		lblZDeep.setText("Deep");
		lblZDeep.setPreferredSize(new Dimension(lblW2, lblH2));
		lblZDeep.setHorizontalAlignment(SwingConstants.LEFT);
		
		
        int lblW3 = 25;
        int lblH3 = 20;
        
		lblX = new JLabel();
		lblX.setText("X=");
		lblX.setSize(new Dimension(lblW3, lblH3));
		lblX.setMaximumSize(new Dimension(lblW3, lblH3));
		lblX.setMinimumSize(new Dimension(lblW3, lblH3));
		lblX.setPreferredSize(new Dimension(lblW3, lblH3));
		lblX.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblY = new JLabel();
		lblY.setText(" Y=");
		lblY.setSize(new Dimension(lblW3, lblH3));
		lblY.setMaximumSize(new Dimension(lblW3, lblH3));
		lblY.setMinimumSize(new Dimension(lblW3, lblH3));
		lblY.setPreferredSize(new Dimension(lblW3, lblH3));
		lblY.setHorizontalAlignment(SwingConstants.LEFT);
		
		lblZ = new JLabel();
		lblZ.setText(" Z=");
		lblZ.setSize(new Dimension(lblW3, lblH3));
		lblZ.setMaximumSize(new Dimension(lblW3, lblH3));
		lblZ.setMinimumSize(new Dimension(lblW3, lblH3));
		lblZ.setPreferredSize(new Dimension(lblW3, lblH3));
		lblZ.setHorizontalAlignment(SwingConstants.LEFT);
		

        //----------------------------------------------------------------------
        // TextFields
        int w1 = 40;
        int h1 = 20;
		
        txtfColumns = new JTextField("3");
        txtfColumns.setPreferredSize(new Dimension(w1, h1));
        txtfColumns.setHorizontalAlignment(JTextField.LEFT);
        txtfColumns.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfLevels = new JTextField("3");
        txtfLevels.setPreferredSize(new Dimension(w1, h1));
        txtfLevels.setHorizontalAlignment(JTextField.LEFT);
        txtfLevels.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfZPlane = new JTextField("1");
        txtfZPlane.setPreferredSize(new Dimension(w1, h1));
        txtfZPlane.setHorizontalAlignment(JTextField.LEFT);
        txtfZPlane.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfWidth = new JTextField("3.0");
        txtfWidth.setPreferredSize(new Dimension(w1, h1));
        txtfWidth.setHorizontalAlignment(JTextField.LEFT);
        txtfWidth.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfHeight = new JTextField("3.0");
        txtfHeight.setPreferredSize(new Dimension(w1, h1));
        txtfHeight.setHorizontalAlignment(JTextField.LEFT);
        txtfHeight.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfZDeep = new JTextField("3.0");
        txtfZDeep.setPreferredSize(new Dimension(w1, h1));
        txtfZDeep.setHorizontalAlignment(JTextField.LEFT);
        txtfZDeep.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        int w2 = 40;
        int h2 = 20;
        
        txtfX = new JTextField("0.0");
        txtfX.setPreferredSize(new Dimension(w2, h2));
        txtfX.setHorizontalAlignment(JTextField.LEFT);
        txtfX.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfY = new JTextField("0.0");
        txtfY.setPreferredSize(new Dimension(w2, h2));
        txtfY.setHorizontalAlignment(JTextField.LEFT);
        txtfY.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        
        txtfZ = new JTextField("0.0");
        txtfZ.setPreferredSize(new Dimension(w2, h2));
        txtfZ.setHorizontalAlignment(JTextField.LEFT);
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
        panelButtons.setPreferredSize(new Dimension(w, 35));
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
		panelFeatures.setBorder(BorderFactory.createTitledBorder(null, "Features", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", Font.BOLD, 12), new Color(51, 51, 51)));
		panelFeatures.setPreferredSize(new Dimension(w,135));
		
		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setHgap(10);
        flow1.setVgap(2);
        JPanel panelRow1 = new JPanel();
        panelRow1.setPreferredSize(new Dimension(w,30));
        panelRow1.setLayout(flow1);
        panelRow1.add(lblColumns);
        panelRow1.add(txtfColumns);
        panelRow1.add(lblWidth);
        panelRow1.add(txtfWidth);
        
        
        FlowLayout flow2 = new FlowLayout();
        flow2.setAlignment(FlowLayout.LEFT);
        flow2.setHgap(10);
        flow2.setVgap(2);
        JPanel panelRow2 = new JPanel();
        panelRow2.setPreferredSize(new Dimension(w,30));
        panelRow2.setLayout(flow2);
        panelRow2.add(lblLevels);
        panelRow2.add(txtfLevels);
        panelRow2.add(lblHeight);
        panelRow2.add(txtfHeight);
        
        
        FlowLayout flow3 = new FlowLayout();
        flow3.setAlignment(FlowLayout.LEFT);
        flow3.setHgap(10);
        flow3.setVgap(2);
        JPanel panelRow3 = new JPanel();
        panelRow3.setPreferredSize(new Dimension(w,30));
        panelRow3.setLayout(flow2);
        panelRow3.add(lblZPlane);
        panelRow3.add(txtfZPlane);
        panelRow3.add(lblZDeep);
        panelRow3.add(txtfZDeep);
        
        
        panelFeatures.add(panelRow1);
		panelFeatures.add(panelRow2); 
		panelFeatures.add(panelRow3);
		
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
		panelStartAt.setBorder(BorderFactory.createTitledBorder(null, "Start At", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", Font.BOLD, 12), new Color(51, 51, 51)));
		panelStartAt.setPreferredSize(new Dimension(w,25));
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
        			String msg = "The value is not valid. Verify !";
        			JOptionPane.showMessageDialog(this, msg,
        					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
        	}
        }
        else if (e.getSource() == btnInfo)
        {
	    	String titulo = "Frame Sketch";
	    	String fig    = "Frame1.gif";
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
    
//	****************************************************************************
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	FrameGeneratorDialog dlg = new FrameGeneratorDialog(null);
    	dlg.setVisible(true);
    }
    
//	****************************************************************************   
}//end of this class


