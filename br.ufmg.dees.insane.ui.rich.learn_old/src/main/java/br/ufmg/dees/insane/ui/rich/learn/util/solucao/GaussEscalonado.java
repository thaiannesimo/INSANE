package br.ufmg.dees.insane.ui.rich.learn.util.solucao;


/** Classe que obtem a solução X de um sistema de equacoes AX=B pelo metodo de
 * Eliminação de Gauss  com Pivotamento Parcial Escalonado
 * 
 * @author Camara, Luciana
 * @since 05/06/05 
 * @version 1.0 */

public class GaussEscalonado {
  
  /** Metodo que obtem a solução X de um sistema de equacoes AX=B pelo metodo de
   * Eliminação de Gauss com Pivotamento Parcial Escalonado
   * @param A matriz nxn (quadrada) com os coeficientes da matriz A      
   * @param B matriz nx1 com os coeficientes da matriz B 
   * @return um vetor com os valores das incognitas     
   * @throws Exception em caso de erro */
  public static double[] solveGaussEscalonado (double[][]A, double[]B) throws Exception {
    try {    
      double mult;
      int n=A.length; 
      if (A.length!=B.length) throw new Exception("dimensoes das matrizes erradas!");
      // montar o vetor indicial l
      int[] l=new int[n];
      for (int i=0;i<n;i++)l[i]=i;
      // montar o vetor de escala - nao muda mais
      double[]vetorEscala=new double[n];      
      for (int i=0;i<n;i++){        
        vetorEscala[i]=Math.abs(A[i][0]);
        for (int j=0;j<n;j++)
          if (Math.abs(A[i][j])>vetorEscala[i])vetorEscala[i]=Math.abs(A[i][j]);
      }
      for (int k=0;k<n-1;k++) // - serao n-1 passos
      {
        // encontrar maior razao a[li][k]/S[li] em modulo para definir j=eq.pivo
        double rmax=0; int jota=k;
        for(int i=k;i<n;i++){
          if (Math.abs(A[l[i]][k])/vetorEscala[l[i]]>rmax){
            rmax=Math.abs(A[l[i]][k])/vetorEscala[l[i]];
            jota=i;
          }
        }
        // trocar lj com lk
        int ltemp=l[k];
        l[k]=l[jota]; l[jota]=ltemp;
        // eliminacao do passo k
        for (int i=k+1;i<n;i++){
          mult=A[l[i]][k]/A[l[k]][k];
          A[l[i]][k]=mult; // guarda o multiplicador em uma posicao que guardaria zero
          for (int j=k+1;j<n;j++) A[l[i]][j]-=mult*A[l[k]][j];
          B[l[i]]-=mult*B[l[k]];
        }
      }
      // fase da substituicao regressiva para encontar as incognitas X      
      double []X=new double[n];
      double soma=0;
      X[n-1]=B[l[n-1]]/A[l[n-1]][n-1];
      for (int i=n-2;i>-1;i--){
        soma=B[l[i]];
        for (int j=i+1;j<n;j++){
          soma-=A[l[i]][j]*X[j];
        }
        X[i]=soma/A[l[i]][i];
      }
      return X;
    }
    catch (Exception e) {
      throw new Exception
      ("ERRO!!! "+e.getMessage());
    }
  }// fim de solveGaussEscalonado
  
}// fim de GaussEscalonado
