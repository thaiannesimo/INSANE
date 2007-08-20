package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/03/2007
 * @version 14/07/2007
 */
public class DivideEdgesDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;

	private JPanel panelMain = null;
	private JPanel panelButtons = null;
	private JPanel panelFeatures = null;
	private JPanel panelDivide = null;

	private JButton btnOk = null;
	private JButton btnCancel = null;
	private int option_Button = CANCEL_OPTION;

	private JLabel lblDivide = null;
	private JLabel lblSegments = null;

	private JTextField txtfParts = null;

	private int nParts;
	
	private InternalInterface intFrame;
	
	private ResourceBundle bundle;

//  ****************************************************************************	
	
	/** The default constructor. */
	public DivideEdgesDialog(InternalInterface parent)
	{
		this.intFrame = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		initialize();
	}

	/**
	 * This method initializes this
	 * 
	 * @return void
	 */
	private void initialize() {
		this.setResizable(false);
		this.setSize(new Dimension(210, 120));
		this.setLocation(new Point(0, 0));
		this.setModal(true);
	    // {"dlgDivide_msg1", "Dividir"},
		this.setTitle(bundle.getString("dlgDivide_msg1"));
		this.setMaximumSize(new Dimension(210, 120));
		this.setPreferredSize(new Dimension(210, 120));
		this.setMinimumSize(new Dimension(210, 120));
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
			panelMain.setPreferredSize(new Dimension(150, 150));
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
			btnOk.setPreferredSize(new Dimension(85, 25));
			btnOk.setText(bundle.getString("btnOk"));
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
			btnCancel.setPreferredSize(new Dimension(85, 25));
			btnCancel.setText(bundle.getString("btnCancel"));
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
			// {"dlgDivide_msg2", "Segmentos"},
			lblSegments.setText(bundle.getString("dlgDivide_msg2"));
			lblSegments.setPreferredSize(new Dimension(70, 20));
			lblDivide = new JLabel();
			// {"dlgDivide_msg3", "Dividir em"},
			lblDivide.setText(bundle.getString("dlgDivide_msg3"));
			lblDivide.setPreferredSize(new Dimension(65, 20));
			panelFeatures = new JPanel();
			panelFeatures.setPreferredSize(new Dimension(150, 120));
			// {"dlgDivide_msg4", "Caracter�sticas"},
			panelFeatures.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgDivide_msg4")));
			panelFeatures.setLayout(new BoxLayout(getPanelFeatures(), BoxLayout.Y_AXIS));
			panelFeatures.add(getPanelDivide(), null);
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
			txtfParts.setText("10");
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
    			String msg = bundle.getString("dlgAlertMsg7");
    			JOptionPane.showMessageDialog(this, msg,
    					bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
    			txtfParts.requestFocus();
    		}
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
	
	/** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	DivideEdgesDialog app = new DivideEdgesDialog(null);
    	app.validate();
    	app.setVisible(true);
    }
    
//  ****************************************************************************
}// end of this class
