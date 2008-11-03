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
import java.awt.Image;
import java.awt.Toolkit;

import javax.swing.JDialog;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;


/**
 * This dialog allows the user to chose different materials for each material
 * point by giving it's label.
 * @author Débora Cordeiro
 * @since 2008
 * 
 */

public class ChoseCrossSectionMaterialDialog extends JDialog {

	private InternalInterfaceDiscreteCrossSection intFrame;
	private DiscreteCrossSectionViewState state;

	/**
	 * The Constructor method for this class.
	 * @param parent the parent interface
	 * @param modal the modal
	 */
	public ChoseCrossSectionMaterialDialog(InternalInterfaceDiscreteCrossSection parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (DiscreteCrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL();
		// this.bundle =
		// ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp",
		// intFrame.getOwner().getLocale());
		initComponents();
	}

	/**
	 * This method initializes the dialog.
	 * 
	 */
	private void initComponents() {
		
		// Redraws the discretized cross section with each material point and it's label.
		DiscreteCrossSectionModel model = intFrame.getModel();
		
		state.getMatPVisualizable().setIsOn(true);
		((DiscreteCrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getMaterialPointComposer().setModel(model);
		
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();		
		
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		this.setSize(new Dimension(250, 190));
		this.setPreferredSize(new Dimension(250, 190));
		this.setMaximumSize(new Dimension(250, 190));
		this.setMinimumSize(new Dimension(250, 190));

		this.setResizable(false);
		this.setTitle("Chose Material");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

//		// OK button
//		okButton = new JButton();
//
//		okButton.setText("OK");
//		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
//		getContentPane().add(okButton);
//		okButton.setBounds(15, 125, 80, 25);
//		okButton.addActionListener(new ActionListener() {
//
//			public void actionPerformed(ActionEvent event) {
//
//				close();
//
//			}
//		});
//		
//		// Cancel button
//        cancelButton = new JButton();
//		cancelButton.setText("Cancel");
//		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
//		getContentPane().add(cancelButton);
//		cancelButton.setBounds(125, 125, 80, 25);
//		cancelButton.addActionListener(new ActionListener() {
//
//			public void actionPerformed(ActionEvent event) {
//				close();
//			}
//		});
				
	} //end of initComponents
	
	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}
}
	

