/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2004
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.dees.ufmg.br/insane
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
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 * 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.postp.postp_view;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.postp.PointModel;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.parser.FemModelToPostpModel;
import br.ufmg.dees.insane.persistence.StepModel;

public class ModelKeys{

	private Object isnFile;
	private ArrayList<String> keys;

	/** Creates new MeshStateListCommand */
	public ModelKeys(Object isnFile) {
		this.isnFile = isnFile;
		keys = new ArrayList<String>();
	}

	public ArrayList<String> getKeys() {
		FemModel femModel = (FemModel)((StepModel)isnFile).getModel();
		FemModelToPostpModel parserPostpModel = new FemModelToPostpModel(femModel);

		PostpModel postpModel = new PostpModel();
		try {
			postpModel.addStep(parserPostpModel.getStepPostp());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			// do nothing
		}
		
		ArrayList<PointModel> points = postpModel.getStepList().get(0).getGeoPostpModelList().get(0).getPoints();
		for(int i =0;i<points.size();i++){
			PointModel p = points.get(i);
			for(int j=0;j<p.getKeys().size();j++){
				String key = (String)((PointModel)p).getKeys().get(j);
				if(p.getValue(key)instanceof Double){
					if(!this.checkKey(keys,key)){
						keys.add(key);
					}
				}
			}
		}
		return keys;
	}

	public boolean checkKey(ArrayList list,String s){
		for(int i=0;i<list.size();i++){
			if(((String)list.get(i)).equals(s)){
				return true;
			}
		}
		return false;
	}

	public void undo() {
	}

	public void redo() {
	}
	
//	*************************************************************************************************************************	
}