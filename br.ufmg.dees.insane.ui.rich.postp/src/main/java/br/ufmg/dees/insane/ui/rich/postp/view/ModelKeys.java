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
package br.ufmg.dees.insane.ui.rich.postp.view;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPointModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPostpModel;
import br.ufmg.dees.insane.parser.FemModelToPostpModel;
import br.ufmg.dees.insane.persistence.StepModel;

/**
 * @author Samuel Silva Penna
 */
public class ModelKeys {

	private final Object isnFile;
	private final ArrayList<String> keys;

	/**
	 * The constructor of this class.
     * Creates new MeshStateListCommand.
	 * @param isnFile The object file.
	 */
	public ModelKeys(Object isnFile) {
		this.isnFile = isnFile;
		keys = new ArrayList<String>();
	}

	/**
	 * @return The keys of this model.
	 */
	public ArrayList<String> getKeys() {
		FemModel femModel = (FemModel) ((StepModel) isnFile).getModel();
		FemModelToPostpModel parserPostpModel = new FemModelToPostpModel(femModel);

		OldPostpModel postpModel = new OldPostpModel();
		try {
			postpModel.addStep(parserPostpModel.getStepPostp());
		} catch (Exception e) {

		}

		ArrayList<OldPointModel> points = postpModel.getStepList().get(0).getGeoPostpModelList().get(0).getPoints();
		for (int i = 0; i < points.size(); i++) {
			OldPointModel p = points.get(i);
			for (int j = 0; j < p.getKeys().size(); j++) {
				String key = (p).getKeys().get(j);
				if (p.getValue(key) instanceof Double) {
					if (!this.checkKey(keys, key)) {
						keys.add(key);
					}
				}
			}
		}
		return keys;
	}

	/**
	 * The method check if an specified key is a list.
	 * @param list The list.
	 * @param key The key. 
	 * @return true or false.
	 */
	public boolean checkKey(ArrayList<String> list, String key) {
		for (int i = 0; i < list.size(); i++) {
			if ((list.get(i)).equals(key)) {
				return true;
			}
		}
		return false;
	}

}
