package br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.view.InternalInterface;

public class GeneratingCavendishhDialog extends JDialog implements ActionListener, Runnable {

	private CavendishDialog 					dlg;
	private InternalInterface			intFrame;
	private ResourceBundle				bundle;

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	/**
	 * @param parent .
	 * @param dlg .
	 * @param modal .
	 */
	public GeneratingCavendishhDialog(InternalInterface parent, CavendishDialog dlg, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.dlg = dlg;
		//this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
	}

	public void run() {
		initComponents();		
	}

	// labels
	private JLabel label1;

	// buttons
	private JButton cancelButton;

	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(300, 175);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// label 1
		label1 = new JLabel();
		label1.setText("Generating Mesh...");
		label1.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(label1);
		label1.setBounds(20, 30, 150, 25);

		// close button
		cancelButton = new JButton();
		cancelButton.setText("Cancel");
		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(cancelButton);
		cancelButton.setBounds(107, 105, 80, 25);
		cancelButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				dlg.cancel();
				clearAll();
				close();
			}
		});

	}


	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/**
	 * Clears the initial variables.
	 */
	private void clearAll() {
		intFrame = null;
		bundle = null;

	}

	/* 
	 * 
	 */
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub

	}

}
