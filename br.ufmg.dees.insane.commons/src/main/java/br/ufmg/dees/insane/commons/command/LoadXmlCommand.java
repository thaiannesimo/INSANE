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
package br.ufmg.dees.insane.commons.command;

import java.io.File;

import javax.swing.JFileChooser;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.persistence.HEDSPersistence;

/**
 * This class is an implementation of the interface Command. It's unabled to undo or redo. 
 * @author Procopio, Carlos & Amorim, Maria & Sales, Gabriel & Dolabela, Mateus & Bernis, Anna.
 * @since 2015
 */
public class LoadXmlCommand implements Command {

	private InsaneInternalInterface parent;

	private JFileChooser chooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "xml" }, "XML Files");
	private HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

	/**
	 * the {@link Constructor#}.
	 * @param parent the internal interface
	 */

	public LoadXmlCommand(InsaneInternalInterface parent) {
		this.parent = parent;
	}

	/**
	 * Open and draw the elements described on a XML file.
	 */

	public void execute() {

		chooser.setFileFilter(filter);
		int returnVal = chooser.showOpenDialog(parent);

		if (returnVal == JFileChooser.APPROVE_OPTION) {
			File newdirPath = chooser.getSelectedFile();

			heds = HEDSPersistence.fillInsaneFromFile(newdirPath);

			( ((IViewJOGL) parent.getView()).getControllerJOGL()).setModel(heds);
			(((IViewJOGL) parent.getView()).getControllerJOGL()).getModel().setEdgesList(heds.getEdgesList());
			(((IViewJOGL) parent.getView()).getControllerJOGL()).getModel().setFacesList(heds.getFacesList());
			(((IViewJOGL) parent.getView()).getControllerJOGL()).getModel().getVerticesList();	
			(((IViewJOGL) parent.getView()).getControllerJOGL()).fit();
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().display();

		}
	}

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {

	}

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
	}

}
