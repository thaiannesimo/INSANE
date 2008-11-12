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
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A dialog to list the number of vertices, edges and faces in the planar subdivision. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 07 nov 2008
 */
public class VertexInfoDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelEnterID;
	private JLabel labelX;
	private JLabel labelY;
	private JLabel labelZ;
	private JLabel labelEnterX;
	private JLabel labelEnterY;
	private JLabel labelEnterZ;
	private JLabel labelID;

	// fields
	private DecimalField fieldEnterID;
	private DecimalField fieldEnterX;
	private DecimalField fieldEnterY;
	private DecimalField fieldEnterZ;
	
	// buttons
	private JButton getVertexCoordsButton;
	private JButton getVertexIDButton;
	private JButton closeButton;

	// panels
	private JPanel panelVertexCoords;
	private JPanel panelVertexID;
	
	private IPoint3d zero = new IPoint3d();
	private Vertex vertex = new Vertex(null, zero);

	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLViewState state;

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public VertexInfoDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.dataStructure = ((GeoJOGLPrepController) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.state = (GeoJOGLViewState) ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		// ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp",
		// intFrame.getOwner().getLocale());
		initComponents();
	}

	// ****************************************************************************

	/**
	 * Initializes the components of the dialog.
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		Dimension dim = new Dimension(280, 220);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Vertex Info");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// vertex coords panel
		panelVertexCoords = new JPanel();
		panelVertexCoords.setLayout(null);
		panelVertexCoords.setBorder(BorderFactory.createTitledBorder(null, "Vertex Coords", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertexCoords.setBounds(5, 5, 130, 150);
		getContentPane().add(panelVertexCoords);

		// enter vertex ID label
		labelEnterID = new JLabel();
		labelEnterID.setText("Vertex ID");
		labelEnterID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexCoords.add(labelEnterID);
		labelEnterID.setBounds(10, 15, 50, 25);
		
		// enter ID field
		fieldEnterID = new DecimalField();
		fieldEnterID.setText("0");
		fieldEnterID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexCoords.add(fieldEnterID);
		fieldEnterID.setBounds(65, 15, 50, 25);
		
		// get coords button
		getVertexCoordsButton = new JButton();
		getVertexCoordsButton.setText("get coordinates");
		getVertexCoordsButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexCoords.add(getVertexCoordsButton);
		getVertexCoordsButton.setBounds(5, 45, 120, 25);
		getVertexCoordsButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				vertex = null;
				int vertexIDNum = (int) (Double.parseDouble(fieldEnterID.getText()));
				String vertexID = (String) (vertexIDNum + "");
				
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getId().trim()).equals(vertexID.trim())) {
						vertex = dataStructure.getPlanarSubdivision().getVertexList().get(i);
					} 
				}
				
				if ((vertexIDNum <= 0) | (vertexIDNum > dataStructure.getPlanarSubdivision().getVertexList().size())) {
					//JOptionPane.showMessageDialog(intFrame, "This vertex doesn't exist!", "Ooops...", 0);
					labelX.setText("X : " + null);
					labelY.setText("Y : " + null);
					labelZ.setText("Z : " + null);
					labelX.repaint();
					labelY.repaint();
					labelZ.repaint();
				} else {
					labelX.setText("X : " + vertex.getCoords().getX());
					labelY.setText("Y : " + vertex.getCoords().getY());
					labelZ.setText("Z : " + vertex.getCoords().getZ());
					labelX.repaint();
					labelY.repaint();
					labelZ.repaint();
				}
								
			}
		});

		// X coordinate label
		labelX = new JLabel();
		labelX.setText("X : " + null);
		labelX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexCoords.add(labelX);
		labelX.setBounds(50, 75, 80, 25);
		panelVertexCoords.updateUI();

		// Y coordinate label
		labelY = new JLabel();
		labelY.setText("Y : " + null);
		labelY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexCoords.add(labelY);
		labelY.setBounds(50, 100, 80, 25);
		panelVertexCoords.updateUI();
		
		// Z coordinate label
		labelZ = new JLabel();
		labelZ.setText("Z : " + null);
		labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexCoords.add(labelZ);
		labelZ.setBounds(50, 125, 80, 25);
		panelVertexCoords.updateUI();
			
		// vertex ID panel
		panelVertexID = new JPanel();
		panelVertexID.setLayout(null);
		panelVertexID.setBorder(BorderFactory.createTitledBorder(null, "Vertex ID", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertexID.setBounds(140, 5, 130, 150);
		getContentPane().add(panelVertexID);

		// enter coord X label
		labelEnterX = new JLabel();
		labelEnterX.setText("Coord X");
		labelEnterX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexID.add(labelEnterX);
		labelEnterX.setBounds(10, 15, 50, 25);
		
		// enter coord X field
		fieldEnterX = new DecimalField();
		fieldEnterX.setText("0.0");
		fieldEnterX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexID.add(fieldEnterX);
		fieldEnterX.setBounds(65, 15, 50, 25);
		
		// enter coord Y label
		labelEnterY = new JLabel();
		labelEnterY.setText("Coord Y");
		labelEnterY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexID.add(labelEnterY);
		labelEnterY.setBounds(10, 40, 50, 25);

		// enter coord Y field
		fieldEnterY = new DecimalField();
		fieldEnterY.setText("0.0");
		fieldEnterY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexID.add(fieldEnterY);
		fieldEnterY.setBounds(65, 40, 50, 25);

		// enter coord Z label
		labelEnterZ = new JLabel();
		labelEnterZ.setText("Coord Z");
		labelEnterZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexID.add(labelEnterZ);
		labelEnterZ.setBounds(10, 65, 50, 25);
		
		// enter coord Z field
		fieldEnterZ = new DecimalField();
		fieldEnterZ.setText("0.0");
		fieldEnterZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexID.add(fieldEnterZ);
		fieldEnterZ.setBounds(65, 65, 50, 25);
		
		// get vertex ID button
		getVertexIDButton = new JButton();
		getVertexIDButton.setText("get vertex ID");
		getVertexIDButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexID.add(getVertexIDButton);
		getVertexIDButton.setBounds(5, 95, 120, 25);
		getVertexIDButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				vertex = null;
				double x = Double.parseDouble(fieldEnterX.getText());
				double y = Double.parseDouble(fieldEnterY.getText());
				double z = Double.parseDouble(fieldEnterZ.getText());

				IPoint3d coords = new IPoint3d(x, y, z);
				
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getVertexList().get(i).getCoords()).equals(coords)) {
						vertex = dataStructure.getPlanarSubdivision().getVertexList().get(i);
					}
				}
				
				if (vertex == null) {
					//JOptionPane.showMessageDialog(intFrame, "This vertex doesn't exist!", "Ooops...", 0);
					labelID.setText("ID : " + null);
					labelID.repaint();
				} else {
					labelID.setText("ID : " + vertex.getId());
					labelID.repaint();
				}
								
			}
		});
		
		// ID label
		labelID = new JLabel();
		labelID.setText("ID : " + vertex.getId());
		labelID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertexID.add(labelID);
		labelID.setBounds(50, 125, 80, 25);
		panelVertexCoords.updateUI();
	
		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(95, 160, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});

		// panel.updateUI();

	} // end of initComponents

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
