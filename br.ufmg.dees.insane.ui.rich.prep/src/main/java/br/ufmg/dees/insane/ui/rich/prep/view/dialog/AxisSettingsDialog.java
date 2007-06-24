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
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A dialog to Mirror Commnad  <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 01/06/2007
 * @version 01/05/2007
 */
public class AxisSettingsDialog extends JDialog implements ActionListener{    
        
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
    private InternalInterfacePrep intFrame;
    private ResourceBundle bundle;
    private PrepViewState state;
    private JCheckBox chk_Visible, chk_Baricenter;
    private JTextField txtf_CoordX, txtf_CoordY, txtf_CoordZ, txtf_Size;
    private JLabel lbl_size;
    private double x, y, z;
    //private NumberFormat nf;

//-----------------------------------------------------------------------------
//  Construtor
//-----------------------------------------------------------------------------
    
    /** The default Constructor. */
    public AxisSettingsDialog(JInternalFrame parent)
    {
    	this.intFrame = (InternalInterfacePrep)parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.state = (PrepViewState)this.intFrame.getView().getViewState();
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
        this.setTitle(bundle.getString("dlgAxis_msg1"));
		NumberFormat nf = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
  		nf.setMaximumFractionDigits(3);
        
        initialize(); 
        
        this.setDimensionComponent(this, new Dimension(240,250));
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
    	PrepGeoController controller = intFrame.getController();
    	IPoint3d pc = controller.getBaricenter().getCoords();
    	x = pc.x;      y = pc.y;       z = pc.z;
    	
    	
        //----------------------------------------------------------------------
        // TextFields
    	Dimension dimTxtFields = new Dimension(40,25);
        
    	//txtf_CoordX = new JTextField(nf.format(state.getAxisXPosition()));
    	txtf_CoordX = new JTextField(""+x);
        this.setDimensionComponent(txtf_CoordX, dimTxtFields);
        
    	//txtf_CoordY = new JTextField(nf.format(state.getAxisYPosition()));
    	txtf_CoordY = new JTextField(""+y);
        this.setDimensionComponent(txtf_CoordY, dimTxtFields);
        
    	//txtf_CoordZ = new JTextField(nf.format(state.getAxisZPosition()));
    	txtf_CoordZ = new JTextField(""+z);
        this.setDimensionComponent(txtf_CoordZ, dimTxtFields);
        
    	txtf_Size = new JTextField(""+state.getAxisMarkSize());
        this.setDimensionComponent(txtf_Size, dimTxtFields);
        
        //----------------------------------------------------------------------
        // Labels
        Dimension dimLbl = new Dimension(60,25);
        
    	lbl_size = new JLabel(bundle.getString("dlgAxis_msg5"));
        this.setDimensionComponent(lbl_size, dimLbl);
        
        
        //----------------------------------------------------------------------
        // CheckBox
        chk_Visible = new JCheckBox();
        chk_Visible.setPreferredSize(new Dimension(200, 25));
        chk_Visible.setText(bundle.getString("dlgAxis_msg2"));
        chk_Visible.setSelected(state.getAxisVisible());
        chk_Visible.addActionListener(this);
        
        chk_Baricenter = new JCheckBox();
        chk_Baricenter.setPreferredSize(new Dimension(200, 25));
        chk_Baricenter.setText(bundle.getString("dlgAxis_msg4"));
        chk_Baricenter.setSelected(state.getAxisAtBaricenter());
        chk_Baricenter.addActionListener(this);  
        this.setPosition();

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
        // panel ScaleFactor
        JPanel panelFeatures = new JPanel();
        panelFeatures.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAxis_msg6")));
        panelFeatures.setLayout(new BoxLayout(panelFeatures, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelFeatures, new Dimension(240,90));
        
        JPanel panel_ln1 = new JPanel();
        panel_ln1.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setDimensionComponent(panel_ln1, new Dimension(240,30));
        panel_ln1.add(chk_Visible);
        
        JPanel panel_ln2 = new JPanel();
        panel_ln2.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setDimensionComponent(panel_ln2, new Dimension(240,30));
        panel_ln2.add(lbl_size);
        panel_ln2.add(txtf_Size);
        
        panelFeatures.add(panel_ln1);
        panelFeatures.add(panel_ln2);

        //----------------------------------------------------------------------
        // panel Position       
        JPanel panelPosition = new JPanel();
        panelPosition.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAxis_msg3")));
        panelPosition.setLayout(new BoxLayout(panelPosition, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelPosition, new Dimension(240,90));
        
        JPanel panel_ln3 = new JPanel();
        panel_ln3.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setDimensionComponent(panel_ln3, new Dimension(240,30));
        panel_ln3.add(chk_Baricenter);
        
		FlowLayout layout1 = new FlowLayout(FlowLayout.CENTER);
		layout1.setHgap(10);
		
        JPanel panel_ln4 = new JPanel();
		panel_ln4.setLayout(layout1);
        this.setDimensionComponent(panel_ln4, new Dimension(240,30));
        panel_ln4.add(new JLabel("X="));
        panel_ln4.add(txtf_CoordX);
        panel_ln4.add(new JLabel("Y="));
        panel_ln4.add(txtf_CoordY);
        panel_ln4.add(new JLabel("Z="));
        panel_ln4.add(txtf_CoordZ);
        
        panelPosition.add(panel_ln3);
        panelPosition.add(panel_ln4);
        
        //----------------------------------------------------------------------
        // panelNorth 
        JPanel panelNorth = new JPanel();
        panelNorth.setLayout(new BoxLayout(panelNorth, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelNorth, new Dimension(240,180));
        panelNorth.add(panelFeatures);
        panelNorth.add(panelPosition);
        
        //----------------------------------------------------------------------
        // panelButtons 
        JPanel panelButtons = new JPanel();
		FlowLayout layout2 = new FlowLayout(FlowLayout.CENTER);
		layout2.setHgap(20);
        panelButtons.setLayout(layout2);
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
        	this.updateState();
        	this.option_Button = OK_OPTION;
        	this.setVisible(false);
        }
        else if (e.getSource() == chk_Visible)
        {
        	state.setAxisVisible(chk_Visible.isSelected());
        	this.updateState();
        }
        else if (e.getSource() == chk_Baricenter)
        {
        	this.setPosition();
        	this.updateState();
        }
        else
        {
        	this.option_Button = CANCEL_OPTION;
        	this.setVisible(false);
        }  
    }
    
//  **************************************************************************** 
    
    private void setPosition()
    {
    	if (chk_Baricenter.isSelected())
    	{
    		txtf_CoordX.setEnabled(false);
    		txtf_CoordY.setEnabled(false);
    		txtf_CoordZ.setEnabled(false);
    		txtf_CoordX.setText(""+x);
    		txtf_CoordY.setText(""+y);
    		txtf_CoordZ.setText(""+z);
    		state.setAxisAtBaricenter(true);
    	}
    	else
    	{
    		txtf_CoordX.setEnabled(true);
    		txtf_CoordY.setEnabled(true);
    		txtf_CoordZ.setEnabled(true);
    		txtf_CoordX.setText("1.0");
    		txtf_CoordY.setText("1.0");
    		txtf_CoordZ.setText("0.0");
    		state.setAxisAtBaricenter(false);
    	}
    }
    
//  **************************************************************************** 
    
    private void updateState()
    {
		try 
		{
			state.setAxisXPosition(Double.valueOf(this.txtf_CoordX.getText()));
			state.setAxisYPosition(Double.valueOf(this.txtf_CoordY.getText()));
			state.setAxisZPosition(Double.valueOf(this.txtf_CoordZ.getText()));
			state.setAxisMarkSize(Double.valueOf(this.txtf_Size.getText()));
			intFrame.getView().getDrawingArea().repaint();
		}
		catch (Exception exc) 
		{
			String msg = bundle.getString("dlgAlertMsg2");
			JOptionPane.showMessageDialog(this, msg,
				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			txtf_CoordX.requestFocus();
		} 
    }

//  ****************************************************************************    
} //end       
        
      
         
    