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
package br.ufmg.dees.insane.drawingAreaJOGL.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;

/**
 * @author Samuel Silva Penna
 * @since 11/04/2009
 */
public class ZoomWheelCommand implements Command {

	private final InternalInterface parent;
	
	/** Creates new GridCommand.
	 * @param parent The parent InternalInterface
	 */
   public ZoomWheelCommand(InternalInterface parent) {
        this.parent = parent;
    }
    
   /** {@inheritDoc} */
	public void execute() {
//		((IViewJOGL)this.parent.getView()).getViewStateJOGL().setInAction(true);
		if(((IViewJOGL) parent.getView()).getDrawingAreaJOGL().isDistort()){
			double[] limits = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getLimitsDistort();
			double w = Math.abs(limits[1]-limits[0]);
			double[] newLimits = limits;

			int wheelRotantion = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getWheelRotation();
			if (wheelRotantion == 1) {
				newLimits[0] = limits[0] - (w * 0.03);
				newLimits[1] = limits[1] + (w * 0.03);
				newLimits[2] = limits[2] - (w * 0.03);
				newLimits[3] = limits[3] + (w * 0.03);
			} else {
				newLimits[0] = limits[0] + (w * 0.03);
				newLimits[1] = limits[1] - (w * 0.03);
				newLimits[2] = limits[2] + (w * 0.03);
				newLimits[3] = limits[3] - (w * 0.03);
			}
			((IViewJOGL) parent.getView()).getViewStateJOGL().setLimitsHasChanged(true);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setLimits(newLimits);
		} else {
			double[] limits = ((IViewJOGL) parent.getView()).getViewStateJOGL().getLimits();
			double w = limits[3];
			double h = limits[4];
			double d = limits[5];
			double[] newLimits = limits;

			int wheelRotantion = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getWheelRotation();
			if (wheelRotantion == 1) {
				newLimits[3] = w + (w * 0.3);
				newLimits[4] = h + (h * 0.3);
				newLimits[5] = d + (d * 0.3);
			} else {
				newLimits[3] = w - (w * 0.3);
				newLimits[4] = h - (h * 0.3);
				newLimits[5] = d - (d * 0.3);
			}
			((IViewJOGL) parent.getView()).getViewStateJOGL().setLimits(newLimits);
			((IViewJOGL) parent.getView()).getViewStateJOGL().setLimitsHasChanged(true);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setLimits(newLimits[0],newLimits[1],newLimits[2],newLimits[3],newLimits[4],newLimits[5]);
		}
//		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().display();
//		((IViewJOGL)this.parent.getView()).getViewStateJOGL().setInAction(false);
		
	}

	/** {@inheritDoc} */
	public void redo() {
	}

	/** {@inheritDoc} */
	public void undo() {
	}
}
