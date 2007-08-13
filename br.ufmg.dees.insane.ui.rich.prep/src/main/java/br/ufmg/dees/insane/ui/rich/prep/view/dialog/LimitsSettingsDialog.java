package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * A dialog to Grid Commanad  <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 22/06/2007
 * @version 22/06/2007
 */
public class LimitsSettingsDialog extends JDialog implements ActionListener{    
        
//-----------------------------------------------------------------------------
// Campos
//-----------------------------------------------------------------------------

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private JButton btn_Ok, btn_Cancel, btn_Background, btn_GridColor;
    private int option_Button = CANCEL_OPTION;
    private Container container;
    private InternalInterface intFrame;
    private InsaneInterface frame;
    private ResourceBundle bundle;
    private JTextField txtf_x0, txtf_y0, txtf_w, txtf_h, txtf_gw, txtf_gh;
    private JLabel lbl_x0, lbl_y0, lbl_w, lbl_h, lbl_gw, lbl_gh, 
                   lbl_Color1, lbl_Color2;
    private double gridw, gridh;
    private PrepViewState state;
    private Rectangle2D.Double limits = new Rectangle2D.Double();
    
//-----------------------------------------------------------------------------
//  Construtor
//-----------------------------------------------------------------------------
    
    /** The default Constructor. */
    public LimitsSettingsDialog(JInternalFrame parent)
    {
    	this.intFrame = (InternalInterface)parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.state = (PrepViewState)this.intFrame.getView().getViewState();
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
        this.setTitle(bundle.getString("dlgLimDialog_msg0"));
        
        initialize(); 
        
        this.setDimensionComponent(this, new Dimension(240,310));
      	this.setLocationRelativeTo(this.intFrame.getOwner());
      	this.setAlwaysOnTop(true);
      	this.setResizable(false);
        this.setVisible(true);  
        this.validate();
    }
    
//  ****************************************************************************     
        
    /** Initializes the components of the dialog. */
    public void initialize()
    {   
        NumberFormat numberFormat = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
        numberFormat.setMaximumFractionDigits(3);
    	limits.setRect(state.getLimitsIni());
    	
        //----------------------------------------------------------------------
        // TextFields
    	Dimension dimTxtFields = new Dimension(30,25);
    	
    	txtf_x0 = new JTextField(numberFormat.format(limits.x));
        this.setDimensionComponent(txtf_x0, dimTxtFields);
        
    	txtf_y0 = new JTextField(numberFormat.format(limits.y));
        this.setDimensionComponent(txtf_y0, dimTxtFields);
        
    	txtf_w = new JTextField(numberFormat.format(limits.width));
        this.setDimensionComponent(txtf_w, dimTxtFields);
        
    	txtf_h = new JTextField(numberFormat.format(limits.height));
        this.setDimensionComponent(txtf_h, dimTxtFields);

    	txtf_gw = new JTextField(""+state.getGridXInc());
        this.setDimensionComponent(txtf_gw, dimTxtFields);
        
    	txtf_gh = new JTextField(""+state.getGridYInc());
        this.setDimensionComponent(txtf_gh, dimTxtFields);
        
        
        //----------------------------------------------------------------------
        // Labels 
    	
        Dimension dimLbl = new Dimension(50,25);
        
    	lbl_x0 = new JLabel(bundle.getString("dlgLimDialog_msg2"));
        this.setDimensionComponent(lbl_x0, dimLbl);
        
        lbl_y0 = new JLabel(bundle.getString("dlgLimDialog_msg3"));
        this.setDimensionComponent(lbl_y0, dimLbl);
        
        lbl_w = new JLabel(bundle.getString("dlgLimDialog_msg4"));
        this.setDimensionComponent(lbl_w, dimLbl);
        
        lbl_h = new JLabel(bundle.getString("dlgLimDialog_msg5"));
        this.setDimensionComponent(lbl_h, dimLbl);
            
    	lbl_gw = new JLabel(bundle.getString("dlgGrid_msg4"));
        this.setDimensionComponent(lbl_gw, new Dimension(50,25));
        
    	lbl_gh = new JLabel(bundle.getString("dlgGrid_msg5"));
        this.setDimensionComponent(lbl_gh, new Dimension(50,25));
        
    	lbl_Color1 = new JLabel(bundle.getString("dlgLimDialog_msg7"));
        this.setDimensionComponent(lbl_Color1, new Dimension(70,25));
        
    	lbl_Color2 = new JLabel(bundle.getString("dlgLimDialog_msg8"));
        this.setDimensionComponent(lbl_Color2, new Dimension(70,25));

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
        
        btn_Background = new JButton();
        this.setDimensionComponent(btn_Background, new Dimension(100,25));
        btn_Background.setBackground(state.getBackGroundColor());
        btn_Background.addActionListener(this);
        
        btn_GridColor = new JButton();
        this.setDimensionComponent(btn_GridColor, new Dimension(100,25));
        btn_GridColor.setBackground(state.getGridColor());
        btn_GridColor.addActionListener(this);
        

        //----------------------------------------------------------------------
        // panel Limits
		FlowLayout layout = new FlowLayout(FlowLayout.CENTER);
		layout.setHgap(15);
        
        JPanel panelLimits = new JPanel();
        panelLimits.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLimDialog_msg1")));
		panelLimits.setLayout(new BoxLayout(panelLimits, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelLimits, new Dimension(240,90));
        
        JPanel panel_ln1 = new JPanel();
        panel_ln1.setLayout(layout);
        this.setDimensionComponent(panel_ln1, new Dimension(240,30));
        panel_ln1.add(lbl_x0);
        panel_ln1.add(txtf_x0);
        panel_ln1.add(lbl_y0);
        panel_ln1.add(txtf_y0);
        
        JPanel panel_ln2 = new JPanel();
        panel_ln2.setLayout(layout);
        this.setDimensionComponent(panel_ln2, new Dimension(240,30));        
        panel_ln2.add(lbl_w);
        panel_ln2.add(txtf_w);
        panel_ln2.add(lbl_h);
        panel_ln2.add(txtf_h);
        
        panelLimits.add(panel_ln1);
        panelLimits.add(panel_ln2);
        
        
        //----------------------------------------------------------------------
        // panel GridSpacing
		FlowLayout layout1 = new FlowLayout(FlowLayout.CENTER);
		layout1.setHgap(15);
        
        JPanel panelGridSpacing = new JPanel();
        panelGridSpacing.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgGrid_msg2")));
		panelGridSpacing.setLayout(layout1);
        this.setDimensionComponent(panelGridSpacing, new Dimension(240,60));
        panelGridSpacing.add(lbl_gw);
        panelGridSpacing.add(txtf_gw);
        panelGridSpacing.add(lbl_gh);
        panelGridSpacing.add(txtf_gh);
        
        
        //----------------------------------------------------------------------
        // panel Color
		FlowLayout layout2 = new FlowLayout(FlowLayout.CENTER);
		layout2.setHgap(15);
        
        JPanel panelColor = new JPanel();        
        panelColor.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLimDialog_msg6")));
        panelColor.setLayout(new BoxLayout(panelColor, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelColor, new Dimension(240,90));
        
             
        JPanel panelGridColor = new JPanel();
        panelGridColor.setLayout(layout2);
        this.setDimensionComponent(panelGridColor, new Dimension(240,30));
        panelGridColor.add(lbl_Color1); 
        panelGridColor.add(btn_GridColor); 
        
   
        JPanel pabelBackground = new JPanel();
        pabelBackground.setLayout(layout2);
        this.setDimensionComponent(pabelBackground, new Dimension(240,30));
        pabelBackground.add(lbl_Color2);
        pabelBackground.add(btn_Background);
        
        panelColor.add(pabelBackground);
        panelColor.add(panelGridColor);
        
        //----------------------------------------------------------------------
        // panelNorth 
        JPanel panelNorth = new JPanel();
        panelNorth.setLayout(new BoxLayout(panelNorth, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelNorth, new Dimension(240,270));
        panelNorth.add(panelLimits);
        panelNorth.add(panelGridSpacing);
        panelNorth.add(panelColor);
        
        //----------------------------------------------------------------------
        // panelButtons 
        JPanel panelButtons = new JPanel();
		FlowLayout layout3 = new FlowLayout(FlowLayout.CENTER);
		layout3.setHgap(20);
        panelButtons.setLayout(layout3);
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
        	this.applySettings();
			this.option_Button = OK_OPTION;
			this.setVisible(false);
        }
        else if (e.getSource() == btn_Background)
        {
        	btn_Background.setBackground(JColorChooser.showDialog(this, 
        			bundle.getString("dlgLimDialog_msg6"), btn_Background.getBackground()));
        	this.applyColors();
        }
        else if (e.getSource() == btn_GridColor)
        {
        	btn_GridColor.setBackground(JColorChooser.showDialog(this,
        			bundle.getString("dlgLimDialog_msg6"), btn_GridColor.getBackground()));
        	this.applyColors();
        }
        else
        {
        	this.option_Button = CANCEL_OPTION;
        	this.setVisible(false);
        }  
    }
    
//	****************************************************************************
    
    /** Apply the chooses. */
    private void applySettings()
    {
		try 
		{
			gridw = Double.valueOf(this.txtf_gw.getText());
			gridh = Double.valueOf(this.txtf_gh.getText());
			state.setGridIncrements(gridw, gridh);
			intFrame.getView().getDrawingArea().setGridIncs(gridw, gridh);
			
            limits.x 		= Double.valueOf(this.txtf_x0.getText());
            limits.y 		= Double.valueOf(this.txtf_y0.getText());
            limits.width 	= Double.valueOf(this.txtf_w.getText());
            limits.height 	= Double.valueOf(this.txtf_h.getText());

			JInternalFrame[] desktopViews = frame.getDesktop().getAllFrames();
			int nViewsDtk = desktopViews.length;
			InternalInterface intF;
		
			for (int i=0; i<nViewsDtk; i++)
			{
				intF = (InternalInterface)desktopViews[i];
				
				if (intF instanceof InternalInterfacePrep)
				{
					((PrepViewState)intF.getView().getViewState()).setLimitsIni(limits);
					intF.getView().getViewState().setLimits(limits);
					intF.getView().getDrawingArea().setZoom(limits);
					intF.getView().getDrawingArea().repaint();
				}
			}	
		}
    	catch (Exception exc) 
    	{
			String msg = bundle.getString("dlgAlertMsg2");
			JOptionPane.showMessageDialog(this, msg,
				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			txtf_x0.requestFocus();
    	}
    }  
    
//	****************************************************************************
    
    /** Apply the colors. */
    private void applyColors()
    {    
		JInternalFrame[] desktopViews = frame.getDesktop().getAllFrames();
		int nViewsDtk = desktopViews.length;
		InternalInterface intF;
	
		for (int i=0; i<nViewsDtk; i++)
		{
			intF = (InternalInterface)desktopViews[i];
			
			if (intF instanceof InternalInterfacePrep)
			{
				((PrepViewState)intF.getView().getViewState()).setGridColor(btn_GridColor.getBackground());
				intF.getView().getDrawingArea().setGridColor(btn_GridColor.getBackground());
				
				((PrepViewState)intF.getView().getViewState()).setBackGroundColor(btn_Background.getBackground());
				intF.getView().getDrawingArea().setBackground(btn_Background.getBackground());
				
				intF.getView().getDrawingArea().repaint();
			}
		}
    }
    
//  ****************************************************************************    
} //end       
        
      
         
    