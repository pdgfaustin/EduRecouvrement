package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.enums.*;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import com.ko2erattitude.edu_recouvrement_api.repository.*;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteFinancierService;
import org.springframework.security.access.AccessDeniedException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@PreAuthorize("hasAnyRole('ADMIN_ETABLISSEMENT', 'AGENT_FINANCIER')")
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final CreanceRepository creanceRepository;
    private final ContexteFinancierService contexte;
    private final SoldeCreanceService soldeService;
    private final TransactionExterneRepository transactionRepository;

    public PaiementService(
            PaiementRepository paiementRepository,
            CreanceRepository creanceRepository,
            ContexteFinancierService contexte,
            SoldeCreanceService soldeService,
            TransactionExterneRepository transactionRepository
    ) {
        this.paiementRepository = paiementRepository;
        this.creanceRepository = creanceRepository;
        this.contexte = contexte;
        this.soldeService = soldeService;
        this.transactionRepository=transactionRepository;
    }

    @Transactional
    public EnregistrementPaiementResponseDTO enregistrerComptant(
            CreatePaiementComptantDTO dto
    ) {

        Utilisateur utilisateur =
                contexte.utilisateurFinancier();

        Etablissement etablissement =
                utilisateur.getEtablissement();

        UUID idEtablissement =
                etablissement.getIdEtablissement();

        Creance creance = creanceRepository
                .rechercherPourModification(
                        dto.idCreance(),
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Créance introuvable."
                        )
                );

        String devise =
                dto.devise().toUpperCase(Locale.ROOT);

        Optional<Paiement> existant =
                paiementRepository
                .findByEtablissement_IdEtablissementAndCleIdempotence(
                        idEtablissement,
                        dto.cleIdempotence()
                );

        if (existant.isPresent()) {

            Paiement paiement = existant.get();

            verifierIdempotence(
                    paiement,
                    dto,
                    devise
            );

            return new EnregistrementPaiementResponseDTO(
                    true,
                    convertir(paiement)
            );
        }

        if (creance.getStatutCreance()
                != StatutCreance.ACTIVE) {

            throw new ConflitMetierException(
                    "Cette créance n'est pas active."
            );
        }

        if (!creance.getDevise().equals(devise)) {

            throw new ConflitMetierException(
                    "La devise du paiement doit être "
                    + creance.getDevise() + "."
            );
        }

        BigDecimal montantTotalPaye =
                soldeService.calculerMontantPaye(creance);

        BigDecimal resteAPayer =
                soldeService.calculerResteAPayer(
                        creance,
                        montantTotalPaye
                );

        if (resteAPayer.signum() <= 0) {

            throw new ConflitMetierException(
                    "Cette créance est déjà intégralement réglée."
            );
        }

        if (dto.montantPaye().compareTo(resteAPayer) > 0) {

            throw new ConflitMetierException(
                    "Le montant du paiement dépasse le reste à payer : "
                    + resteAPayer.toPlainString()
                    + " " + devise
            );
        }

        String referencePaiement =
                "PAY-" + UUID.randomUUID();

        Paiement paiement = new Paiement(
                etablissement,
                creance,
                utilisateur,
                null,
                referencePaiement,
                dto.cleIdempotence(),
                dto.montantPaye(),
                ModePaiement.COMPTANT,
                OriginePaiement.MANUELLE,
                Instant.now()
        );

        try {

            Paiement enregistre = paiementRepository
                    .saveAndFlush(paiement);

            return new EnregistrementPaiementResponseDTO(
                    false,
                    convertir(enregistre)
            );

        } catch (DataIntegrityViolationException ex) {

            if (ex.getMostSpecificCause() instanceof SQLException sql
                    && "23505".equals(sql.getSQLState())) {

                throw new ConflitMetierException(
                        "Conflit de référence ou de clé d'idempotence. Vérifiez la demande."
                );
            }

            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<PaiementResponseDTO> listerParCreance(
            UUID idCreance
    ) {

        UUID idEtablissement = contexte
                .utilisateurFinancier()
                .getEtablissement()
                .getIdEtablissement();

        Creance creance = creanceRepository
                .findByIdCreanceAndEtablissement_IdEtablissement(
                        idCreance,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Créance introuvable."
                        )
                );

        BigDecimal total =
                soldeService.calculerMontantPaye(creance);

        return paiementRepository
                .findAllByEtablissement_IdEtablissementAndCreance_IdCreanceOrderByDatePaiementDesc(
                        idEtablissement,
                        idCreance
                )
                .stream()
                .map(paiement -> convertir(paiement, total))
                .toList();
    }

    private void verifierIdempotence(
            Paiement paiement,
            CreatePaiementComptantDTO dto,
            String devise
    ) {

        boolean memeDemande =
                paiement.getCreance().getIdCreance()
                        .equals(dto.idCreance())

                && paiement.getMontantPaye()
                        .compareTo(dto.montantPaye()) == 0

                && paiement.getDevise().equals(devise)

                && paiement.getModePaiement()
                        == ModePaiement.COMPTANT

                && paiement.getOriginePaiement()
                        == OriginePaiement.MANUELLE;

        if (!memeDemande) {

            throw new ConflitMetierException(
                    "Cette clé d'idempotence est déjà utilisée pour une autre opération."
            );
        }
    }

    private PaiementResponseDTO convertir(
            Paiement paiement
    ) {
        return convertir(
                paiement,
                soldeService.calculerMontantPaye(
                        paiement.getCreance()
                )
        );
    }

    private PaiementResponseDTO convertir(
            Paiement paiement,
            BigDecimal montantTotalPaye
    ) {

        BigDecimal resteAPayer =
                soldeService.calculerResteAPayer(
                        paiement.getCreance(),
                        montantTotalPaye
                );

        return new PaiementResponseDTO(
                paiement.getIdPaiement(),
                paiement.getCreance().getIdCreance(),

                paiement.getUtilisateur() == null
                        ? null
                        : paiement.getUtilisateur().getIdUtilisateur(),

                paiement.getTransactionExterne() == null
                        ? null
                        : paiement.getTransactionExterne()
                                .getIdTransactionExterne(),

                paiement.getTransactionExterne() == null
                        ? null
                        : paiement.getTransactionExterne()
                                .getTransactionId(),
                paiement.getReferencePaiement(),
                paiement.getMontantPaye(),
                paiement.getDevise(),

                paiement.getModePaiement(),
                paiement.getOriginePaiement(),
                paiement.getStatutPaiement(),

                paiement.getDatePaiement(),
                paiement.getDateEnregistrement(),

                montantTotalPaye,
                resteAPayer,
                paiement.getDateAnnulation(),

                paiement.getMotifAnnulation(),

                paiement.getUtilisateurAnnulation() == null
                        ? null
                        : paiement.getUtilisateurAnnulation()
                                .getIdUtilisateur()
        );
    }
    @Transactional
    public RapprochementTransactionResponseDTO rapprocher(
            RapprocherTransactionDTO dto
    ) {

        Utilisateur utilisateur =
                contexte.utilisateurFinancier();

        Etablissement etablissement =
                utilisateur.getEtablissement();

        UUID idEtablissement =
                etablissement.getIdEtablissement();

        // 1. Verrouiller la transaction externe

        TransactionExterne transaction =
                transactionRepository
                .rechercherPourModification(
                        dto.idTransactionExterne(),
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Transaction externe introuvable."
                        )
                );

        // 2. Verrouiller la créance

        Creance creance = creanceRepository
                .rechercherPourModification(
                        dto.idCreance(),
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Créance introuvable."
                        )
                );

        // 3. Vérifier l'idempotence

        Optional<Paiement> existant =
                paiementRepository
                .findByEtablissement_IdEtablissementAndCleIdempotence(
                        idEtablissement,
                        dto.cleIdempotence()
                );

        if (existant.isPresent()) {

            Paiement paiement = existant.get();

            boolean identique =
                    paiement.getTransactionExterne() != null

                    && paiement.getTransactionExterne()
                            .getIdTransactionExterne()
                            .equals(dto.idTransactionExterne())

                    && paiement.getCreance()
                            .getIdCreance()
                            .equals(dto.idCreance())

                    && paiement.getMontantPaye()
                            .compareTo(dto.montantPaye()) == 0

                    && paiement.getOriginePaiement()
                            == OriginePaiement.MANUELLE;

            if (!identique) {

                throw new ConflitMetierException(
                        "Cette clé d'idempotence est déjà utilisée pour une autre opération."
                );
            }

            return construireRapprochement(
                    true,
                    transaction,
                    paiement
            );
        }

        // 4. Vérifier l'état de la transaction

        if (transaction.getStatutTransaction()
                != StatutTransaction.CONFIRMEE) {

            throw new ConflitMetierException(
                    "Cette transaction n'est pas confirmée."
            );
        }

        if (transaction.getMontantImputable() == null) {

            throw new ConflitMetierException(
                    "La politique de commission doit être définie."
            );
        }

        // 5. Vérifier la créance

        if (creance.getStatutCreance()
                != StatutCreance.ACTIVE) {

            throw new ConflitMetierException(
                    "Cette créance n'est pas active."
            );
        }

        if (!transaction.getDevise()
                .equals(creance.getDevise())) {

            throw new ConflitMetierException(
                    "La devise de la transaction ne correspond pas à celle de la créance."
            );
        }

        // 6. Vérifier l'unicité transaction-créance

        if (paiementRepository
                .existsByEtablissement_IdEtablissementAndTransactionExterne_IdTransactionExterneAndCreance_IdCreanceAndStatutPaiement(
                        idEtablissement,
                        dto.idTransactionExterne(),
                        dto.idCreance(),
                        StatutPaiement.VALIDE
                )) {

            throw new ConflitMetierException(
                    "Cette transaction possède déjà une imputation valide sur cette créance."
            );
        }

        // 7. Calculer le montant disponible sur la transaction

        BigDecimal montantDejaImpute =
                calculerMontantImpute(transaction);

        BigDecimal montantDisponible =
                transaction.getMontantImputable()
                        .subtract(montantDejaImpute);

        if (dto.montantPaye().compareTo(montantDisponible) > 0) {

            throw new ConflitMetierException(
                    "Le montant dépasse le disponible de la transaction : "
                    + montantDisponible.toPlainString()
                    + " " + transaction.getDevise()
            );
        }

        // 8. Calculer le reste à payer de la créance

        BigDecimal totalPaye =
                soldeService.calculerMontantPaye(creance);

        BigDecimal resteAPayer =
                soldeService.calculerResteAPayer(
                        creance,
                        totalPaye
                );

        if (dto.montantPaye().compareTo(resteAPayer) > 0) {

            throw new ConflitMetierException(
                    "Le montant dépasse le reste à payer de la créance : "
                    + resteAPayer.toPlainString()
                    + " " + creance.getDevise()
            );
        }

        // 9. Déterminer automatiquement le mode de paiement

        ModePaiement modePaiement = switch (
                transaction.getCompteEncaissement().getTypeCompte()
        ) {
            case BANQUE -> ModePaiement.BANQUE;

            case MOBILE_MONEY -> ModePaiement.MOBILE_MONEY;
        };

        // 10. Créer le paiement

        Paiement paiement = new Paiement(
                etablissement,
                creance,
                utilisateur,
                transaction,

                "PAY-" + UUID.randomUUID(),

                dto.cleIdempotence(),
                dto.montantPaye(),

                modePaiement,
                OriginePaiement.MANUELLE,

                transaction.getDateTransaction()
        );

        try {

            Paiement enregistre =
                    paiementRepository.saveAndFlush(paiement);

            // 11. Actualiser le rapprochement

            BigDecimal nouveauTotalImpute =
                    calculerMontantImpute(transaction);

            transaction.actualiserRapprochement(
                    nouveauTotalImpute
            );

            return construireRapprochement(
                    false,
                    transaction,
                    enregistre
            );

        } catch (DataIntegrityViolationException ex) {

            if (ex.getMostSpecificCause() instanceof SQLException sql
                    && "23505".equals(sql.getSQLState())) {

                throw new ConflitMetierException(
                        "Cette opération de rapprochement existe déjà."
                );
            }

            throw ex;
        }
    }
    private BigDecimal calculerMontantImpute(
            TransactionExterne transaction
    ) {

        BigDecimal total =
                paiementRepository.totalParTransaction(
                        transaction.getEtablissement()
                                .getIdEtablissement(),

                        transaction.getIdTransactionExterne(),

                        StatutPaiement.VALIDE
                );

        return total == null
                ? BigDecimal.ZERO
                : total;
    }
    private RapprochementTransactionResponseDTO
        construireRapprochement(
            boolean dejaEnregistre,
            TransactionExterne transaction,
            Paiement paiement
    ) {

        BigDecimal montantImpute =
                calculerMontantImpute(transaction);

        BigDecimal resteAImputer =
                transaction.getMontantImputable()
                        .subtract(montantImpute);

        return new RapprochementTransactionResponseDTO(
                dejaEnregistre,

                transaction.getIdTransactionExterne(),

                transaction.getMontantImputable(),
                montantImpute,
                resteAImputer,

                transaction.getStatutRapprochement(),

                convertir(paiement)
        );
    }
    @Transactional(readOnly = true)
    public List<PaiementResponseDTO> listerParTransaction(
            UUID idTransaction
    ) {

        UUID idEtablissement = contexte
                .utilisateurFinancier()
                .getEtablissement()
                .getIdEtablissement();

        transactionRepository
                .findByIdTransactionExterneAndEtablissement_IdEtablissement(
                        idTransaction,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Transaction introuvable."
                        )
                );

        return paiementRepository
                .findAllByEtablissement_IdEtablissementAndTransactionExterne_IdTransactionExterneOrderByDatePaiementDesc(
                        idEtablissement,
                        idTransaction
                )
                .stream()
                .map(this::convertir)
                .toList();
    }
    @Transactional
    @PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
    public PaiementResponseDTO annuler(
            UUID idPaiement,
            AnnulerPaiementDTO dto
    ) {

        Utilisateur utilisateur =
                contexte.utilisateurFinancier();

        if (utilisateur.getRole()
                != RoleUtilisateur.ADMIN_ETABLISSEMENT) {

            throw new AccessDeniedException(
                    "Seul l'administrateur peut annuler un paiement."
            );
        }

        UUID idEtablissement = utilisateur
                .getEtablissement()
                .getIdEtablissement();

        PaiementRattachementDTO rattachement =
                paiementRepository
                .rechercherRattachement(
                        idPaiement,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Paiement introuvable."
                        )
                );

        // 1. Verrouiller la transaction externe, si elle existe

        TransactionExterne transaction = null;

        if (rattachement.idTransactionExterne() != null) {

            transaction = transactionRepository
                    .rechercherPourModification(
                            rattachement.idTransactionExterne(),
                            idEtablissement
                    )
                    .orElseThrow(() ->
                            new RessourceIntrouvableException(
                                    "Transaction externe introuvable."
                            )
                    );
        }

        // 2. Verrouiller la créance

        creanceRepository
                .rechercherPourModification(
                        rattachement.idCreance(),
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Créance introuvable."
                        )
                );

        // 3. Verrouiller le paiement

        Paiement paiement = paiementRepository
                .rechercherPourModification(
                        idPaiement,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Paiement introuvable."
                        )
                );

        String motif = dto.motifAnnulation().trim();

        // 4. Vérifier une éventuelle annulation précédente

        if (paiement.getStatutPaiement()
                == StatutPaiement.ANNULE) {

            if (!motif.equals(paiement.getMotifAnnulation())) {

                throw new ConflitMetierException(
                        "Ce paiement a déjà été annulé. Son motif ne peut plus être modifié."
                );
            }

            return convertir(paiement);
        }

        if (transaction != null
                && transaction.getMontantImputable() == null) {

            throw new ConflitMetierException(
                    "La transaction associée ne possède pas de montant imputable."
                );
        }

        // 5. Annuler le paiement

        paiement.annuler(utilisateur, motif);

        paiementRepository.saveAndFlush(paiement);

        // 6. Réactualiser le rapprochement externe

        if (transaction != null) {

            BigDecimal montantImpute =
                    calculerMontantImpute(transaction);

            transaction.actualiserRapprochement(
                    montantImpute
            );
        }

        return convertir(paiement);
    }
}