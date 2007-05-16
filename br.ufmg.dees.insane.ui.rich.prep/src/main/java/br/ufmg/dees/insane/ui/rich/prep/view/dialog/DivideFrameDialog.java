package br.ufmg.dees.insane.ui.rich.prep.view.dialog;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/03/2007
 */
public class DivideFrameDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;

	private JPanel panelMain = null;
	private JPanel panelButtons = null;
	private JPanel panelFeatures = null;
	private JPanel panelDivide = null;
	private JPanel panelRadioButtons = null;

	private JButton btnOk = null;
	private JButton btnCancel = null;
	private int option_Button = CANCEL_OPTION;

	private JLabel lblDivide = null;
	private JLabel lblSegments = null;

	private JTextField txtfParts = null;

	private JRadioButton rbtnDivide = null;
	private JRadioButton rbtnBreak = null;
	
	private int nParts, divideOption;
	
	private InternalInterface intFrame;

//  ****************************************************************************	
	
	/** The default constructor. */
	public DivideFrameDialog(InternalInterface parent)
	{
		this.intFrame = parent;
		this.divideOption = 2;
		initialize();
	}

	/**
	 * This method initializes this
	 * 
	 * @return void
	 */
	private void initialize() {
		this.setResizable(false);
		this.setSize(new Dimension(210, 180));
		this.setLocation(new Point(0, 0));
		this.setModal(true);
		this.setTitle("Divide Frames");
		this.setMaximumSize(new Dimension(210, 180));
		this.setPreferredSize(new Dimension(210, 180));
		this.setMinimumSize(new Dimension(210, 180));
		this.setContentPane(getPanelMain());
		this.setLocationRelativeTo(intFrame);
		this.validate();
		this.setVisible(true);
		this.setAlwaysOnTop(true);
	}

	/**
	 * This method initializes panelMain
	 * 
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelMain() {
		if (panelMain == null) {
			panelMain = new JPanel();
			panelMain.setPreferredSize(new Dimension(150, 200));
			panelMain.setLayout(new BorderLayout());
			panelMain.add(getPanelButtons(), BorderLayout.SOUTH);
			panelMain.add(getPanelFeatures(), BorderLayout.CENTER);
		}
		return panelMain;
	}

	/**
	 * This method initializes panelButtons	
	 * 	
	 * @return javax.swing.JPanel	
	 */
	private JPanel getPanelButtons() {
		if (panelButtons == null) {
			FlowLayout flowLayout = new FlowLayout();
			flowLayout.setHgap(15);
			panelButtons = new JPanel();
			panelButtons.setLayout(flowLayout);
			panelButtons.setPreferredSize(new Dimension(150, 35));
			panelButtons.add(getBtnOk(), null);
			panelButtons.add(getBtnCancel(), null);
		}
		return panelButtons;
	}

	/**
	 * This method initializes btnOk	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnOk() {
		if (btnOk == null) {
			btnOk = new JButton();
			btnOk.setPreferredSize(new Dimension(75, 25));
			btnOk.setText("Ok");
			btnOk.addActionListener(this);
	        getRootPane().setDefaultButton(btnOk);
		}
		return btnOk;
	}

	/**
	 * This method initializes btnCancel	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnCancel() {
		if (btnCancel == null) {
			btnCancel = new JButton();
			btnCancel.setPreferredSize(new Dimension(75, 25));
			btnCancel.setText("Cancel");
			btnCancel.addActionListener(this);
		}
		return btnCancel;
	}

	/**
	 * This method initializes panelFeatures	
	 * 	
	 * @return javax.swing.JPanel	
	 */
	private JPanel getPanelFeatures() {
		if (panelFeatures == null) {
			lblSegments = new JLabel();
			lblSegments.setText("segments");
			lblSegments.setPreferredSize(new Dimension(60, 20));
			lblDivide = new JLabel();
			lblDivide.setText("Divide into");
			lblDivide.setPreferredSize(new Dimension(65, 20));
			panelFeatures = new JPanel();
			panelFeatures.setPreferredSize(new Dimension(150, 170));
			panelFeatures.setBorder(BorderFactory.createTitledBorder(null, "Features", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", Font.BOLD, 12), new Color(51, 51, 51)));
			panelFeatures.setLayout(new BoxLayout(getPanelFeatures(), BoxLayout.Y_AXIS));
			panelFeatures.add(getPanelDivide(), null);
			panelFeatures.add(getPanelRadioButtons(), null);
		}
		return panelFeatures;
	}

	/**
	 * This method initializes txtfParts	
	 * 	
	 * @return javax.swing.JTextField	
	 */
	private JTextField getTxtfParts() {
		if (txtfParts == null) {
			txtfParts = new JTextField();
			txtfParts.setText("2");
			txtfParts.setPreferredSize(new Dimension(35, 20));
		}
		return txtfParts;
	}

	/**
	 * This method initializes panelDivide	
	 * 	
	 * @return javax.swing.JPanel	
	 */
	private JPanel getPanelDivide() {
		if (panelDivide == null) {
			FlowLayout flowLayout1 = new FlowLayout();
			flowLayout1.setAlignment(FlowLayout.CENTER);
			flowLayout1.setVgap(5);
			panelDivide = new JPanel();
			panelDivide.setPreferredSize(new Dimension(150, 25));
			panelDivide.setLayout(flowLayout1);
			panelDivide.add(lblDivide, null);
			panelDivide.add(getTxtfParts(), null);
			panelDivide.add(lblSegments, null);
		}
		return panelDivide;
	}

	/**
	 * This method initializes panelRadioButtons	
	 * 	
	 * @return javax.swing.JPanel	
	 */
	private JPanel getPanelRadioButtons() {
		if (panelRadioButtons == null) {
			GridLayout gridLayout = new GridLayout();
			gridLayout.setRows(2);
			gridLayout.setColumns(1);
			panelRadioButtons = new JPanel();
			panelRadioButtons.setPreferredSize(new Dimension(150, 40));
			panelRadioButtons.setLayout(gridLayout);
	        ButtonGroup btn_grupo = new ButtonGroup();
            btn_grupo.add(getRbtnDivide());
            btn_grupo.add(getRbtnDivide());
            btn_grupo.add(getRbtnBreak());
			panelRadioButtons.add(getRbtnDivide(), null);
			panelRadioButtons.add(getRbtnBreak(), null);
		}
		return panelRadioButtons;
	}

	/**
	 * This method initializes rbtnDivide	
	 * 	
	 * @return javax.swing.JRadioButton	
	 */
	private JRadioButton getRbtnDivide() {
		if (rbtnDivide == null) {
			rbtnDivide = new JRadioButton();
			rbtnDivide.setToolTipText("");
			rbtnDivide.setText("Only insert nodes");
			rbtnDivide.addActionListener(this);
		}
		return rbtnDivide;
	}

	/**
	 * This method initializes rbtnBreak	
	 * 	
	 * @return javax.swing.JRadioButton	
	 */
	private JRadioButton getRbtnBreak() {
		if (rbtnBreak == null) {
			rbtnBreak = new JRadioButton();
			rbtnBreak.setSelected(true);
			rbtnBreak.setText("Break at nodes intersections");
			rbtnBreak.setToolTipText("");
			rbtnBreak.addActionListener(this);
		}
		return rbtnBreak;
	}
	
//  ****************************************************************************	
    
	public void actionPerformed(ActionEvent e) {
        
        if(e.getSource() == btnOk)
        {
    		try 
    		{
    			nParts = Integer.valueOf(this.txtfParts.getText());
    			this.option_Button = OK_OPTION;
    			this.setVisible(false);
    		}
    		catch (Exception exc) 
    		{
    			String msg = "The value is not a integer.";
    			JOptionPane.showMessageDialog(this, msg,
    					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    			txtfParts.requestFocus();
    		}
        }
        else if (e.getSource() == rbtnDivide)
        {
        	this.divideOption = 1;
        }
        else if (e.getSource() == rbtnBreak)
        {
        	this.divideOption = 2;
        }
        else
        {
        	this.option_Button = CANCEL_OPTION;
        	this.nParts = 0;
        	this.setVisible(false);
        }
    }
	
//	****************************************************************************
	
	/** Return the button (Ok or Cancel) that was pressed. */
    public int getOptionButton()
    {
    	return this.option_Button;
    }   	
	
//  ****************************************************************************	
	
	/** Return the number of divisions. */
	public int getNumDivisions()
	{
		return this.nParts;
	}	
	
//  ****************************************************************************	
	
	/** Retun the division type: divide only or divide and break. */
	public int getDivideType()
	{
		return this.divideOption;
	}

//  ****************************************************************************
	
	/** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	DivideFrameDialog app = new DivideFrameDialog(null);
    	app.validate();
    	app.setVisible(true);
    }
    
//  ****************************************************************************
}// end of this class
