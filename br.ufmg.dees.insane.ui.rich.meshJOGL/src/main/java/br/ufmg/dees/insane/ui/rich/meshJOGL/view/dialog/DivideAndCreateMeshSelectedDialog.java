package br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.consistence.Divisions;
import br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.mesh.MeshConstructor;

public class DivideAndCreateMeshSelectedDialog extends JDialog implements
		ActionListener {

	public DivideAndCreateMeshSelectedDialog(InternalInterface parent,
			boolean modal) {
		super(parent.getOwner(), modal);
		clearAll();
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView())
				.getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView())
				.getControllerJOGL()).getModel();
		this.edge = controller.getSelectedEdgesList().get(0);
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		initComponents();
	}

	private static final long serialVersionUID = 1L;
	
	// labels
	private JLabel label1;
	private JLabel label2;

	// fields
	private DecimalField fieldNumberOfDivisions;
	
	// buttons
	private JButton okButton;
	private JButton closeButton;

	private InternalInterface intFrame;
	private HalfEdgeDataStructure dataStructure;
	private Edge edge;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;
	private ResourceBundle bundle;
	private int nDivisions;

	public void initComponents(){
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(300,150);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgIsoMapping_msg0"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);
				

		// label 1
		label1 = new JLabel();
		label1.setText(bundle.getString("dlgIsoMapping_msg1"));
		label1.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(label1);
		label1.setBounds(20, 30, 150, 25);

		// label 2
		label2 = new JLabel();
		label2.setText(bundle.getString("dlgIsoMapping_msg2"));
		label2.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(label2);
		label2.setBounds(225, 30, 50, 25);

		// field number of divisions
		fieldNumberOfDivisions = new DecimalField();
		fieldNumberOfDivisions.setText("0");
		fieldNumberOfDivisions.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(fieldNumberOfDivisions);
		fieldNumberOfDivisions.setBounds(120, 30, 100, 25);
		fieldNumberOfDivisions.addFocusListener(new FocusListener() {

			public void focusGained(FocusEvent e) {
				fieldNumberOfDivisions.setSelectionStart(0);
				fieldNumberOfDivisions.setSelectionEnd(fieldNumberOfDivisions.getText().length());
			}

			public void focusLost(FocusEvent e) {
				// TODO Auto-generated method stub
			}

		});

		// ok button
		okButton = new JButton();
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(35, 80, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {



				boolean ok = true;
				try {
					nDivisions = Integer.parseInt(fieldNumberOfDivisions.getText());
				} catch (Exception e) {
					nDivisions = 0;
					ok = false;
				}

				if (ok) {
					Divisions.setNumberOfDivisions(edge, nDivisions);
					MeshConstructor meshConstructor = new MeshConstructor(new HalfEdgeDataStructure());
					meshConstructor.meshFromExistingDivisions(dataStructure);
					controller.setModel( meshConstructor.getDataStructure());
					controller.deSelectAll();
					da.recompose();
					da.display();
					clearAll();
					close();
				}
			}
		});


		// close button
		closeButton = new JButton();
		closeButton.setText(bundle.getString("dlgClose"));
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(180, 80, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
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
		 dataStructure = null;
		 edge = null;
		 controller = null;
		 da = null;
		 bundle = null;
		 nDivisions = 0;
		
	}

	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub
		
	}

}
