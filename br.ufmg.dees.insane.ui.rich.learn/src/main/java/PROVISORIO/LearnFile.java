/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package PROVISORIO;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.Model;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;

/**
 * A class representing the state of the model.
 * @author  	Penna, Samuel & Pitangueira, Roque
 * @see xyplot_view.InternalInterfaceXYPlot
 * @see xyplot_view.DrawingArea
 * @since    april 2005
 */
public class LearnFile implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    private Model model;
    private ArrayList<Vertex> points;
    private LearnViewState viewState;

	/**
     * The class constructor 
     */
    public LearnFile() {
    }

    public Model getModel() {
	return model;
    }

    public void setModel(Model model) {
	this.model = model;
    }

    public ArrayList<Vertex> getPoints() {
	return points;
    }

    public void setPoints(ArrayList<Vertex> points) {
	this.points = points;
    }

    /**
     * @return the viewState
     */
    public LearnViewState getViewState() {
	return viewState;
    }

    /**
     * @param viewState the viewState to set
     */
    public void setViewState(LearnViewState viewState) {
	this.viewState = viewState;
    }

}