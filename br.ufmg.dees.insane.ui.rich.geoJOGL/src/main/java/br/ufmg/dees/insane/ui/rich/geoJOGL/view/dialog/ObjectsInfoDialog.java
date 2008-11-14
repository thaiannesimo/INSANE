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
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.command.ObjectsInfoCommand;

/**
 * A dialog to list the number of vertices, edges and faces in the planar subdivision. <br>
 * @author Vilela, Carlos Henrique Belém
 * @since 05 nov 2008
 */
public class ObjectsInfoDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelVertices;
	private JLabel labelEdges;
	private JLabel labelFaces;

	// buttons
	private JButton vertexInfoButton;
	private JButton edgeInfoButton;
	private JButton faceInfoButton;
	private JButton refreshButton;
	private JButton renumberObjectsButton;
	private JButton closeButton;

	// panel
	private JPanel panel;

	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLViewState state;

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public ObjectsInfoDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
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

		Dimension dim = new Dimension(255, 165);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Objects Info");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.setBounds(5, 5, 237, 130);
		getContentPane().add(panel);

		// number of vertices label
		labelVertices = new JLabel();
		labelVertices.setText("Number of Vertices: " + dataStructure.getPlanarSubdivision().getVertexList().size());
		labelVertices.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelVertices);
		labelVertices.setBounds(10, 5, 120, 25);

		// number of edges label
		labelEdges = new JLabel();
		labelEdges.setText("Number of Edges: " + dataStructure.getPlanarSubdivision().getEdgeList().size());
		labelEdges.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelEdges);
		labelEdges.setBounds(10, 35, 120, 25);
		
		// number of faces label
		labelFaces = new JLabel();
		labelFaces.setText("Number of Faces: " + dataStructure.getPlanarSubdivision().getFaceList().size());
		labelFaces.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(labelFaces);
		labelFaces.setBounds(10, 65, 120, 25);

		// vertex info button
		vertexInfoButton = new JButton();
		vertexInfoButton.setText("Vertex Info");
		vertexInfoButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(vertexInfoButton);
		vertexInfoButton.setBounds(130, 5, 100, 25);
		vertexInfoButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				VertexInfoDialog dlg = new VertexInfoDialog(intFrame, false);
				dlg.setVisible(true);
			}
		});

		// edge info button
		edgeInfoButton = new JButton();
		edgeInfoButton.setText("Edge Info");
		edgeInfoButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(edgeInfoButton);
		edgeInfoButton.setBounds(130, 35, 100, 25);
		edgeInfoButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				EdgeInfoDialog dlg = new EdgeInfoDialog(intFrame, false);
				dlg.setVisible(true);
			}
		});

		// face info button
		faceInfoButton = new JButton();
		faceInfoButton.setText("Face Info");
		faceInfoButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(faceInfoButton);
		faceInfoButton.setBounds(130, 65, 100, 25);
		faceInfoButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				FaceInfoDialog dlg = new FaceInfoDialog(intFrame, false);
				dlg.setVisible(true);
			}
		});
		

		// refresh button
		refreshButton = new JButton();
		refreshButton.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/SpinIcon.gif")));
		refreshButton.setToolTipText("Refresh Panel");
		refreshButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(refreshButton);
		refreshButton.setBounds(10, 100, 25, 25);
		refreshButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				labelVertices.setText("Number of Vertices: " + dataStructure.getPlanarSubdivision().getVertexList().size());
				labelVertices.repaint();
				labelEdges.setText("Number of Edges: " + dataStructure.getPlanarSubdivision().getEdgeList().size());
				labelEdges.repaint();
				labelFaces.setText("Number of Faces: " + dataStructure.getPlanarSubdivision().getFaceList().size());
				labelFaces.repaint();
			}
		});
		
		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(closeButton);
		closeButton.setBounds(77, 100, 80, 25);
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});
		
		// renumber objects button
		renumberObjectsButton = new JButton();
		renumberObjectsButton.setIcon(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Redraw16.gif")));
		renumberObjectsButton.setToolTipText("Renumber Objects");
		renumberObjectsButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panel.add(renumberObjectsButton);
		renumberObjectsButton.setBounds(205, 100, 25, 25);
		renumberObjectsButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getVertexList().size(); i++) {
					dataStructure.getPlanarSubdivision().getVertexList().get(i).setId((i + 1) + "");
				}
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
					dataStructure.getPlanarSubdivision().getEdgeList().get(i).setId((i + 1) + "");
				}
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getFaceList().size(); i++) {
					dataStructure.getPlanarSubdivision().getFaceList().get(i).setIndex((i + 1) + "");
				}
				
				dataStructure.getPlanarSubdivision().setMaxNumOfVertices(dataStructure.getPlanarSubdivision().getVertexList().size());
				dataStructure.getPlanarSubdivision().setMaxNumOfEdges(dataStructure.getPlanarSubdivision().getEdgeList().size());
				dataStructure.getPlanarSubdivision().setMaxNumOfFaces(dataStructure.getPlanarSubdivision().getFaceList().size());
				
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
