package br.ufmg.dees.insane.ui.rich.learn.util.solucao;


/** Classe que obtem a solução X de um sistema de equacoes AX=B pelo metodo de
 * Eliminação de Gauss 
 * 
 * @author Camara, Luciana
 * @since 31/05/05 
 * @version 1.0 */

public class Megauss {
  
  /** Metodo que obtem a solução X de um sistema de equacoes AX=B pelo metodo de
   * Eliminação de Gauss
   * @param A matriz nxn (quadrada) com os coeficientes da matriz A      
   * @param B matriz nx1 com os coeficientes da matriz B 
   * @return um vetor com os valores das incognitas     
   * @throws Exception em caso de ???? */
  public static double[] solveMegauss (double[][]A, double[]B) throws Exception {
    try {    
      double mult;
      int n=A.length; 
      if (A.length!=B.length) throw new Exception("dimensoes das matrizes erradas!");
      for (int k=0;k<n-1;k++){
        for (int i=k+1;i<n;i++){
          mult=A[i][k]/A[k][k];
          A[i][k]=mult;
          for (int j=k+1;j<n;j++){
            A[i][j]=A[i][j]-mult*A[k][j];
          }
          B[i]=B[i]-mult*B[k];
        }
      }
      double []X=new double[n];
      double soma=0;
      X[n-1]=B[n-1]/A[n-1][n-1];
      for (int i=n-2;i>-1;i--){
        soma=B[i];
        for (int j=i+1;j<n;j++){
          soma-=A[i][j]*X[j];
        }
        X[i]=soma/A[i][i];
      }
      return X;
    }
    catch (Exception e) {
      throw new Exception
      ("ERRO!!! "+e.getMessage());
    }
  }// fim de solveMegauss
  
}// fim de Megauss
