/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.web;

import java.util.ArrayList;

import org.apache.hivemind.util.PropertyUtils;
import org.apache.tapestry.IPage;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.html.BasePage;
import org.apache.tapestry.valid.ValidationDelegate;

import br.ufmg.dees.insane.analysisModel.EulerSpaceFrame;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Bar;
import br.ufmg.dees.insane.model.femModel.elementNode.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.ParametricPhysicallyNonLinearSolidMech;
import br.ufmg.dees.insane.shape.MZC;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationOrder;


/**
*A class representing the initial page for the Web Insane Version.
*
*@author Camara, Luciana
*@version 1.0
*@since Julho 2006
*/
public abstract class Home extends BasePage {
// A pagina inicial pede os dados da estrutura, no caso da viga bi-apoiada
// Os atributos serão criados pelo tapestry (como property)
	abstract public String getNomeEst();
	abstract public double getCx1();
	abstract public String getRestdz1();
	abstract public String getRestry1();
	abstract public double getNfz1();
	abstract public double getNmy1();
	abstract public double getCx2();
	abstract public String getRestdz2();
	abstract public String getRestry2();
	abstract public double getNfz2();
	abstract public double getNmy2();
	abstract public double getBase();
	abstract public double getAltura();
	abstract public double getElasti();
	abstract public double getElastG();
	abstract public double getPoisson();
	
	private RestricoesValidas restricoesValidas;
	
	
	// O tapestry vai gerar o objeto pagina de resultados e anexar a esta classe
	//@InjectPage("Result")
	public abstract Result getResultPage();
	
	public Home() {
		restricoesValidas = new RestricoesValidas();		
	}
	public RestricoesValidas getRestricoesValidas() {
		return restricoesValidas;
	}
	
	// processa o modelo e gera a pagina de resultados
	public IPage onOk(IRequestCycle cycle) {
		// tratamento de erros
		ValidationDelegate delegate = (ValidationDelegate) getBeans().getBean("delegate");		
		
		if (delegate.getHasErrors()) {
			return null;
		}
		
		// instancia o modelo 
	 	FemModel modelo= new FemModel();
	 	// preenche seus atributos
	 	
	 	// preenche os nos
		double num=getCx1();
		ArrayList <ElementNode>incid = new ArrayList<ElementNode>();
		IPoint3d p=new IPoint3d(num,0,0); 
		Node no = new Node(p); 
		modelo.add(no);
		incid.add(new ElementNode(no));
		num=getCx2();
		p=new IPoint3d(num,0,0); 
		no = new Node(p);
		modelo.add(no);
		incid.add(new ElementNode(no));
		
		// preenche os elementos: no caso 1 barra
		Bar barra = new Bar();
		barra.setAnalysisModel(new EulerSpaceFrame());
		barra.setConstitutiveModel(new LinearElasticConstModel());		
		barra.setIncidence(incid);
		barra.setIntegrationOrder(new IntegrationOrder(1,1,1));
		barra.setLabel("barra1");
		barra.setMyProblemDriver(new ParametricPhysicallyNonLinearSolidMech());
		barra.setShape(new MZC());
		modelo.add(barra);
		// outros dados
		modelo.add(new LinearElasticConstModel());
		modelo.add(new EulerSpaceFrame());
		double e,g,po;
		e=getElasti();
		g=getElastG();
		po=getPoisson();
		modelo.add(new LinearElasticIsotropic(e,g,po));
		//		 calcula  
		Result resultPage = getResultPage();
		//		 atribui o valor getVao() a property vao da pagina de resultados
		PropertyUtils.write(resultPage, "nomeEst", getNomeEst());
		resultPage.setModelo(modelo);
		return resultPage;
		}
	
		
		
}
