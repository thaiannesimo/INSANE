
features = pd.DataFrame(np.array(java_features).reshape(1,15),columns=['Stress_Sxx','Stress_Syy','Stress_Sxy','Strain_exx','Strain_eyy', 'Strain_exy',
          'HStress_Sxx','HStress_Syy','HStress_Sxy','HStrain_exx','HStrain_eyy', 'HStrain_exy',
          'D_Strain_exx','D_Strain_eyy','D_Strain_exy'])
          

dStresses = getStressPredicted(features, regressor)
