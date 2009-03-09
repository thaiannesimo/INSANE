/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.drawingAreaJOGL.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;

/**
 * A dialog to scale an object.
 * @author Vilela, Carlos Henrique Belem
 * @since 09 mar 2009
 */
public class ScaleObjectDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelSx;
	private JLabel labelSy;
	private JLabel labelSz;
	private JLabel labelX;
	private JLabel labelY;
	private JLabel labelZ;

	// fields
	private DecimalField fieldSx;
	private DecimalField fieldSy;
	private DecimalField fieldSz;
	private DecimalField fieldX;
	private DecimalField fieldY;
	private DecimalField fieldZ;

	// buttons
	private JButton buttonOk;
	private JButton buttonCancel;

	// check boxes
	private JCheckBox checkBoxUniformScale;

	// panels
	private JPanel panelScaleFactor;
	private JPanel panelBasePoint;

	private InternalInterface intFrame;
	private HalfEdgeDataStructure dataStructure;
	private ControllerJOGL controller;
	private DrawingAreaJOGL da;
	// private GeoJOGLViewState state;

	// array lists
	private ArrayList<Vertex> verticesList = new ArrayList<Vertex>();
	private ArrayList<Edge> edgesList = new ArrayList<Edge>();
	private ArrayList<Face> facesList = new ArrayList<Face>();
	
	private double Sx = 1.0;
	private double Sy = 1.0;
	private double Sz = 1.0;
	private double X = 0.0;
	private double Y = 0.0;
	private double Z = 0.0;

// *****************************************************************************************************************************************

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public ScaleObjectDialog(InternalInterface parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		// this.state = (GeoJOGLViewState) ((IViewJOGL)
		// this.intFrame.getView()).getViewStateJOGL();
		// this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp", intFrame.getOwner().getLocale());
		initComponents();
	}

// *****************************************************************************************************************************************

	/**
	 * Initializes the components of the dialog.
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(250, 210);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Scale Objects");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

// *****************************************************************************************************************************************

		// initializing all the variables
		labelSx = new JLabel();
		labelSy = new JLabel();
		labelSz = new JLabel();
		labelX = new JLabel();
		labelY = new JLabel();
		labelZ = new JLabel();
		fieldSx = new DecimalField();
		fieldSy = new DecimalField();
		fieldSz = new DecimalField();
		fieldX = new DecimalField();
		fieldY = new DecimalField();
		fieldZ = new DecimalField();
		buttonOk = new JButton();
		buttonCancel = new JButton();
		checkBoxUniformScale = new JCheckBox();
		panelScaleFactor = new JPanel();
		panelBasePoint = new JPanel();

		verticesList = controller.getSelectedVerticesList();
		edgesList = controller.getSelectedEdgesList();
		facesList = controller.getSelectedFacesList();

// *****************************************************************************************************************************************

		// panel scale factor
		panelScaleFactor.setLayout(null);
		panelScaleFactor.setBorder(BorderFactory.createTitledBorder(null, "Scale factor", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelScaleFactor.setBounds(5, 5, 230, 80);
		getContentPane().add(panelScaleFactor);
		
		// check box uniform scale
		checkBoxUniformScale.setText("Uniform scale");
		checkBoxUniformScale.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(checkBoxUniformScale);
		checkBoxUniformScale.setBounds(10, 15, 180, 25);
		checkBoxUniformScale.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
			
				if (checkBoxUniformScale.isSelected()) {
					labelSy.setEnabled(false);
					fieldSy.setEnabled(false);
					fieldSy.setText(fieldSx.getText());
					fieldSy.repaint();
					labelSz.setEnabled(false);
					fieldSz.setEnabled(false);
					fieldSz.setText(fieldSx.getText());
					fieldSz.repaint();
					panelScaleFactor.repaint();
				} else {
					labelSy.setEnabled(true);
					fieldSy.setEnabled(true);
					fieldSy.setText(Sy + "");
					fieldSy.repaint();
					labelSz.setEnabled(true);
					fieldSz.setEnabled(true);
					fieldSz.setText(Sz + "");
					fieldSz.repaint();
					panelScaleFactor.repaint();
				}
			}
		});
		
				// label Sx
		labelSx.setText("Sx =");
		labelSx.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(labelSx);
		labelSx.setBounds(10, 45, 40, 25);

		// field Sx
		fieldSx.setText("1.0");
		fieldSx.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(fieldSx);
		fieldSx.setBounds(40, 45, 30, 25);
		
		// label Sy
		labelSy.setText("Sy =");
		labelSy.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(labelSy);
		labelSy.setBounds(80, 45, 40, 25);

		// field Sy
		fieldSy.setText("1.0");
		fieldSy.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(fieldSy);
		fieldSy.setBounds(110, 45, 30, 25);
		
		// label Sz
		labelSz.setText("Sz =");
		labelSz.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(labelSz);
		labelSz.setBounds(150, 45, 40, 25);

		// field Sz
		fieldSz.setText("1.0");
		fieldSz.setFont(new Font("Arial", Font.PLAIN, 11));
		panelScaleFactor.add(fieldSz);
		fieldSz.setBounds(180, 45, 30, 25);
		
// *****************************************************************************************************************************************

		// panel base point
		panelBasePoint.setLayout(null);
		panelBasePoint.setBorder(BorderFactory.createTitledBorder(null, "Base point", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelBasePoint.setBounds(5, 90, 230, 50);
		getContentPane().add(panelBasePoint);

		// label X
		labelX.setText("X =");
		labelX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelBasePoint.add(labelX);
		labelX.setBounds(10, 15, 40, 25);

		// field X
		fieldX.setText("0.0");
		fieldX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelBasePoint.add(fieldX);
		fieldX.setBounds(40, 15, 30, 25);
		
		// label Y
		labelY.setText("Y =");
		labelY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelBasePoint.add(labelY);
		labelY.setBounds(80, 15, 40, 25);

		// field Y
		fieldY.setText("0.0");
		fieldY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelBasePoint.add(fieldY);
		fieldY.setBounds(110, 15, 30, 25);
		
		// label Z
		labelZ.setText("Z =");
		labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelBasePoint.add(labelZ);
		labelZ.setBounds(150, 15, 40, 25);

		// field Z
		fieldZ.setText("0.0");
		fieldZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelBasePoint.add(fieldZ);
		fieldZ.setBounds(180, 15, 30, 25);

// *****************************************************************************************************************************************

		// button ok
		buttonOk = new JButton();
		buttonOk.setText("OK");
		buttonOk.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(buttonOk);
		buttonOk.setBounds(20, 150, 80, 25);
		buttonOk.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {

				Sx = Double.parseDouble(fieldSx.getText().trim());
				Sy = Double.parseDouble(fieldSy.getText().trim());
				Sz = Double.parseDouble(fieldSz.getText().trim());
				X = Double.parseDouble(fieldX.getText().trim());
				Y = Double.parseDouble(fieldY.getText().trim());
				Z = Double.parseDouble(fieldZ.getText().trim());
				
				da.repaint();
				controller.deSelectAll();
				close();

			}
		});
		buttonOk.setEnabled(false);

		// close button
		buttonCancel = new JButton();
		buttonCancel.setText("Cancel");
		buttonCancel.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(buttonCancel);
		buttonCancel.setBounds(140, 150, 80, 25);
		buttonCancel.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});

	} // end of initComponents

// *****************************************************************************************************************************************

	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub

	}

} // end
