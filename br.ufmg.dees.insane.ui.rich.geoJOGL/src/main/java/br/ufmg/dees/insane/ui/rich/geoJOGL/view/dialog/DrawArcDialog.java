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

package br.ufmg.dees.insane.ui.rich.geoJOGL.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.EulerOperatorMVFS;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A dialog to draw an arc ---> CENTER - START - END. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 03 dez 2008
 */
public class DrawArcDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelVStartID;
	private JLabel labelVStartCoordX;
	private JLabel labelVStartCoordY;
	private JLabel labelVStartCoordZ;
	private JLabel labelVEndID;
	private JLabel labelVEndCoordX;
	private JLabel labelVEndCoordY;
	private JLabel labelVEndCoordZ;
	private JLabel labelVCenterID;
	private JLabel labelVCenterCoordX;
	private JLabel labelVCenterCoordY;
	private JLabel labelVCenterCoordZ;

	// fields
	private DecimalField fieldVStartID;
	private DecimalField fieldVStartCoordX;
	private DecimalField fieldVStartCoordY;
	private DecimalField fieldVStartCoordZ;
	private DecimalField fieldVEndID;
	private DecimalField fieldVEndCoordX;
	private DecimalField fieldVEndCoordY;
	private DecimalField fieldVEndCoordZ;
	private DecimalField fieldVCenterID;
	private DecimalField fieldVCenterCoordX;
	private DecimalField fieldVCenterCoordY;
	private DecimalField fieldVCenterCoordZ;

	// buttons
	private JButton okButton;
	private JButton closeButton;
	
	// check boxes
	private JCheckBox closePolyCheckBox;
	private JCheckBox makeFaceCheckBox;

	// radio buttons
	private JRadioButton existingVStartRadioButton;
	private JRadioButton newVStartRadioButton;
	private JRadioButton existingVEndRadioButton;
	private JRadioButton newVEndRadioButton;
	private JRadioButton existingVCenterRadioButton;
	private JRadioButton newVCenterRadioButton;

	// panels
	private JPanel panelVertex1;
	private JPanel panelVertex2;
	private JPanel panelVertex3;

	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
//	private GeoJOGLViewState state;

	private String vStartID;
	private IPoint3d vStartCoords;
	private Vertex vStart;
	private String vEndID;
	private IPoint3d vEndCoords;
	private Vertex vEnd;
	private String vCenterID;
	private IPoint3d vCenterCoords;
	private Vertex vCenter;
	
	private boolean verify;

	// ************************************************************************************************************************************
	
	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public DrawArcDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.dataStructure = ((GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
//		this.state = (GeoJOGLViewState) ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		// ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp",
		// intFrame.getOwner().getLocale());
		initComponents();
	}

	// ************************************************************************************************************************************

	/**
	 * Initializes the components of the dialog.
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(450, 268);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Draw Arc");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

	// ************************************************************************************************************************************
		
		// panel vertex 1
		panelVertex1 = new JPanel();
		panelVertex1.setLayout(null);
		panelVertex1.setBorder(BorderFactory.createTitledBorder(null, "Start", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertex1.setBounds(5, 5, 140, 170);
		getContentPane().add(panelVertex1);

		// label vertex 1 ID
		labelVStartID = new JLabel();
		labelVStartID.setText("Vertex ID");
		labelVStartID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(labelVStartID);
		labelVStartID.setBounds(10, 38, 65, 25);

		// field vertex 1 ID
		fieldVStartID = new DecimalField();
		fieldVStartID.setText("0");
		fieldVStartID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(fieldVStartID);
		fieldVStartID.setBounds(80, 38, 50, 25);

		// label vertex 1 coordinate X
		labelVStartCoordX = new JLabel();
		labelVStartCoordX.setText("Coordinate X");
		labelVStartCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(labelVStartCoordX);
		labelVStartCoordX.setBounds(10, 85, 65, 25);

		// field vertex 1 coordinate X
		fieldVStartCoordX = new DecimalField();
		fieldVStartCoordX.setText("0.0");
		fieldVStartCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(fieldVStartCoordX);
		fieldVStartCoordX.setBounds(80, 85, 50, 25);

		// label vertex 1 coordinate Y
		labelVStartCoordY = new JLabel();
		labelVStartCoordY.setText("Coordinate Y");
		labelVStartCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(labelVStartCoordY);
		labelVStartCoordY.setBounds(10, 110, 65, 25);

		// field vertex 1 coordinate Y
		fieldVStartCoordY = new DecimalField();
		fieldVStartCoordY.setText("0.0");
		fieldVStartCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(fieldVStartCoordY);
		fieldVStartCoordY.setBounds(80, 110, 50, 25);

		// label vertex 1 coordinate Z
		labelVStartCoordZ = new JLabel();
		labelVStartCoordZ.setText("Coordinate Z");
		labelVStartCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(labelVStartCoordZ);
		labelVStartCoordZ.setBounds(10, 135, 65, 25);

		// field vertex 1 coordinate Z
		fieldVStartCoordZ = new DecimalField();
		fieldVStartCoordZ.setText("0.0");
		fieldVStartCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex1.add(fieldVStartCoordZ);
		fieldVStartCoordZ.setBounds(80, 135, 50, 25);

	// ************************************************************************************************************************************
		
		// panel vertex 2
		panelVertex2 = new JPanel();
		panelVertex2.setLayout(null);
		panelVertex2.setBorder(BorderFactory.createTitledBorder(null, "End", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertex2.setBounds(150, 5, 140, 170);
		getContentPane().add(panelVertex2);

		// label vertex 2 ID
		labelVEndID = new JLabel();
		labelVEndID.setText("Vertex ID");
		labelVEndID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(labelVEndID);
		labelVEndID.setBounds(10, 38, 65, 25);

		// field vertex 2 ID
		fieldVEndID = new DecimalField();
		fieldVEndID.setText("0");
		fieldVEndID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(fieldVEndID);
		fieldVEndID.setBounds(80, 38, 50, 25);

		// label vertex 2 coordinate X
		labelVEndCoordX = new JLabel();
		labelVEndCoordX.setText("Coordinate X");
		labelVEndCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(labelVEndCoordX);
		labelVEndCoordX.setBounds(10, 85, 65, 25);

		// field vertex 2 coordinate X
		fieldVEndCoordX = new DecimalField();
		fieldVEndCoordX.setText("0.0");
		fieldVEndCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(fieldVEndCoordX);
		fieldVEndCoordX.setBounds(80, 85, 50, 25);

		// label vertex 2 coordinate Y
		labelVEndCoordY = new JLabel();
		labelVEndCoordY.setText("Coordinate Y");
		labelVEndCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(labelVEndCoordY);
		labelVEndCoordY.setBounds(10, 110, 65, 25);

		// field vertex 2 coordinate Y
		fieldVEndCoordY = new DecimalField();
		fieldVEndCoordY.setText("0.0");
		fieldVEndCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(fieldVEndCoordY);
		fieldVEndCoordY.setBounds(80, 110, 50, 25);

		// label vertex 2 coordinate Z
		labelVEndCoordZ = new JLabel();
		labelVEndCoordZ.setText("Coordinate Z");
		labelVEndCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(labelVEndCoordZ);
		labelVEndCoordZ.setBounds(10, 135, 65, 25);

		// field vertex 2 coordinate Z
		fieldVEndCoordZ = new DecimalField();
		fieldVEndCoordZ.setText("0.0");
		fieldVEndCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex2.add(fieldVEndCoordZ);
		fieldVEndCoordZ.setBounds(80, 135, 50, 25);

	// ************************************************************************************************************************************
		
		// panel vertex 3
		panelVertex3 = new JPanel();
		panelVertex3.setLayout(null);
		panelVertex3.setBorder(BorderFactory.createTitledBorder(null, "Center", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertex3.setBounds(295, 5, 140, 170);
		getContentPane().add(panelVertex3);

		// label vertex 3 ID
		labelVCenterID = new JLabel();
		labelVCenterID.setText("Vertex ID");
		labelVCenterID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex3.add(labelVCenterID);
		labelVCenterID.setBounds(10, 38, 65, 25);

		// field vertex 3 ID
		fieldVCenterID = new DecimalField();
		fieldVCenterID.setText("0");
		fieldVCenterID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex3.add(fieldVCenterID);
		fieldVCenterID.setBounds(80, 38, 50, 25);

		// label vertex 3 coordinate X
		labelVCenterCoordX = new JLabel();
		labelVCenterCoordX.setText("Coordinate X");
		labelVCenterCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex3.add(labelVCenterCoordX);
		labelVCenterCoordX.setBounds(10, 85, 65, 25);

		// field vertex 3 coordinate X
		fieldVCenterCoordX = new DecimalField();
		fieldVCenterCoordX.setText("0.0");
		fieldVCenterCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex3.add(fieldVCenterCoordX);
		fieldVCenterCoordX.setBounds(80, 85, 50, 25);

		// label vertex 3 coordinate Y
		labelVCenterCoordY = new JLabel();
		labelVCenterCoordY.setText("Coordinate Y");
		labelVCenterCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex3.add(labelVCenterCoordY);
		labelVCenterCoordY.setBounds(10, 110, 65, 25);

		// field vertex 3 coordinate Y
		fieldVCenterCoordY = new DecimalField();
		fieldVCenterCoordY.setText("0.0");
		fieldVCenterCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex3.add(fieldVCenterCoordY);
		fieldVCenterCoordY.setBounds(80, 110, 50, 25);

		// label vertex 3 coordinate Z
		labelVCenterCoordZ = new JLabel();
		labelVCenterCoordZ.setText("Coordinate Z");
		labelVCenterCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex3.add(labelVCenterCoordZ);
		labelVCenterCoordZ.setBounds(10, 135, 65, 25);

		// field vertex 3 coordinate Z
		fieldVCenterCoordZ = new DecimalField();
		fieldVCenterCoordZ.setText("0.0");
		fieldVCenterCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertex3.add(fieldVCenterCoordZ);
		fieldVCenterCoordZ.setBounds(80, 135, 50, 25);

	// ************************************************************************************************************************************
		
		// ok button
		okButton = new JButton();
		okButton.setText("OK");
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(108, 210, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				if (existingVStartRadioButton.isSelected()) {
					vStart = null;
					vStartID = fieldVStartID.getText().trim();

					for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
						if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getId().trim()).equals(vStartID.trim())) {
							vStart = dataStructure.getPlanarSubdivision().getVertexList().get(i);
							vStartCoords = vStart.getCoords();
						}
					}
				}
				if (existingVEndRadioButton.isSelected()) {
					vEnd = null;
					vEndID = fieldVEndID.getText().trim();

					for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
						if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getId().trim()).equals(vEndID.trim())) {
							vEnd = dataStructure.getPlanarSubdivision().getVertexList().get(i);
							vEndCoords = vEnd.getCoords();
						}
					}
				}
				if (existingVCenterRadioButton.isSelected()) {
					vCenter = null;
					vCenterID = fieldVCenterID.getText().trim();

					for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
						if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getId().trim()).equals(vCenterID.trim())) {
							vCenter = dataStructure.getPlanarSubdivision().getVertexList().get(i);
							vCenterCoords = vCenter.getCoords();
						}
					}
				}
				if (newVStartRadioButton.isSelected()) {
					double x = Double.parseDouble(fieldVStartCoordX.getText());
					double y = Double.parseDouble(fieldVStartCoordY.getText());
					double z = Double.parseDouble(fieldVStartCoordZ.getText());

					vStartCoords = new IPoint3d(x, y, z);

					if (dataStructure.getPlanarSubdivision().getVertexList().size() == 0) {
						EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
						opMVFS.addVertex(vStartCoords);
					} else {
						if (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
							if ((dataStructure.getPlanarSubdivision().getFaceList().getFirst().getId()) == null) {
								dataStructure.getPlanarSubdivision().getFaceList().removeFirst();
							}
						}

						EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
						opMV.addVertex(vStartCoords);
						if (opMV.getMessage() != null) {
							JOptionPane.showMessageDialog(intFrame, opMV.getMessage(), "Ooops...", 2);
						}
					}
					vStart = dataStructure.getVertex(vStartCoords);
				}
				if (newVEndRadioButton.isSelected()) {
					double x = Double.parseDouble(fieldVEndCoordX.getText());
					double y = Double.parseDouble(fieldVEndCoordY.getText());
					double z = Double.parseDouble(fieldVEndCoordZ.getText());

					vEndCoords = new IPoint3d(x, y, z);

					if (dataStructure.getPlanarSubdivision().getVertexList().size() == 0) {
						EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
						opMVFS.addVertex(vEndCoords);
					} else {
						if (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
							if ((dataStructure.getPlanarSubdivision().getFaceList().getFirst().getId()) == null) {
								dataStructure.getPlanarSubdivision().getFaceList().removeFirst();
							}
						}

						EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
						opMV.addVertex(vEndCoords);
						if (opMV.getMessage() != null) {
							JOptionPane.showMessageDialog(intFrame, opMV.getMessage(), "Ooops...", 2);
						}
					}
					vEnd = dataStructure.getVertex(vEndCoords);
				}
				if (newVCenterRadioButton.isSelected()) {
					double x = Double.parseDouble(fieldVCenterCoordX.getText());
					double y = Double.parseDouble(fieldVCenterCoordY.getText());
					double z = Double.parseDouble(fieldVCenterCoordZ.getText());

					vCenterCoords = new IPoint3d(x, y, z);
					if (dataStructure.getPlanarSubdivision().getVertexList().size() == 0) {
						EulerOperatorMVFS opMVFS = new EulerOperatorMVFS(dataStructure);
						opMVFS.addVertex(vCenterCoords);
					} else {
						if (dataStructure.getPlanarSubdivision().getFaceList().size() != 0) {
							if ((dataStructure.getPlanarSubdivision().getFaceList().getFirst().getId()) == null) {
								dataStructure.getPlanarSubdivision().getFaceList().removeFirst();
							}
						}

						EulerOperatorMV opMV = new EulerOperatorMV(dataStructure);
						opMV.addVertex(vCenterCoords);
						if (opMV.getMessage() != null) {
							JOptionPane.showMessageDialog(intFrame, opMV.getMessage(), "Ooops...", 2);
						}
					}
					vCenter = dataStructure.getVertex(vCenterCoords);
				}

				verify();
				if (verify) {
					create();
					clearAll();
					repaintAll();
				} else {
					dataStructure.removeVertexList(vStart);
					dataStructure.removeVertexList(vEnd);
					dataStructure.removeVertexList(vCenter);
				}
				
			}
		});

	// ************************************************************************************************************************************
		
		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(253, 210, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				clearAll();
				close();
			}
		});

	// ************************************************************************************************************************************
		
		// "close polygon?" check box
		closePolyCheckBox = new JCheckBox();
		closePolyCheckBox.setText("Make circular region (closed polygon)");
		closePolyCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closePolyCheckBox);
		closePolyCheckBox.setBounds(10, 180, 250, 25);
		closePolyCheckBox.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (closePolyCheckBox.isSelected()) {
					makeFaceCheckBox.setEnabled(true);
				}
				if (!closePolyCheckBox.isSelected()) {
					makeFaceCheckBox.setSelected(false);
					makeFaceCheckBox.setEnabled(false);
				}
			}
		});

	// ************************************************************************************************************************************
		
		// "make face?" check box
		makeFaceCheckBox = new JCheckBox();
		makeFaceCheckBox.setText("Fill polygon (make face)");
		makeFaceCheckBox.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(makeFaceCheckBox);
		makeFaceCheckBox.setBounds(295, 180, 250, 25);

	// ************************************************************************************************************************************
		
		// use existing vertex 1 radio button
		existingVStartRadioButton = new JRadioButton();
		existingVStartRadioButton.setText("Use existing vertex");
		existingVStartRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		existingVStartRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		existingVStartRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (existingVStartRadioButton.isSelected()) {
					newVStartRadioButton.setSelected(false);
					labelVStartCoordX.setEnabled(false);
					fieldVStartCoordX.setEnabled(false);
					labelVStartCoordY.setEnabled(false);
					fieldVStartCoordY.setEnabled(false);
					labelVStartCoordZ.setEnabled(false);
					fieldVStartCoordZ.setEnabled(false);
					labelVStartID.setEnabled(true);
					fieldVStartID.setEnabled(true);
				}
			}
		});
		existingVStartRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelVertex1.add(existingVStartRadioButton);
		existingVStartRadioButton.setBounds(5, 15, 130, 20);

		// create new vertex 1 radio button
		newVStartRadioButton = new JRadioButton();
		newVStartRadioButton.setText("Create new vertex");
		newVStartRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		newVStartRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		newVStartRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (newVStartRadioButton.isSelected()) {
					existingVStartRadioButton.setSelected(false);
					labelVStartID.setEnabled(false);
					fieldVStartID.setEnabled(false);
					labelVStartCoordX.setEnabled(true);
					fieldVStartCoordX.setEnabled(true);
					labelVStartCoordY.setEnabled(true);
					fieldVStartCoordY.setEnabled(true);
					labelVStartCoordZ.setEnabled(true);
					fieldVStartCoordZ.setEnabled(true);
				}
			}
		});
		newVStartRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelVertex1.add(newVStartRadioButton);
		newVStartRadioButton.setBounds(5, 65, 130, 20);
		
		// use existing vertex 2 radio button
		existingVEndRadioButton = new JRadioButton();
		existingVEndRadioButton.setText("Use existing vertex");
		existingVEndRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		existingVEndRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		existingVEndRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (existingVEndRadioButton.isSelected()) {
					newVEndRadioButton.setSelected(false);
					labelVEndCoordX.setEnabled(false);
					fieldVEndCoordX.setEnabled(false);
					labelVEndCoordY.setEnabled(false);
					fieldVEndCoordY.setEnabled(false);
					labelVEndCoordZ.setEnabled(false);
					fieldVEndCoordZ.setEnabled(false);
					labelVEndID.setEnabled(true);
					fieldVEndID.setEnabled(true);
				}
			}
		});
		existingVEndRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelVertex2.add(existingVEndRadioButton);
		existingVEndRadioButton.setBounds(5, 15, 130, 20);

		// create new vertex 2 radio button
		newVEndRadioButton = new JRadioButton();
		newVEndRadioButton.setText("Create new vertex");
		newVEndRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		newVEndRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		newVEndRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (newVEndRadioButton.isSelected()) {
					existingVEndRadioButton.setSelected(false);
					labelVEndID.setEnabled(false);
					fieldVEndID.setEnabled(false);
					labelVEndCoordX.setEnabled(true);
					fieldVEndCoordX.setEnabled(true);
					labelVEndCoordY.setEnabled(true);
					fieldVEndCoordY.setEnabled(true);
					labelVEndCoordZ.setEnabled(true);
					fieldVEndCoordZ.setEnabled(true);
				}
			}
		});
		newVEndRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelVertex2.add(newVEndRadioButton);
		newVEndRadioButton.setBounds(5, 65, 130, 20);
		
		// use existing vertex 3 radio button
		existingVCenterRadioButton = new JRadioButton();
		existingVCenterRadioButton.setText("Use existing vertex");
		existingVCenterRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		existingVCenterRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		existingVCenterRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (existingVCenterRadioButton.isSelected()) {
					newVCenterRadioButton.setSelected(false);
					labelVCenterCoordX.setEnabled(false);
					fieldVCenterCoordX.setEnabled(false);
					labelVCenterCoordY.setEnabled(false);
					fieldVCenterCoordY.setEnabled(false);
					labelVCenterCoordZ.setEnabled(false);
					fieldVCenterCoordZ.setEnabled(false);
					labelVCenterID.setEnabled(true);
					fieldVCenterID.setEnabled(true);
				}
			}
		});
		existingVCenterRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelVertex3.add(existingVCenterRadioButton);
		existingVCenterRadioButton.setBounds(5, 15, 130, 20);

		// create new vertex 3 radio button
		newVCenterRadioButton = new JRadioButton();
		newVCenterRadioButton.setText("Create new vertex");
		newVCenterRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		newVCenterRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		newVCenterRadioButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (newVCenterRadioButton.isSelected()) {
					existingVCenterRadioButton.setSelected(false);
					labelVCenterID.setEnabled(false);
					fieldVCenterID.setEnabled(false);
					labelVCenterCoordX.setEnabled(true);
					fieldVCenterCoordX.setEnabled(true);
					labelVCenterCoordY.setEnabled(true);
					fieldVCenterCoordY.setEnabled(true);
					labelVCenterCoordZ.setEnabled(true);
					fieldVCenterCoordZ.setEnabled(true);
				}
			}
		});
		newVCenterRadioButton.setMargin(new Insets(0, 0, 0, 0));
		panelVertex3.add(newVCenterRadioButton);
		newVCenterRadioButton.setBounds(5, 65, 130, 20);
		
	// ************************************************************************************************************************************
		
		// initial selection on "existing vertices"
		newVStartRadioButton.setSelected(false);
		labelVStartCoordX.setEnabled(false);
		fieldVStartCoordX.setEnabled(false);
		labelVStartCoordY.setEnabled(false);
		fieldVStartCoordY.setEnabled(false);
		labelVStartCoordZ.setEnabled(false);
		fieldVStartCoordZ.setEnabled(false);
		existingVStartRadioButton.setSelected(true);
		labelVStartID.setEnabled(true);
		fieldVStartID.setEnabled(true);

		newVEndRadioButton.setSelected(false);
		labelVEndCoordX.setEnabled(false);
		fieldVEndCoordX.setEnabled(false);
		labelVEndCoordY.setEnabled(false);
		fieldVEndCoordY.setEnabled(false);
		labelVEndCoordZ.setEnabled(false);
		fieldVEndCoordZ.setEnabled(false);
		existingVEndRadioButton.setSelected(true);
		labelVEndID.setEnabled(true);
		fieldVEndID.setEnabled(true);
		
		newVCenterRadioButton.setSelected(false);
		labelVCenterCoordX.setEnabled(false);
		fieldVCenterCoordX.setEnabled(false);
		labelVCenterCoordY.setEnabled(false);
		fieldVCenterCoordY.setEnabled(false);
		labelVCenterCoordZ.setEnabled(false);
		fieldVCenterCoordZ.setEnabled(false);
		existingVCenterRadioButton.setSelected(true);
		labelVCenterID.setEnabled(true);
		fieldVCenterID.setEnabled(true);
		
		// initial: "close polygon" not selected and "make face" disabled
		closePolyCheckBox.setSelected(false);
		makeFaceCheckBox.setSelected(false);
		makeFaceCheckBox.setEnabled(false);
		
		JOptionPane.showMessageDialog(intFrame, "The distance between the center and the "
				+ "start and end vertices must be equal!\nOtherwise, use either the methods "
				+ "'Draw Cubic Arc' or 'Draw Quadratic Arc'.", "Important", 1);
		
	} // end of initComponents

	// ************************************************************************************************************************************
	
	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) { }

	// ************************************************************************************************************************************
	
	/**
	 * This method creates the new edge.
	 */
	private void create() {
		// this is an auxiliar point to help the mapping process while creating the arc
		IPoint3d aux = new IPoint3d(vCenter.getCoords().getX() + 15.0, vCenter.getCoords().getY(), vCenter.getCoords().getZ());	
		
		if ((vStart != vEnd) & (vStart != null) & (vEnd != null)) {
			Arc curve = new Arc(vCenter.getCoords(), vStart.getCoords(), vEnd.getCoords(), aux);
											
			EulerOperatorME opME = new EulerOperatorME(dataStructure);
			opME.addEdge(vStart, vEnd, curve);
			
			if (opME.getMessage() == null) {
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
				((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	
			} else {
				JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
			}			
		}
		
		if (makeFaceCheckBox.isSelected()) {
			makeFace();
		} else if (closePolyCheckBox.isSelected()) {
			closePoly();
		}
	}

	// ************************************************************************************************************************************
	
	/**
	 * Clears and repaints all fields.
	 */
	private void repaintAll() {
		fieldVStartCoordX.setText("0.0");
		fieldVStartCoordY.setText("0.0");
		fieldVStartCoordZ.setText("0.0");
		fieldVStartID.setText("0");
		fieldVEndCoordX.setText("0.0");
		fieldVEndCoordY.setText("0.0");
		fieldVEndCoordZ.setText("0.0");
		fieldVEndID.setText("0");
		fieldVCenterCoordX.setText("0.0");
		fieldVCenterCoordY.setText("0.0");
		fieldVCenterCoordZ.setText("0.0");
		fieldVCenterID.setText("0");

		fieldVStartCoordX.repaint();
		fieldVStartCoordY.repaint();
		fieldVStartCoordZ.repaint();
		fieldVStartID.repaint();
		fieldVEndCoordX.repaint();
		fieldVEndCoordY.repaint();
		fieldVEndCoordZ.repaint();
		fieldVEndID.repaint();
		fieldVCenterCoordX.repaint();
		fieldVCenterCoordY.repaint();
		fieldVCenterCoordZ.repaint();
		fieldVCenterID.repaint();

		//panelVertex1.repaint();
		//panelVertex2.repaint();
		//panelVertex3.repaint();
	}
	
	// ************************************************************************************************************************************

	/**
	 * Clears the initial variables. 
	 */
	private void clearAll() {
		vStartCoords = null;
		vEndCoords = null;
		vCenterCoords = null;
		vStart = null;
		vEnd = null;
		vCenter = null;
		verify = false;
	}

	// ************************************************************************************************************************************
	
	/**
	 * Closes the polygon as a circular region.
	 */
	private void closePoly() {
		EulerOperatorME opME = new EulerOperatorME(dataStructure);
		opME.addEdge(vStart, vCenter);
		opME.addEdge(vEnd, vCenter);
		if (opME.getMessage() == null) {
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	
		} else {
			JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
		}
	}
	
	// ************************************************************************************************************************************
	
	/**
	 * Makes a face using the circular region.
	 */
	private void makeFace() {
		EulerOperatorME opME = new EulerOperatorME(dataStructure);
		opME.addEdge(vStart, vCenter);
		opME.addEdge(vEnd, vCenter);
		if (opME.getMessage() != null) {
			JOptionPane.showMessageDialog(intFrame, opME.getMessage(), "Ooops...", 2);
		}
		
		ArrayList<Edge> eList = new ArrayList<Edge>();
		int i = dataStructure.getEdgesList().size();
		eList.add(dataStructure.getEdgesList().get(i - 1));
		eList.add(dataStructure.getEdgesList().get(i - 2));
		eList.add(dataStructure.getEdgesList().get(i - 3));
		
		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		heList = dataStructure.getHalfEdgesToFace(eList);
		
		EulerOperatorMF opMF = new EulerOperatorMF(dataStructure);
		opMF.addFace(heList);
		if (opMF.getMessage() == null) {
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().setDataStructure(dataStructure);
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getFacesComposer().compose();
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getEdgesComposer().compose();
			((GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getVertexComposer().compose();
			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	
		} else {
			JOptionPane.showMessageDialog(intFrame, opMF.getMessage(), "Ooops...", 2);
		}
		
	}
	
	// ************************************************************************************************************************************
	
	/**
	 * Verifies if the distances between the pairs [center-start] and [center-end] are equals.
	 * If not, it shows a message to the user reporting this.
	 */
	private void verify() {
		double distCS = vCenterCoords.distance(vStartCoords);
		double distCE = vCenterCoords.distance(vEndCoords);
		if (distCS == distCE) {
			verify = true;			
		} else {
			JOptionPane.showMessageDialog(intFrame, "Distance CENTER-START = " + distCS + "\n" + "Distance CENTER-END = " + distCE 
					+ "\n\n" + "The distances between the pairs [center-start]\nand [center-end] are different!", "Ooops...", 2);
			//JOptionPane.showConfirmDialog(intFrame, "Do you want to create an edge using these vertices anyway?");
		}
	}

} // end
