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
package br.ufmg.dees.insane.ui.rich.crossSection.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.TextField;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.CrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.CrossSectionGeometricModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;

/**This is the dialog box for the DiscretizeCrossSectionCommand. 
 * @author Débora Cordeiro
 * @since 2008 
 */
public class CrossSectionPropertiesDialog extends JDialog {
	//Variables declaration

	private static final long serialVersionUID = 1L;
	private ResourceBundle bundle;
	
	//fields
	private TextField fieldForArea;
	private TextField fieldForIX;
	private TextField fieldForIY;
	private TextField fieldForIZ;
	private TextField fieldForFormFactorY;
	private TextField fieldForFormFactorX;
	
	//labels
	private JLabel labelArea;
	private JLabel labelZ;
	private JLabel labelY;
	private JLabel labelX;
	private JLabel labelFormFactorY;
	private JLabel labelFormFactorX;
	
	//buttons
	private JButton okButton;
	
	//panels
	private JPanel panelArea;
	private JPanel panelInertia;
	private JPanel panelFormFactors;
	
	// check box
	private JCheckBox showCentroidCheckBox;
	
	private InternalInterfaceCrossSection intFrame;
	private PrescribedDegeneration prescribedDegeneration;
	private CrossSectionViewState state;

	
	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public CrossSectionPropertiesDialog(InternalInterfaceCrossSection parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (CrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", intFrame.getOwner().getLocale());
		initComponents();
	}
	
	/**
	 * The method initializes this dialog.
	 */
	private void initComponents() {
		
		CrossSectionGeometricModel model = ((CrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getCrossSection(); 
		prescribedDegeneration = model.calculateProperties();
	   	model.setDegeneration(prescribedDegeneration);
	   	((DrawingAreaJOGL) ((CrossSectionView) intFrame.getView()).getDrawingAreaJOGL()).recompose();
		
	   	double a = prescribedDegeneration.getArea();
		double iz = prescribedDegeneration.getIz();
		double iy = prescribedDegeneration.getIy();
		double ix = prescribedDegeneration.getIx();
		double fy = prescribedDegeneration.getFormFactorY();
		double fx = prescribedDegeneration.getFormFactorZ();
		
		
		
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		this.setSize(new Dimension(250, 355));
		this.setPreferredSize(new Dimension(250, 355));
		this.setMaximumSize(new Dimension(250, 355));
		this.setMinimumSize(new Dimension(250, 355));

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgCSPTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);
		
		// panel area
		panelArea = new JPanel();
		panelArea.setLayout(null);
		panelArea.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCSPPPanelArea"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelArea.setBounds(5, 5, 230, 60);
		getContentPane().add(panelArea);
		
		// panel inertia
		panelInertia = new JPanel();
		panelInertia.setLayout(null);
		panelInertia.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCSPPPanelInertia"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelInertia.setBounds(5, 70, 230, 120);
		getContentPane().add(panelInertia);		
		
		// panel form factors
		panelFormFactors = new JPanel();
		panelFormFactors.setLayout(null);
		panelFormFactors.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCSPPPanelFormFactors"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panelFormFactors.setBounds(5, 195, 230, 90);
		getContentPane().add(panelFormFactors);
		
		// area
		labelArea = new JLabel();
		labelArea.setText(bundle.getString("dlgCSPLLabelArea"));
		labelArea.setFont(new Font("Arial", Font.PLAIN, 11));
		panelArea.add(labelArea);
		labelArea.setBounds(10, 20, 50, 25);
	
		fieldForArea = new TextField();
		fieldForArea.setText("" + a);
		fieldForArea.setFont(new Font("Arial", Font.PLAIN, 11));
		panelArea.add(fieldForArea);
		fieldForArea.setBounds(60, 20, 130, 25);
		fieldForArea.setEditable(false);
		
		//inertia
		// Ix
		labelX = new JLabel();
		labelX.setText("Ix: ");
		labelX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelInertia.add(labelX);
		labelX.setBounds(10, 20, 50, 25);
		
		fieldForIX = new TextField();
		fieldForIX.setText("" + ix);
		fieldForIX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelInertia.add(fieldForIX);
		fieldForIX.setBounds(60, 20, 130, 25);
		fieldForIX.setEditable(false);
		
		// Iy
		labelY = new JLabel();
		labelY.setText("Iy: ");
		labelY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelInertia.add(labelY);
		labelY.setBounds(10, 50, 50, 25);
		
		fieldForIY = new TextField();
		fieldForIY.setText("" + iy);
		fieldForIY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelInertia.add(fieldForIY);
		fieldForIY.setBounds(60, 50, 130, 25);
		fieldForIY.setEditable(false);
		
		// Iz
		labelZ = new JLabel();
		labelZ.setText("Iz: ");
		labelZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelInertia.add(labelZ);
		labelZ.setBounds(10, 80, 50, 25);
		
		fieldForIZ = new TextField();
		fieldForIZ.setText("" + iz);
		fieldForIZ.setFont(new Font("Arial", Font.PLAIN, 11));
		panelInertia.add(fieldForIZ);
		fieldForIZ.setBounds(60, 80, 130, 25);
		fieldForIZ.setEditable(false);
		
		// form factors
		// Y
		labelFormFactorY = new JLabel();
		labelFormFactorY.setText("Y: ");
		labelFormFactorY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelFormFactors.add(labelFormFactorY);
		labelFormFactorY.setBounds(10, 20, 50, 25);
		
		fieldForFormFactorY = new TextField();
		fieldForFormFactorY.setText("" + fy);
		fieldForFormFactorY.setFont(new Font("Arial", Font.PLAIN, 11));
		panelFormFactors.add(fieldForFormFactorY);
		fieldForFormFactorY.setBounds(60, 20, 130, 25);
		fieldForFormFactorY.setEditable(false);
		
		// X
		labelFormFactorX = new JLabel();
		labelFormFactorX.setText("X: ");
		labelFormFactorX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelFormFactors.add(labelFormFactorX);
		labelFormFactorX.setBounds(10, 50, 50, 25);
		
		fieldForFormFactorX = new TextField();
		fieldForFormFactorX.setText("" + fx);
		fieldForFormFactorX.setFont(new Font("Arial", Font.PLAIN, 11));
		panelFormFactors.add(fieldForFormFactorX);
		fieldForFormFactorX.setBounds(60, 50, 130, 25);
		fieldForFormFactorX.setEditable(false);
		
		// OK button
		okButton = new JButton();
		okButton.setText(bundle.getString("dlgCSPBtnOk"));
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(85, 295, 80, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});

	} //end of initComponents

	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/**
	 * @return the showCentroidCheckBox
	 */
	public JCheckBox getShowCentroidCheckBox() {
		return showCentroidCheckBox;
	}

	/**
	 * @param showCentroidCheckBox the showCentroidCheckBox to set
	 */
	public void setShowCentroidCheckBox(JCheckBox showCentroidCheckBox) {
		this.showCentroidCheckBox = showCentroidCheckBox;
	}

}
