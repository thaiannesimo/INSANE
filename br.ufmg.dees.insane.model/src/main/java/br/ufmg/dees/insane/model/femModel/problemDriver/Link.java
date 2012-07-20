/**
 * 
 */
package br.ufmg.dees.insane.model.femModel.problemDriver;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * @author Silvestre
 *
 */
 public abstract class Link extends SolidMech {
	 @Override
		public IMatrix getA(Element e) {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		public IMatrix getB(Element e) {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		public IVector getF(Element e) throws Exception {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		public IVector getRpm(Element e) {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		public IVector getRpmCauchy(Element e) {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		public IMatrix getCpm(Element e) throws Exception {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		public IMatrix getCpmCauchy(Element e) throws Exception {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		public IMatrix getIncrementalA(Element e) {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		public IMatrix getIncrementalB(Element e) {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		public IMatrix getTotalA(Element e) {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		public IMatrix getTotalB(Element e) {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		public boolean isCombinable(AnalysisModel a) {
			// TODO Auto-generated method stub
			return false;
		}
		
		
		
 }
