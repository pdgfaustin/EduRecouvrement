package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.entity.Creance;
import com.ko2erattitude.edu_recouvrement_api.enums.*;
import com.ko2erattitude.edu_recouvrement_api.repository.PaiementRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class SoldeCreanceService {

    private final PaiementRepository paiementRepository;

    public SoldeCreanceService(
            PaiementRepository paiementRepository
    ) {
        this.paiementRepository = paiementRepository;
    }

    public BigDecimal calculerMontantPaye(Creance creance) {

        BigDecimal totalPaiements =
                paiementRepository.totalParCreance(
                        creance.getEtablissement().getIdEtablissement(),
                        creance.getIdCreance(),
                        StatutPaiement.VALIDE
                );

        if (totalPaiements == null) {
            totalPaiements = BigDecimal.ZERO;
        }

        return creance.getMontantInitialPaye()
                .add(totalPaiements);
    }

    public BigDecimal calculerResteAPayer(
            Creance creance,
            BigDecimal montantPaye
    ) {

        if (creance.getStatutCreance()
                == StatutCreance.ANNULEE) {

            return BigDecimal.ZERO;
        }

        return creance.getMontantPrevu()
                .subtract(montantPaye);
    }
}