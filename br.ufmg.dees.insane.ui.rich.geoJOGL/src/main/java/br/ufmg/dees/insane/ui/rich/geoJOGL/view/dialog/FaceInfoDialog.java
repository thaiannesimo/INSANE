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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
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
public class FaceInfoDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	// labels
	private JLabel labelEnterID;
	private JLabel labelVStart;
	private JLabel labelVEnd;
	private JLabel labelEnterVStart;
	private JLabel labelEnterVEnd;
	private JLabel labelID;

	// fields
	private DecimalField fieldEnterID;
	private DecimalField fieldEnterVStart;
	private DecimalField fieldEnterVEnd;
	
	// buttons
	private JButton getVerticesButton;
	private JButton swapVerticesButton;
	private JButton getEdgeIDButton;
	private JButton closeButton;

	// panels
	private JPanel panelVertices;
	private JPanel panelEdgeID;
	
	private IPoint3d zero = new IPoint3d();
	private Vertex vertex = new Vertex(null, zero);
	private Edge edge = new Edge(vertex, vertex);

	private InternalInterfaceGeoJOGL intFrame;
	private HalfEdgeDataStructure dataStructure;
	private GeoJOGLViewState state;

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public FaceInfoDialog(InternalInterfaceGeoJOGL parent, boolean modal) {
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

		Dimension dim = new Dimension(280, 230);
		this.setSize(dim);
		this.setPreferredSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);

		this.setResizable(false);
		this.setTitle("Edge Info");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// initial and final vertices panel
		panelVertices = new JPanel();
		panelVertices.setLayout(null);
		panelVertices.setBorder(BorderFactory.createTitledBorder(null, "Initial/Final Vertices", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelVertices.setBounds(5, 5, 130, 160);
		getContentPane().add(panelVertices);

		// enter vertex ID label
		labelEnterID = new JLabel();
		labelEnterID.setText("Edge ID");
		labelEnterID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertices.add(labelEnterID);
		labelEnterID.setBounds(10, 15, 50, 25);
		
		// enter vertex ID field
		fieldEnterID = new DecimalField();
		fieldEnterID.setText("0");
		fieldEnterID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertices.add(fieldEnterID);
		fieldEnterID.setBounds(65, 15, 50, 25);
		
		// get vertices button
		getVerticesButton = new JButton();
		getVerticesButton.setText("get vertices");
		getVerticesButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertices.add(getVerticesButton);
		getVerticesButton.setBounds(5, 45, 120, 25);
		getVerticesButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				edge = null;
				int edgeIDNum = (int) (Double.parseDouble(fieldEnterID.getText()));
				String edgeID = (String) (edgeIDNum + "");
				
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getEdgeList().get(i).getId().trim()).equals(edgeID.trim())) {
						edge = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
					} 
				}
				
				if (edge == null) {
					//JOptionPane.showMessageDialog(intFrame, "This edge doesn't exist!", "Ooops...", 0);
					labelVStart.setText("Initial Vertex ID : " + null);
					labelVEnd.setText("Final Vertex ID : " + null);
					labelVStart.repaint();
					labelVEnd.repaint();
				} else {
					labelVStart.setText("Initial Vertex ID : " + edge.getVStart().getId());
					labelVEnd.setText("Final Vertex ID : " + edge.getVEnd().getId());
					labelVStart.repaint();
					labelVEnd.repaint();
				}
								
			}
		});

		// vertex start label
		labelVStart = new JLabel();
		labelVStart.setText("Initial Vertex ID : " + null);
		labelVStart.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertices.add(labelVStart);
		labelVStart.setBounds(15, 75, 125, 25);
		panelVertices.updateUI();

		// vertex end label
		labelVEnd = new JLabel();
		labelVEnd.setText("Final Vertex ID : " + null);
		labelVEnd.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertices.add(labelVEnd);
		labelVEnd.setBounds(15, 100, 125, 25);
		panelVertices.updateUI();
		
		// swap vertices button - not implemented yet!
		swapVerticesButton = new JButton();
		swapVerticesButton.setText("swap vertices");
		swapVerticesButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelVertices.add(swapVerticesButton);
		swapVerticesButton.setBounds(5, 130, 120, 25);
		swapVerticesButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				edge = null;
				int edgeIDNum = (int) (Double.parseDouble(fieldEnterID.getText()));
				String edgeID = (String) (edgeIDNum + "");
				
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
					if ((dataStructure.getPlanarSubdivision().getEdgeList().get(i).getId().trim()).equals(edgeID.trim())) {
						edge = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
						Vertex auxVS = edge.getVEnd();
						Vertex auxVE = edge.getVStart();
						HalfEdge auxHeR = edge.getLeftHalfEdge();
						HalfEdge auxHeL = edge.getRightHalfEdge();
						dataStructure.getPlanarSubdivision().getEdgeList().get(i).setVEnd(auxVE);
						dataStructure.getPlanarSubdivision().getEdgeList().get(i).setVStart(auxVS);
						dataStructure.getPlanarSubdivision().getEdgeList().get(i).setLeftHalfEdge(auxHeL);
						dataStructure.getPlanarSubdivision().getEdgeList().get(i).setLeftHalfEdge(auxHeR);
					} 
				}
				
				if (edge == null) {
					//JOptionPane.showMessageDialog(intFrame, "This edge doesn't exist!", "Ooops...", 0);
					labelVStart.setText("Initial Vertex ID : " + null);
					labelVEnd.setText("Final Vertex ID : " + null);
					labelVStart.repaint();
					labelVEnd.repaint();
				} else {
					labelVStart.setText("Initial Vertex ID : " + edge.getVStart().getId());
					labelVEnd.setText("Final Vertex ID : " + edge.getVEnd().getId());
					labelVStart.repaint();
					labelVEnd.repaint();
				}
			}
		});
		
		// edge ID panel
		panelEdgeID = new JPanel();
		panelEdgeID.setLayout(null);
		panelEdgeID.setBorder(BorderFactory.createTitledBorder(null, "Edge ID", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelEdgeID.setBounds(140, 5, 130, 160);
		getContentPane().add(panelEdgeID);

		// enter vertex start ID label
		labelEnterVStart = new JLabel();
		labelEnterVStart.setText("1st Vertex ID");
		labelEnterVStart.setFont(new Font("Arial", Font.PLAIN, 11));
		panelEdgeID.add(labelEnterVStart);
		labelEnterVStart.setBounds(10, 15, 80, 25);
		
		// enter vertex start ID field
		fieldEnterVStart = new DecimalField();
		fieldEnterVStart.setText("0");
		fieldEnterVStart.setFont(new Font("Arial", Font.PLAIN, 11));
		panelEdgeID.add(fieldEnterVStart);
		fieldEnterVStart.setBounds(80, 15, 40, 25);
		
		// enter vertex final ID label
		labelEnterVEnd = new JLabel();
		labelEnterVEnd.setText("2nd Vertex ID");
		labelEnterVEnd.setFont(new Font("Arial", Font.PLAIN, 11));
		panelEdgeID.add(labelEnterVEnd);
		labelEnterVEnd.setBounds(10, 40, 80, 25);

		// enter vertex final ID field
		fieldEnterVEnd = new DecimalField();
		fieldEnterVEnd.setText("0");
		fieldEnterVEnd.setFont(new Font("Arial", Font.PLAIN, 11));
		panelEdgeID.add(fieldEnterVEnd);
		fieldEnterVEnd.setBounds(80, 40, 40, 25);

		// get edge ID button
		getEdgeIDButton = new JButton();
		getEdgeIDButton.setText("get edge ID");
		getEdgeIDButton.setFont(new Font("Arial", Font.PLAIN, 11));
		panelEdgeID.add(getEdgeIDButton);
		getEdgeIDButton.setBounds(5, 70, 120, 25);
		getEdgeIDButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				edge = null;
				int vStartIDNum = (int) (Double.parseDouble(fieldEnterVStart.getText()));
				String vStartID = (String) (vStartIDNum + "");
				
				int vEndIDNum = (int) (Double.parseDouble(fieldEnterVEnd.getText()));
				String vEndID = (String) (vEndIDNum + "");
				
				for (int i = 0; i < dataStructure.getPlanarSubdivision().getEdgeList().size(); i++) {
					if (((dataStructure.getPlanarSubdivision().getEdgeList().get(i).getVStart().getId().trim()).equals(vStartID.trim())
							& (dataStructure.getPlanarSubdivision().getEdgeList().get(i).getVEnd().getId().trim()).equals(vEndID.trim()))
							| ((dataStructure.getPlanarSubdivision().getEdgeList().get(i).getVEnd().getId().trim()).equals(vStartID.trim())
							& (dataStructure.getPlanarSubdivision().getEdgeList().get(i).getVStart().getId().trim()).equals(vEndID.trim()))) {
						edge = dataStructure.getPlanarSubdivision().getEdgeList().get(i);
					} 
				}
								
				if (edge == null) {
					//JOptionPane.showMessageDialog(intFrame, "This vertex doesn't exist!", "Ooops...", 0);
					labelID.setText("ID : " + null);
					labelID.repaint();
				} else {
					labelID.setText("ID : " + edge.getId());
					labelID.repaint();
				}
								
			}
		});
		
		// ID label
		labelID = new JLabel();
		labelID.setText("ID : " + edge.getId());
		labelID.setFont(new Font("Arial", Font.PLAIN, 11));
		panelEdgeID.add(labelID);
		labelID.setBounds(50, 117, 80, 25);
		panelVertices.updateUI();
	
		// close button
		closeButton = new JButton();
		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		closeButton.setBounds(95, 170, 80, 25);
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
