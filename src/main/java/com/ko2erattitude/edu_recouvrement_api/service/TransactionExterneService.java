package com.ko2erattitude.edu_recouvrement_api.service;

import com.ko2erattitude.edu_recouvrement_api.dto.*;
import com.ko2erattitude.edu_recouvrement_api.entity.*;
import com.ko2erattitude.edu_recouvrement_api.enums.*;
import com.ko2erattitude.edu_recouvrement_api.exception.*;
import com.ko2erattitude.edu_recouvrement_api.repository.*;
import com.ko2erattitude.edu_recouvrement_api.security.ContexteFinancierService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@PreAuthorize("hasAnyRole('ADMIN_ETABLISSEMENT', 'AGENT_FINANCIER')")
public class TransactionExterneService {

    private final TransactionExterneRepository transactionRepository;
    private final CompteEncaissementRepository compteRepository;
    private final ContexteFinancierService contexte;

    public TransactionExterneService(
            TransactionExterneRepository transactionRepository,
            CompteEncaissementRepository compteRepository,
            ContexteFinancierService contexte
    ) {
        this.transactionRepository = transactionRepository;
        this.compteRepository = compteRepository;
        this.contexte = contexte;
    }

    @Transactional
    public EnregistrementTransactionResponseDTO enregistrer(
            CreateTransactionExterneDTO dto
    ) {

        Utilisateur utilisateur =
                contexte.utilisateurFinancier();

        Etablissement etablissement =
                utilisateur.getEtablissement();

        UUID idEtablissement =
                etablissement.getIdEtablissement();

        CompteEncaissement compte = compteRepository
                .findByIdCompteEncaissementAndEtablissement_IdEtablissement(
                        dto.idCompteEncaissement(),
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Compte d'encaissement introuvable."
                        )
                );

        String devise =
                dto.devise().toUpperCase(Locale.ROOT);

        if (!compte.getDevise().equals(devise)) {

            throw new ConflitMetierException(
                    "La devise de la transaction ne correspond pas à celle du compte."
            );
        }

        String transactionId =
                dto.transactionId().trim();

        Optional<TransactionExterne> existante =
                transactionRepository
                .findByEtablissement_IdEtablissementAndCompteEncaissement_IdCompteEncaissementAndTransactionId(
                        idEtablissement,
                        compte.getIdCompteEncaissement(),
                        transactionId
                );

        if (existante.isPresent()) {

            TransactionExterne transaction =
                    existante.get();

            verifierDemandeIdentique(
                    transaction,
                    dto,
                    devise
            );

            return new EnregistrementTransactionResponseDTO(
                    true,
                    convertir(transaction)
            );
        }

        if (!compte.isActif()) {

            throw new ConflitMetierException(
                    "Ce compte d'encaissement est désactivé."
            );
        }

        TransactionExterne transaction =
                new TransactionExterne(
                        etablissement,
                        compte,
                        transactionId,

                        normaliser(dto.referenceExterne()),
                        normaliser(dto.referenceCreance()),
                        normaliser(dto.referenceApprenant()),

                        dto.montantTransaction(),

                        normaliser(dto.nomPayeur()),
                        normaliser(dto.telephonePayeur()),

                        dto.dateTransaction()
                                .truncatedTo(ChronoUnit.MICROS),

                        OrigineTransaction.MANUELLE,
                        utilisateur
                );

        try {

            TransactionExterne enregistree =
                    transactionRepository.saveAndFlush(transaction);

            return new EnregistrementTransactionResponseDTO(
                    false,
                    convertir(enregistree)
            );

        } catch (DataIntegrityViolationException ex) {

            if (ex.getMostSpecificCause() instanceof SQLException sql
                    && "23505".equals(sql.getSQLState())) {

                throw new ConflitMetierException(
                        "Cette transaction a déjà été enregistrée. Veuillez relancer la demande."
                );
            }

            throw ex;
        }
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN_ETABLISSEMENT')")
    public TransactionExterneResponseDTO confirmer(
            UUID idTransaction,
            ConfirmerTransactionDTO dto
    ) {

        Utilisateur utilisateur =
                contexte.utilisateurFinancier();

        if (utilisateur.getRole()
                != RoleUtilisateur.ADMIN_ETABLISSEMENT) {

            throw new AccessDeniedException(
                    "Seul l'administrateur peut confirmer une transaction."
            );
        }

        UUID idEtablissement = utilisateur
                .getEtablissement()
                .getIdEtablissement();

        TransactionExterne transaction =
                transactionRepository
                .rechercherPourModification(
                        idTransaction,
                        idEtablissement
                )
                .orElseThrow(() ->
                        new RessourceIntrouvableException(
                                "Transaction introuvable."
                        )
                );

        String reference =
                dto.referenceConfirmation().trim();

        if (transaction.getStatutTransaction()
                == StatutTransaction.CONFIRMEE) {

            boolean memeConfirmation =
                    transaction.getFraisTransaction()
                            .compareTo(dto.fraisTransaction()) == 0

                    && transaction.getMontantNetRegle()
                            .compareTo(dto.montantNetRegle()) == 0

                    && Objects.equals(
                            transaction.getReferenceConfirmation(),
                            reference
                    );

            if (!memeConfirmation) {

                throw new ConflitMetierException(
                        "Cette transaction a déjà été confirmée avec des données différentes."
                );
            }
            if (transaction.getPolitiqueCommission() != null
                    && transaction.getPolitiqueCommission()
                            != dto.politiqueCommission()) {

                throw new ConflitMetierException(
                        "La politique de commission ne peut plus être modifiée."
                );
            }

            transaction.definirPolitiqueCommission(
                    utilisateur,
                    dto.politiqueCommission()
            );
            return convertir(transaction);
        }

        if (transaction.getStatutTransaction()
                != StatutTransaction.EN_ATTENTE) {

            throw new ConflitMetierException(
                    "Seule une transaction en attente peut être confirmée."
            );
        }

        if (dto.fraisTransaction()
                .add(dto.montantNetRegle())
                .compareTo(transaction.getMontantTransaction()) != 0) {

            throw new RequeteInvalideException(
                    "Le montant net réglé augmenté des frais doit correspondre au montant brut de la transaction."
            );
        }

        transaction.confirmerManuellement(
                utilisateur,
                dto.fraisTransaction(),
                dto.montantNetRegle(),
                reference
        );
        transaction.definirPolitiqueCommission(
                utilisateur,
                dto.politiqueCommission()
        );
        return convertir(transaction);
    }

    @Transactional(readOnly = true)
    public List<TransactionExterneResponseDTO> lister() {

        UUID idEtablissement = contexte
                .utilisateurFinancier()
                .getEtablissement()
                .getIdEtablissement();

        return transactionRepository
                .findAllByEtablissement_IdEtablissementOrderByDateTransactionDesc(
                        idEtablissement
                )
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public TransactionExterneResponseDTO rechercher(
            UUID idTransaction
    ) {

        UUID idEtablissement = contexte
                .utilisateurFinancier()
                .getEtablissement()
                .getIdEtablissement();

        TransactionExterne transaction =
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

        return convertir(transaction);
    }

    private void verifierDemandeIdentique(
            TransactionExterne transaction,
            CreateTransactionExterneDTO dto,
            String devise
    ) {

        boolean identique =
                transaction.getMontantTransaction()
                        .compareTo(dto.montantTransaction()) == 0

                && transaction.getDevise().equals(devise)

                && transaction.getDateTransaction()
                        .truncatedTo(ChronoUnit.MICROS)
                        .equals(
                                dto.dateTransaction()
                                        .truncatedTo(ChronoUnit.MICROS)
                        )

                && Objects.equals(
                        transaction.getReferenceExterne(),
                        normaliser(dto.referenceExterne())
                )

                && Objects.equals(
                        transaction.getReferenceCreance(),
                        normaliser(dto.referenceCreance())
                )

                && Objects.equals(
                        transaction.getReferenceApprenant(),
                        normaliser(dto.referenceApprenant())
                )

                && Objects.equals(
                        transaction.getNomPayeur(),
                        normaliser(dto.nomPayeur())
                )

                && Objects.equals(
                        transaction.getTelephonePayeur(),
                        normaliser(dto.telephonePayeur())
                );

        if (!identique) {

            throw new ConflitMetierException(
                    "Cet identifiant de transaction existe déjà avec des données différentes."
            );
        }
    }

    private String normaliser(String valeur) {

        return valeur == null || valeur.isBlank()
                ? null
                : valeur.trim();
    }

    private TransactionExterneResponseDTO convertir(
            TransactionExterne t
    ) {

        return new TransactionExterneResponseDTO(
                t.getIdTransactionExterne(),
                t.getEtablissement().getIdEtablissement(),
                t.getCompteEncaissement().getIdCompteEncaissement(),

                t.getCompteEncaissement().getNomPrestataire(),
                t.getCompteEncaissement().getTypeCompte(),

                t.getTransactionId(),
                t.getReferenceExterne(),
                t.getReferenceCreance(),
                t.getReferenceApprenant(),

                t.getMontantTransaction(),
                t.getFraisTransaction(),
                t.getMontantNetRegle(),

                t.getDevise(),
                t.getNomPayeur(),
                t.getTelephonePayeur(),

                t.getStatutTransaction(),
                t.getStatutRapprochement(),

                t.getDateTransaction(),
                t.getDateReception(),
                t.getDateConfirmation(),

                t.getOrigineReception(),
                t.getOrigineConfirmation(),

                t.getUtilisateurReception() == null
                        ? null
                        : t.getUtilisateurReception().getIdUtilisateur(),

                t.getUtilisateurConfirmation() == null
                        ? null
                        : t.getUtilisateurConfirmation().getIdUtilisateur(),

                t.getReferenceConfirmation(),
                t.getPolitiqueCommission(),

                t.getMontantImputable(),

                t.getUtilisateurPolitiqueCommission() == null
                        ? null
                        : t.getUtilisateurPolitiqueCommission()
                                .getIdUtilisateur(),

                t.getDateDefinitionPolitique()
        );
    }
}